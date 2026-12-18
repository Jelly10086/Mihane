package rinn.rei.mihane.ui.screen.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
import rinn.rei.mihane.R
import rinn.rei.mihane.domain.model.SubscriptionInfo
import rinn.rei.mihane.ui.component.material.CustomPreferenceRow
import rinn.rei.mihane.ui.component.material.SettingsDimension
import rinn.rei.mihane.ui.component.material.SettingsSectionHeader
import rinn.rei.mihane.ui.theme.StatusColors
import rinn.rei.mihane.util.FormatUtils
import rinn.rei.mihane.viewmodel.HomeUiState
import rinn.rei.mihane.viewmodel.SpeedSnapshot

fun LazyListScope.overviewCardsSection(
    speed: SpeedSnapshot = SpeedSnapshot(),
    state: HomeUiState = HomeUiState(),
    onSpeedClick: () -> Unit = {},
    onSubscriptionClick: () -> Unit = {},
) {
    item(key = "overview_cards") {
        OverviewCardsContent(
            speed = speed,
            state = state,
            showHeader = true,
            horizontalPadding = HomeContentPadding,
            onSpeedClick = onSpeedClick,
            onSubscriptionClick = onSubscriptionClick,
        )
    }
}

@Composable
internal fun OverviewCardsContent(
    speed: SpeedSnapshot,
    state: HomeUiState,
    showHeader: Boolean,
    horizontalPadding: Dp,
    onSpeedClick: () -> Unit,
    onSubscriptionClick: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        if (showHeader) {
            SettingsSectionHeader(title = stringResource(R.string.home_overview))
        }
        HomeCardPair(
            modifier =
                Modifier.fillMaxWidth()
                    .padding(horizontal = horizontalPadding)
                    .padding(bottom = if (showHeader) 10.dp else 0.dp),
            first = { cardModifier ->
                SpeedCard(cardModifier, speed, state.isRunning, onSpeedClick)
            },
            second = { cardModifier ->
                SubscriptionCard(
                    cardModifier,
                    state.subscription,
                    state.isRunning,
                    onSubscriptionClick,
                )
            },
        )
    }
}

@Composable
private fun SpeedCard(
    modifier: Modifier = Modifier,
    speed: SpeedSnapshot,
    isRunning: Boolean,
    onClick: () -> Unit,
) {
    CustomPreferenceRow(modifier = modifier, onClick = if (isRunning) onClick else null) {
        Column(
            Modifier.fillMaxWidth()
                .padding(vertical = SettingsDimension.preferenceVerticalPadding)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                TrafficSparkline(
                    modifier = Modifier.matchParentSize(),
                    history = speed.history,
                    uploadColor = StatusColors.trafficUpload,
                    downloadColor = StatusColors.trafficDownload,
                )
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(R.string.home_speed),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        BadgeLabel("NET")
                    }
                    InfoRow(
                        stringResource(R.string.home_upload),
                        speed.uploadSpeed,
                        Modifier.padding(top = 8.dp),
                    )
                    InfoRow(
                        stringResource(R.string.home_download),
                        speed.downloadSpeed,
                        Modifier.padding(top = 4.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun SubscriptionCard(
    modifier: Modifier = Modifier,
    subscription: SubscriptionInfo?,
    isRunning: Boolean,
    onClick: () -> Unit,
) {
    val total = subscription?.Total?.coerceAtLeast(0) ?: 0
    val used = subscription?.let { (it.Upload + it.Download).coerceAtLeast(0) } ?: 0
    val hasQuota = total > 0
    val progress = if (hasQuota) (used.toFloat() / total.toFloat()).coerceIn(0f, 1f) else 0f

    CustomPreferenceRow(modifier = modifier, onClick = if (isRunning) onClick else null) {
        Column(
            Modifier.fillMaxWidth()
                .padding(vertical = SettingsDimension.preferenceVerticalPadding)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(R.string.home_subscription),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        BadgeLabel(if (hasQuota) "${(progress * 100).roundToInt()}%" else "SUB")
                    }
                    InfoRow(
                        stringResource(R.string.home_used),
                        FormatUtils.formatBytes(used),
                        Modifier.padding(top = 8.dp),
                    )
                    InfoRow(
                        stringResource(R.string.home_total),
                        if (hasQuota) FormatUtils.formatBytes(total) else "--",
                        Modifier.padding(top = 4.dp),
                    )
                    if (hasQuota) {
                        SubscriptionUsageBar(
                            Modifier.fillMaxWidth().padding(top = 12.dp),
                            progress,
                            StatusColors.usage(progress),
                        )
                    }
                }
            }
        }
    }
}
