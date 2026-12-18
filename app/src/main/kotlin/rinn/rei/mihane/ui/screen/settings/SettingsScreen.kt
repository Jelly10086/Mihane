package rinn.rei.mihane.ui.screen.settings

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Dns
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VpnKey
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import rinn.rei.mihane.BuildConfig
import rinn.rei.mihane.R
import rinn.rei.mihane.platform.BootStartManager
import rinn.rei.mihane.platform.PlatformStorage
import rinn.rei.mihane.platform.ProxyServiceBridge
import rinn.rei.mihane.platform.StorageKeys
import rinn.rei.mihane.service.KeepAliveHelper
import rinn.rei.mihane.service.KeepAliveScheduler
import rinn.rei.mihane.ui.component.CardItem
import rinn.rei.mihane.ui.component.LocalPreferencePosition
import rinn.rei.mihane.ui.component.groupedCardItems
import rinn.rei.mihane.ui.component.material.PreferenceRow
import rinn.rei.mihane.ui.component.material.SettingsCollapsingAppBarScaffold
import rinn.rei.mihane.ui.component.material.SettingsSectionHeader
import rinn.rei.mihane.ui.component.material.SwitchPreferenceRow
import rinn.rei.mihane.ui.navigation.Route
import rinn.rei.mihane.ui.util.WideContentBox

@Composable
fun SettingsScreen(
    modifier: Modifier = Modifier,
    bottomPadding: Dp = 0.dp,
    selectedDetail: Route? = null,
    onNavigateVpnSettings: () -> Unit = {},
    onNavigateNetworkSettings: () -> Unit = {},
    onNavigateMetaSettings: () -> Unit = {},
    onNavigateExternalControl: () -> Unit = {},
    onNavigateAutomation: () -> Unit = {},
    onNavigateAppProxy: () -> Unit = {},
    onNavigateWifiPolicy: () -> Unit = {},
    onNavigateThemeSettings: () -> Unit = {},
    onNavigateFileManager: () -> Unit = {},
    onNavigateBackup: () -> Unit = {},
    onNavigateAbout: () -> Unit = {},
    bootStartManager: BootStartManager? = null,
    storage: PlatformStorage? = null,
    onHideTaskCardChange: ((Boolean) -> Unit)? = null,
) {
    var isAutoStartEnabled by remember { mutableStateOf(bootStartManager?.isEnabled() ?: false) }
    var isAutoConnectEnabled by remember {
        mutableStateOf(storage?.getString(StorageKeys.AUTO_CONNECT_ON_LAUNCH, "false") == "true")
    }
    var isDynamicNotificationEnabled by remember {
        mutableStateOf(storage?.getString(StorageKeys.DYNAMIC_NOTIFICATION, "true") != "false")
    }
    var isUpdateViaProxyEnabled by remember {
        mutableStateOf(
            storage?.getString(StorageKeys.SUBSCRIPTION_UPDATE_VIA_PROXY, "true") != "false"
        )
    }
    var isRestartAfterUpdateEnabled by remember {
        mutableStateOf(
            storage?.getString(StorageKeys.RESTART_AFTER_PROFILE_UPDATE, "true") != "false"
        )
    }
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var isIgnoringBatteryOpt by remember {
        mutableStateOf(KeepAliveHelper.isIgnoringBatteryOptimizations(context))
    }
    DisposableEffect(lifecycleOwner, context) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                isIgnoringBatteryOpt = KeepAliveHelper.isIgnoringBatteryOptimizations(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    var isBackgroundKeepAliveEnabled by remember {
        mutableStateOf(
            storage?.getString(StorageKeys.BACKGROUND_KEEP_ALIVE, "true") != "false"
        )
    }
    var isHideTaskCardEnabled by remember {
        mutableStateOf(storage?.getString(StorageKeys.HIDE_TASK_CARD, "false") == "true")
    }

    SettingsCollapsingAppBarScaffold(
        title = stringResource(R.string.settings_title),
        modifier = modifier,
    ) { innerPadding ->
        WideContentBox { sidePadding ->
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding =
                    PaddingValues(
                        top = innerPadding.calculateTopPadding() + 4.dp,
                        start = sidePadding,
                        end = sidePadding,
                        bottom = bottomPadding + 16.dp,
                    ),
            ) {
                item { SettingsSectionHeader(title = stringResource(R.string.settings_network)) }
                groupedCardItems(
                    keyPrefix = "settings_network",
                    items =
                        listOf(
                            CardItem("vpnSettings") {
                                PreferenceRow(
                                    title = stringResource(R.string.settings_vpn_settings),
                                    summary = stringResource(R.string.settings_vpn_summary),
                                    icon = Icons.Rounded.VpnKey,
                                    selected = selectedDetail is Route.VpnSettings,
                                    onClick = onNavigateVpnSettings,
                                    index = LocalPreferencePosition.current.first,
                                    itemCount = LocalPreferencePosition.current.second,
                                )
                            },
                            CardItem("override") {
                                PreferenceRow(
                                    title = stringResource(R.string.settings_override_settings),
                                    summary = stringResource(R.string.settings_override_summary),
                                    icon = Icons.Rounded.Dns,
                                    selected = selectedDetail is Route.NetworkSettings,
                                    onClick = onNavigateNetworkSettings,
                                    index = LocalPreferencePosition.current.first,
                                    itemCount = LocalPreferencePosition.current.second,
                                )
                            },
                            CardItem("meta") {
                                PreferenceRow(
                                    title = stringResource(R.string.settings_meta_settings),
                                    summary = stringResource(R.string.settings_meta_summary),
                                    icon = Icons.Rounded.Tune,
                                    selected = selectedDetail is Route.MetaSettings,
                                    onClick = onNavigateMetaSettings,
                                    index = LocalPreferencePosition.current.first,
                                    itemCount = LocalPreferencePosition.current.second,
                                )
                            },
                            CardItem("externalControl") {
                                PreferenceRow(
                                    title = stringResource(R.string.external_control_title),
                                    summary =
                                        stringResource(R.string.settings_external_control_summary),
                                    icon = Icons.AutoMirrored.Rounded.OpenInNew,
                                    selected = selectedDetail is Route.ExternalControl,
                                    onClick = onNavigateExternalControl,
                                    index = LocalPreferencePosition.current.first,
                                    itemCount = LocalPreferencePosition.current.second,
                                )
                            },
                            CardItem("automation") {
                                PreferenceRow(
                                    title = stringResource(R.string.automation_title),
                                    summary = stringResource(R.string.settings_automation_summary),
                                    icon = Icons.Rounded.AutoAwesome,
                                    selected = selectedDetail is Route.Automation,
                                    onClick = onNavigateAutomation,
                                    index = LocalPreferencePosition.current.first,
                                    itemCount = LocalPreferencePosition.current.second,
                                )
                            },
                            CardItem("appProxy") {
                                PreferenceRow(
                                    title = stringResource(R.string.settings_app_proxy),
                                    summary = stringResource(R.string.settings_app_proxy_summary),
                                    icon = Icons.Rounded.Apps,
                                    selected = selectedDetail is Route.AppProxy,
                                    onClick = onNavigateAppProxy,
                                    index = LocalPreferencePosition.current.first,
                                    itemCount = LocalPreferencePosition.current.second,
                                )
                            },
                            CardItem("wifiPolicy") {
                                PreferenceRow(
                                    title = stringResource(R.string.settings_wifi_policy),
                                    summary = stringResource(R.string.settings_wifi_policy_summary),
                                    icon = Icons.Rounded.Wifi,
                                    selected = selectedDetail is Route.WifiPolicy,
                                    onClick = onNavigateWifiPolicy,
                                    index = LocalPreferencePosition.current.first,
                                    itemCount = LocalPreferencePosition.current.second,
                                )
                            },
                            CardItem("fileManager") {
                                PreferenceRow(
                                    title = stringResource(R.string.settings_file_manager),
                                    summary =
                                        stringResource(R.string.settings_file_manager_summary),
                                    icon = Icons.Rounded.Folder,
                                    selected = selectedDetail is Route.FileManager,
                                    onClick = onNavigateFileManager,
                                    index = LocalPreferencePosition.current.first,
                                    itemCount = LocalPreferencePosition.current.second,
                                )
                            },
                            CardItem("backup") {
                                PreferenceRow(
                                    title = stringResource(R.string.settings_backup),
                                    summary = stringResource(R.string.settings_backup_summary),
                                    icon = Icons.Rounded.Backup,
                                    selected = selectedDetail is Route.BackupRestore,
                                    onClick = onNavigateBackup,
                                    index = LocalPreferencePosition.current.first,
                                    itemCount = LocalPreferencePosition.current.second,
                                )
                            },
                        ),
                )
                item { SettingsSectionHeader(title = stringResource(R.string.settings_general)) }
                groupedCardItems(
                    keyPrefix = "settings_general",
                    outerBottomPadding = 12.dp,
                    items =
                        buildList {
                            if (onHideTaskCardChange != null) {
                                add(
                                    CardItem("hideTaskCard") {
                                        SwitchPreferenceRow(
                                            title =
                                                stringResource(R.string.settings_hide_task_card),
                                            summary =
                                                stringResource(
                                                    R.string.settings_hide_task_card_summary
                                                ),
                                            checked = isHideTaskCardEnabled,
                                            onCheckedChange = { checked ->
                                                storage?.putString(
                                                    StorageKeys.HIDE_TASK_CARD,
                                                    if (checked) "true" else "false",
                                                )
                                                isHideTaskCardEnabled = checked
                                                onHideTaskCardChange(checked)
                                            },
                                            index = LocalPreferencePosition.current.first,
                                            itemCount = LocalPreferencePosition.current.second,
                                        )
                                    }
                                )
                            }
                            add(
                                CardItem("dynamicNotification") {
                                    SwitchPreferenceRow(
                                        title =
                                            stringResource(R.string.settings_dynamic_notification),
                                        summary =
                                            stringResource(
                                                R.string.settings_dynamic_notification_summary
                                            ),
                                        checked = isDynamicNotificationEnabled,
                                        onCheckedChange = { checked ->
                                            storage?.putString(
                                                StorageKeys.DYNAMIC_NOTIFICATION,
                                                if (checked) "true" else "false",
                                            )
                                            isDynamicNotificationEnabled = checked
                                            ProxyServiceBridge.requestNotificationRefresh()
                                        },
                                        index = LocalPreferencePosition.current.first,
                                        itemCount = LocalPreferencePosition.current.second,
                                    )
                                }
                            )
                            add(
                                CardItem("subscriptionViaProxy") {
                                    SwitchPreferenceRow(
                                        title =
                                            stringResource(
                                                R.string.settings_subscription_via_proxy
                                            ),
                                        summary =
                                            stringResource(
                                                R.string.settings_subscription_via_proxy_summary
                                            ),
                                        checked = isUpdateViaProxyEnabled,
                                        onCheckedChange = { checked ->
                                            storage?.putString(
                                                StorageKeys.SUBSCRIPTION_UPDATE_VIA_PROXY,
                                                if (checked) "true" else "false",
                                            )
                                            isUpdateViaProxyEnabled = checked
                                        },
                                        index = LocalPreferencePosition.current.first,
                                        itemCount = LocalPreferencePosition.current.second,
                                    )
                                }
                            )
                            add(
                                CardItem("restartAfterUpdate") {
                                    SwitchPreferenceRow(
                                        title =
                                            stringResource(R.string.settings_restart_after_update),
                                        summary =
                                            stringResource(
                                                R.string.settings_restart_after_update_summary
                                            ),
                                        checked = isRestartAfterUpdateEnabled,
                                        onCheckedChange = { checked ->
                                            storage?.putString(
                                                StorageKeys.RESTART_AFTER_PROFILE_UPDATE,
                                                if (checked) "true" else "false",
                                            )
                                            isRestartAfterUpdateEnabled = checked
                                        },
                                        index = LocalPreferencePosition.current.first,
                                        itemCount = LocalPreferencePosition.current.second,
                                    )
                                }
                            )
                            add(
                                CardItem("autoConnect") {
                                    SwitchPreferenceRow(
                                        title = stringResource(R.string.settings_auto_connect),
                                        summary =
                                            stringResource(R.string.settings_auto_connect_summary),
                                        checked = isAutoConnectEnabled,
                                        onCheckedChange = { checked ->
                                            storage?.putString(
                                                StorageKeys.AUTO_CONNECT_ON_LAUNCH,
                                                if (checked) "true" else "false",
                                            )
                                            isAutoConnectEnabled = checked
                                        },
                                        index = LocalPreferencePosition.current.first,
                                        itemCount = LocalPreferencePosition.current.second,
                                    )
                                }
                            )
                            if (bootStartManager != null) {
                                add(
                                    CardItem("autoRestart") {
                                        SwitchPreferenceRow(
                                            title = stringResource(R.string.settings_auto_restart),
                                            summary =
                                                stringResource(
                                                    R.string.settings_auto_restart_summary
                                                ),
                                            checked = isAutoStartEnabled,
                                            onCheckedChange = { checked ->
                                                bootStartManager.setEnabled(checked)
                                                isAutoStartEnabled = checked
                                            },
                                            index = LocalPreferencePosition.current.first,
                                            itemCount = LocalPreferencePosition.current.second,
                                        )
                                    }
                                )
                            }
                            add(
                                CardItem("backgroundKeepAlive") {
                                    SwitchPreferenceRow(
                                        title =
                                            stringResource(R.string.settings_background_keep_alive),
                                        summary =
                                            stringResource(
                                                R.string.settings_background_keep_alive_summary
                                            ),
                                        checked = isBackgroundKeepAliveEnabled,
                                        onCheckedChange = { checked ->
                                            storage?.putString(
                                                StorageKeys.BACKGROUND_KEEP_ALIVE,
                                                if (checked) "true" else "false",
                                            )
                                            isBackgroundKeepAliveEnabled = checked
                                            if (checked) {
                                                if (
                                                    storage?.getString(
                                                        StorageKeys.SERVICE_WAS_RUNNING,
                                                        "false",
                                                    ) == "true"
                                                ) {
                                                    KeepAliveScheduler.schedule(context)
                                                }
                                            } else {
                                                KeepAliveScheduler.cancel(context)
                                            }
                                        },
                                        index = LocalPreferencePosition.current.first,
                                        itemCount = LocalPreferencePosition.current.second,
                                    )
                                }
                            )
                            add(
                                CardItem("batteryOptimization") {
                                    PreferenceRow(
                                        title =
                                            stringResource(
                                                R.string.settings_battery_optimization
                                            ),
                                        summary =
                                            stringResource(
                                                if (isIgnoringBatteryOpt) {
                                                    R.string
                                                        .settings_battery_optimization_ignored
                                                } else {
                                                    R.string
                                                        .settings_battery_optimization_restricted
                                                }
                                            ),
                                        icon = Icons.Rounded.BatteryChargingFull,
                                        onClick = {
                                            KeepAliveHelper.openBatteryOptimizationSettings(
                                                context
                                            )
                                        },
                                        index = LocalPreferencePosition.current.first,
                                        itemCount = LocalPreferencePosition.current.second,
                                    )
                                }
                            )
                            add(
                                CardItem("theme") {
                                    PreferenceRow(
                                        title = stringResource(R.string.settings_theme_title),
                                        summary = stringResource(R.string.settings_theme_summary),
                                        icon = Icons.Rounded.Palette,
                                        selected = selectedDetail is Route.ThemeSettings,
                                        onClick = onNavigateThemeSettings,
                                        index = LocalPreferencePosition.current.first,
                                        itemCount = LocalPreferencePosition.current.second,
                                    )
                                }
                            )
                            add(
                                CardItem("about") {
                                    PreferenceRow(
                                        title = stringResource(R.string.settings_about),
                                        summary =
                                            "${stringResource(R.string.app_name)} v${BuildConfig.VERSION_NAME}",
                                        icon = Icons.Rounded.Info,
                                        selected = selectedDetail is Route.About,
                                        onClick = onNavigateAbout,
                                        index = LocalPreferencePosition.current.first,
                                        itemCount = LocalPreferencePosition.current.second,
                                    )
                                }
                            )
                        },
                )
            }
        }
    }
}
