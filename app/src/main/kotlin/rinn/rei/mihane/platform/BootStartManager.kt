package rinn.rei.mihane.platform

import android.content.ComponentName
import android.content.pm.PackageManager
import rinn.rei.mihane.service.BootReceiver

class BootStartManager(private val context: PlatformContext) {

    private val bootReceiver = ComponentName(context, BootReceiver::class.java)

    fun setEnabled(enabled: Boolean) {
        val pm = context.packageManager
        pm.setComponentEnabledSetting(
            bootReceiver,
            if (enabled) PackageManager.COMPONENT_ENABLED_STATE_ENABLED
            else PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
            PackageManager.DONT_KILL_APP,
        )
    }

    fun isEnabled(): Boolean {
        val pm = context.packageManager
        return pm.getComponentEnabledSetting(bootReceiver) == PackageManager.COMPONENT_ENABLED_STATE_ENABLED
    }
}
