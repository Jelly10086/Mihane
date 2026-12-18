package rinn.rei.mihane.service

import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.net.VpnService
import android.os.PowerManager
import android.os.SystemClock
import android.provider.Settings
import android.util.Log
import rinn.rei.mihane.platform.PlatformStorage
import rinn.rei.mihane.platform.ProxyServiceBridge
import rinn.rei.mihane.platform.ProxyServiceController
import rinn.rei.mihane.platform.ProxyState
import rinn.rei.mihane.platform.StorageKeys

object KeepAliveHelper {

    fun isIgnoringBatteryOptimizations(context: Context): Boolean {
        val pm = context.getSystemService(PowerManager::class.java) ?: return false
        return pm.isIgnoringBatteryOptimizations(context.packageName)
    }

    @SuppressLint("BatteryLife")
    fun openBatteryOptimizationSettings(context: Context) {
        val candidates = buildList {
            if (!isIgnoringBatteryOptimizations(context)) {
                add(
                    Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
                        data = Uri.parse("package:${context.packageName}")
                    }
                )
            }
            add(
                Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                    data = Uri.parse("package:${context.packageName}")
                }
            )
            add(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
        }

        for (intent in candidates) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            try {
                context.startActivity(intent)
                return
            } catch (_: Exception) {
                // Try fallback settings screen.
            }
        }
    }
}

object KeepAliveScheduler {

    private const val TAG = "KeepAliveScheduler"
    private const val REQUEST_CODE = 0x4B41 // "KA"
    internal const val ACTION_KEEP_ALIVE_CHECK = "rinn.rei.mihane.action.KEEP_ALIVE_CHECK"
    private const val INTERVAL_MS = 15L * 60L * 1000L

    fun isEnabled(storage: PlatformStorage): Boolean =
        storage.getString(StorageKeys.BACKGROUND_KEEP_ALIVE, "true") != "false"

    fun scheduleIfEnabled(context: Context, storage: PlatformStorage = PlatformStorage(context)) {
        if (!isEnabled(storage)) {
            cancel(context)
            return
        }
        schedule(context)
    }

    fun schedule(context: Context) {
        val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return
        val triggerAt = SystemClock.elapsedRealtime() + INTERVAL_MS
        val pendingIntent = buildPendingIntent(context)
        try {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.ELAPSED_REALTIME_WAKEUP,
                triggerAt,
                pendingIntent,
            )
        } catch (e: Exception) {
            Log.w(TAG, "Failed to schedule keep-alive check", e)
        }
    }

    fun cancel(context: Context) {
        val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return
        alarmManager.cancel(buildPendingIntent(context))
    }

    private fun buildPendingIntent(context: Context): PendingIntent {
        val intent = Intent(context, KeepAliveReceiver::class.java).apply {
            action = ACTION_KEEP_ALIVE_CHECK
        }
        return PendingIntent.getBroadcast(
            context,
            REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }
}

class KeepAliveReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != KeepAliveScheduler.ACTION_KEEP_ALIVE_CHECK) return
        val storage = PlatformStorage(context)
        if (!KeepAliveScheduler.isEnabled(storage)) {
            KeepAliveScheduler.cancel(context)
            return
        }
        val wasRunning = storage.getString(StorageKeys.SERVICE_WAS_RUNNING, "false") == "true"
        if (!wasRunning) {
            KeepAliveScheduler.cancel(context)
            return
        }

        when (ProxyServiceBridge.state.value.state) {
            ProxyState.Running, ProxyState.Starting, ProxyState.Stopping -> {
                // Service is healthy; schedule next check.
                KeepAliveScheduler.schedule(context)
                return
            }

            ProxyState.Stopped, ProxyState.Error -> {
                if (VpnService.prepare(context) != null) {
                    // User revoked VPN consent; stop trying until re-authorized.
                    storage.putString(StorageKeys.SERVICE_WAS_RUNNING, "false")
                    KeepAliveScheduler.cancel(context)
                    return
                }
                try {
                    Log.i(TAG, "VPN service not running while expected active; restarting")
                    ProxyServiceController(context).start()
                } catch (e: Exception) {
                    Log.w(TAG, "Background keep-alive restart skipped/failed: ${e.message}")
                }
                KeepAliveScheduler.schedule(context)
            }
        }
    }

    private companion object {
        const val TAG = "KeepAliveReceiver"
    }
}
