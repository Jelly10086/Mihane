package rinn.rei.mihane.ui.screen.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import rinn.rei.mihane.R
import rinn.rei.mihane.ui.component.AppIcons
import rinn.rei.mihane.ui.component.material.CustomPreferenceRow
import rinn.rei.mihane.ui.component.material.SettingsDimension
import rinn.rei.mihane.ui.theme.StatusColors
import rinn.rei.mihane.util.FormatUtils
import rinn.rei.mihane.viewmodel.HomeUiState

fun LazyListScope.latencySection(
    state: HomeUiState = HomeUiState(),
    onTestLatency: () -> Unit = {},
) {
    item(key = "latency") {
        LatencyContent(
            state = state,
            onTestLatency = onTestLatency,
            horizontalPadding = HomeContentPadding,
        )
    }
}

@Composable
internal fun LatencyContent(
    state: HomeUiState,
    onTestLatency: () -> Unit,
    horizontalPadding: Dp = HomeContentPadding,
) {
    val delays = listOf(state.latencyXiaomi, state.latencyCloudflare, state.latencyGoogle)
    val tested = delays.any { it >= 0 }
    val worst = if (delays.any { it < 0 }) -1 else delays.max()
    val statusColor =
        if (tested && !state.isTestingLatency) StatusColors.delay(worst) else StatusColors.neutral
    val statusText =
        when {
            state.isTestingLatency -> stringResource(R.string.home_latency_testing)
            !tested -> "--"
            worst < 0 -> stringResource(R.string.home_latency_high)
            worst >= 500 -> stringResource(R.string.home_latency_high)
            worst >= 200 -> stringResource(R.string.home_latency_slow)
            else -> FormatUtils.formatLatency(worst)
        }

    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = horizontalPadding)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 4.dp, top = 12.dp, bottom = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.home_latency),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f),
            )
            if (state.isRunning) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    if (!state.latencyViaRules) {
                        Text(
                            text = stringResource(R.string.home_latency_not_via_rules),
                            style = MaterialTheme.typography.bodySmall,
                            color = StatusColors.warning,
                        )
                    }
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.bodySmall,
                        color = statusColor,
                    )
                    Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(statusColor))
                    if (state.isTestingLatency) {
                        LoadingIndicator(Modifier.size(32.dp))
                    } else {
                        FilledTonalIconButton(
                            onClick = onTestLatency,
                            modifier = Modifier.size(32.dp),
                            shapes = IconButtonDefaults.shapes(),
                        ) {
                            Icon(
                                AppIcons.Refresh,
                                stringResource(R.string.common_refresh),
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }
        }

        CustomPreferenceRow(modifier = Modifier.fillMaxWidth()) {
            Column(
                Modifier.fillMaxWidth()
                    .padding(vertical = SettingsDimension.preferenceVerticalPadding)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    LatencyItem("Xiaomi", state.latencyXiaomi, tested, Modifier.weight(1f))
                    LatencyItem("Cloudflare", state.latencyCloudflare, tested, Modifier.weight(1f))
                    LatencyItem("Google", state.latencyGoogle, tested, Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun LatencyItem(name: String, delay: Int, tested: Boolean, modifier: Modifier) {
    val color = StatusColors.delay(if (delay < 0 && !tested) null else delay)

    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = name,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(color))
        }
        Spacer(Modifier.height(2.dp))
        Text(
            text = FormatUtils.formatLatency(delay),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}
