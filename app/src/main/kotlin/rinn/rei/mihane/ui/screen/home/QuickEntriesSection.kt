package rinn.rei.mihane.ui.screen.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import rinn.rei.mihane.R
import rinn.rei.mihane.ui.component.AppIcons
import rinn.rei.mihane.ui.component.material.PreferenceRow
import rinn.rei.mihane.ui.component.material.SettingsDimension

fun LazyListScope.quickEntriesSection(
    onNavigateLog: () -> Unit = {},
    onNavigateProvider: () -> Unit = {},
    onNavigateConnection: () -> Unit = {},
    onNavigateDnsQuery: () -> Unit = {},
) {
    item(key = "quick_entries") {
        QuickEntriesContent(
            onNavigateLog = onNavigateLog,
            onNavigateProvider = onNavigateProvider,
            onNavigateConnection = onNavigateConnection,
            onNavigateDnsQuery = onNavigateDnsQuery,
            horizontalPadding = HomeContentPadding,
        )
    }
}

@Composable
internal fun QuickEntriesContent(
    onNavigateLog: () -> Unit,
    onNavigateProvider: () -> Unit,
    onNavigateConnection: () -> Unit,
    onNavigateDnsQuery: () -> Unit,
    horizontalPadding: Dp = HomeContentPadding,
) {
    Column(
        modifier =
            Modifier.fillMaxWidth()
                .padding(horizontal = horizontalPadding)
                .padding(bottom = SettingsDimension.pageBottomPadding),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            text = stringResource(R.string.home_tools),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(start = 4.dp, top = 12.dp),
        )
        HomeCardPair(
            first = { cardModifier ->
                PreferenceRow(
                    title = stringResource(R.string.home_providers),
                    summary = stringResource(R.string.home_providers_subtitle),
                    modifier = cardModifier,
                    icon = AppIcons.Refresh,
                    onClick = onNavigateProvider,
                )
            },
            second = { cardModifier ->
                PreferenceRow(
                    title = stringResource(R.string.home_connections),
                    summary = stringResource(R.string.home_connections_subtitle),
                    modifier = cardModifier,
                    icon = AppIcons.Wifi,
                    onClick = onNavigateConnection,
                )
            },
        )
        HomeCardPair(
            first = { cardModifier ->
                PreferenceRow(
                    title = stringResource(R.string.home_logs),
                    summary = stringResource(R.string.home_logs_subtitle),
                    modifier = cardModifier,
                    icon = AppIcons.Info,
                    onClick = onNavigateLog,
                )
            },
            second = { cardModifier ->
                PreferenceRow(
                    title = stringResource(R.string.home_dns),
                    summary = stringResource(R.string.home_dns_subtitle),
                    modifier = cardModifier,
                    icon = AppIcons.Search,
                    onClick = onNavigateDnsQuery,
                )
            },
        )
    }
}
