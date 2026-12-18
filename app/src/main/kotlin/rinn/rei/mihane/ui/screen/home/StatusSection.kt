package rinn.rei.mihane.ui.screen.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.Icon
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import rinn.rei.mihane.R
import rinn.rei.mihane.platform.StartupProgress
import rinn.rei.mihane.platform.StartupStage
import rinn.rei.mihane.ui.component.AppIcons
import rinn.rei.mihane.ui.component.material.CustomPreferenceRow
import rinn.rei.mihane.ui.component.material.SettingsChoiceDialog
import rinn.rei.mihane.ui.component.material.SettingsDimension
import rinn.rei.mihane.ui.theme.RunState
import rinn.rei.mihane.ui.theme.StatusColors
import rinn.rei.mihane.viewmodel.HomeUiState

fun LazyListScope.statusSection(
    state: HomeUiState = HomeUiState(),
    uptime: String = "",
    startupProgress: StartupProgress? = null,
    onSwitchMode: (String) -> Unit = {},
    onSwitchTunStack: (String) -> Unit = {},
) {
    item(key = "status") {
        StatusContent(
            state = state,
            uptime = uptime,
            startupProgress = startupProgress,
            onSwitchMode = onSwitchMode,
            onSwitchTunStack = onSwitchTunStack,
            horizontalPadding = HomeContentPadding,
        )
    }
}

@Composable
internal fun StatusContent(
    state: HomeUiState,
    uptime: String,
    startupProgress: StartupProgress?,
    onSwitchMode: (String) -> Unit,
    onSwitchTunStack: (String) -> Unit,
    horizontalPadding: Dp = HomeContentPadding,
) {
    val isRunning = state.isRunning
    val isStarting = state.isStarting
    val isStopping = state.isStopping

    val statusIcon =
        if (isRunning) AppIcons.CheckCircleOutline else AppIcons.RemoveCircleOutline
    val runState =
        when {
            isStarting || isStopping -> RunState.Pending
            isRunning -> RunState.Running
            else -> RunState.Stopped
        }
    val statusTint = StatusColors.runState(runState)

    var showModeDialog by remember { mutableStateOf(false) }
    var showTunStackDialog by remember { mutableStateOf(false) }

    val progressText =
        if (isStarting && startupProgress != null) formatStartupProgress(startupProgress) else null

    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = horizontalPadding),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        CustomPreferenceRow(modifier = Modifier.fillMaxWidth()) {
            Column(
                Modifier.fillMaxWidth()
                    .padding(vertical = SettingsDimension.preferenceVerticalPadding + 2.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Icon(statusIcon, null, Modifier.size(44.dp), tint = statusTint)
                    Column(Modifier.weight(1f)) {
                        Text(
                            stringResource(
                                when {
                                    isStopping -> R.string.home_stopping
                                    state.isRestarting -> R.string.home_restarting
                                    isStarting -> R.string.home_starting
                                    isRunning -> R.string.home_running
                                    else -> R.string.home_stopped
                                }
                            ),
                            style = MaterialTheme.typography.headlineSmallEmphasized,
                        )
                        val subtitle =
                            progressText
                                ?: listOf(
                                        state.version,
                                        uptime
                                            .takeIf { it.isNotEmpty() }
                                            ?.let { stringResource(R.string.home_uptime_label, it) },
                                    )
                                    .filterNotNull()
                                    .filter { it.isNotBlank() }
                                    .joinToString(" · ")
                        if (subtitle.isNotBlank()) {
                            Spacer(Modifier.height(2.dp))
                            Text(
                                subtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        } else if (state.errorMessage.isNotBlank()) {
                            Spacer(Modifier.height(2.dp))
                            Text(
                                state.errorMessage,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    if (isStarting || isStopping) {
                        LoadingIndicator(Modifier.size(36.dp))
                    }
                }
            }
        }

        HomeCardPair(
            modifier = Modifier.fillMaxWidth(),
            first = { cardModifier ->
                ModeCard(
                    stringResource(R.string.home_mode),
                    modeLabel(state.mode),
                    cardModifier,
                    enabled = !isStarting && !isStopping,
                    onClick = { showModeDialog = true },
                )
            },
            second = { cardModifier ->
                ModeCard(
                    stringResource(R.string.home_tun),
                    tunStackLabel(state.tunStack),
                    cardModifier,
                    enabled = isRunning,
                    onClick = { showTunStackDialog = true },
                )
            },
        )
    }

    OptionSelectDialog(
        show = showModeDialog,
        title = stringResource(R.string.home_switch_mode),
        options = MODE_OPTIONS,
        current = state.mode,
        onSelect = onSwitchMode,
        onDismiss = { showModeDialog = false },
    )

    OptionSelectDialog(
        show = showTunStackDialog,
        title = stringResource(R.string.home_switch_tun_stack),
        options = TUN_STACK_OPTIONS,
        current = state.tunStack,
        onSelect = onSwitchTunStack,
        onDismiss = { showTunStackDialog = false },
    )
}

@Composable
private fun formatStartupProgress(progress: StartupProgress): String =
    when (progress.stage) {
        StartupStage.Preparing -> stringResource(R.string.home_startup_preparing)
        StartupStage.EstablishingVpn -> stringResource(R.string.home_startup_establishing_vpn)
        StartupStage.StartingCore -> stringResource(R.string.home_startup_starting_core)
        StartupStage.ParsingConfig -> stringResource(R.string.home_startup_parsing_config)
        StartupStage.DownloadingGeo ->
            stringResource(R.string.home_startup_downloading_geo, progress.detail)
        StartupStage.LoadingGeo ->
            if (progress.total > 0) {
                stringResource(
                    R.string.home_startup_loading_geo_count,
                    progress.detail,
                    progress.total,
                )
            } else {
                stringResource(R.string.home_startup_loading_geo, progress.detail)
            }
        StartupStage.ApplyingRules -> stringResource(R.string.home_startup_applying_rules)
        StartupStage.StartingDns -> stringResource(R.string.home_startup_starting_dns)
        StartupStage.StartingListeners -> stringResource(R.string.home_startup_starting_listeners)
        StartupStage.LoadingProxyProviders ->
            if (progress.detail.isNotBlank()) {
                stringResource(
                    R.string.home_startup_proxy_provider,
                    progress.current,
                    progress.total,
                    progress.detail,
                )
            } else {
                stringResource(
                    R.string.home_startup_proxy_provider_count,
                    progress.current,
                    progress.total,
                )
            }
        StartupStage.LoadingRuleProviders ->
            if (progress.detail.isNotBlank()) {
                stringResource(
                    R.string.home_startup_rule_provider,
                    progress.current,
                    progress.total,
                    progress.detail,
                )
            } else {
                stringResource(
                    R.string.home_startup_rule_provider_count,
                    progress.current,
                    progress.total,
                )
            }
    }

@Composable
private fun ModeCard(
    title: String,
    value: String,
    modifier: Modifier,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    CustomPreferenceRow(modifier, enabled = enabled, onClick = onClick) {
        Column(Modifier.fillMaxWidth().padding(vertical = 14.dp)) {
            Text(
                title,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(4.dp))
            Text(value, style = MaterialTheme.typography.titleLarge)
        }
    }
}

private val MODE_OPTIONS = listOf("rule" to "Rule", "global" to "Global", "direct" to "Direct")

private val TUN_STACK_OPTIONS =
    listOf("mixed" to "Mixed", "gvisor" to "gVisor", "system" to "System", "mips" to "MIPS")

private fun modeLabel(mode: String): String =
    MODE_OPTIONS.firstOrNull { it.first == mode.lowercase() }?.second ?: mode.ifEmpty { "--" }

private fun tunStackLabel(stack: String): String =
    TUN_STACK_OPTIONS.firstOrNull { it.first == stack.lowercase() }?.second
        ?: stack.ifEmpty { "--" }

@Composable
private fun OptionSelectDialog(
    show: Boolean,
    title: String,
    options: List<Pair<String, String>>,
    current: String,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    if (show) {
        SettingsChoiceDialog(
            title = title,
            options = options.map { it.second },
            selectedIndex = options.indexOfFirst { it.first == current.lowercase() },
            onSelect = { index ->
                onSelect(options[index].first)
                onDismiss()
            },
            onDismissRequest = onDismiss,
            dismissLabel = stringResource(R.string.common_cancel),
        )
    }
}
