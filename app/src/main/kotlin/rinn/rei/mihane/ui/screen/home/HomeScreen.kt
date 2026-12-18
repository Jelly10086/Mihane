package rinn.rei.mihane.ui.screen.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import rinn.rei.mihane.R
import rinn.rei.mihane.platform.StartupProgress
import rinn.rei.mihane.ui.component.material.SettingsCollapsingAppBarScaffold
import rinn.rei.mihane.ui.component.material.SettingsContent
import rinn.rei.mihane.ui.component.material.SettingsDimension
import rinn.rei.mihane.ui.util.WideDashboardMaxWidth
import rinn.rei.mihane.ui.util.rememberIsDualPane
import rinn.rei.mihane.util.formatUptime
import rinn.rei.mihane.viewmodel.HomeUiState
import rinn.rei.mihane.viewmodel.HomeViewModel
import rinn.rei.mihane.viewmodel.SpeedSnapshot
import rinn.rei.mihane.viewmodel.SystemInfoSnapshot

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    bottomPadding: Dp = 0.dp,
    uiState: HomeUiState = HomeUiState(),
    viewModel: HomeViewModel? = null,
    onRestart: () -> Unit = {},
    onStop: () -> Unit = {},
    onReload: () -> Unit = {},
    onTestLatency: () -> Unit = {},
    onNavigateLog: () -> Unit = {},
    onNavigateProvider: () -> Unit = {},
    onNavigateConnection: () -> Unit = {},
    onNavigateDnsQuery: () -> Unit = {},
    onStartProxy: () -> Unit = {},
    onSwitchMode: (String) -> Unit = {},
    onSwitchTunStack: (String) -> Unit = {},
) {
    val speed by
        (viewModel?.speedState?.collectAsStateWithLifecycle()
            ?: remember { mutableStateOf(SpeedSnapshot()) })
    val systemInfo by
        (viewModel?.systemInfoState?.collectAsStateWithLifecycle()
            ?: remember { mutableStateOf(SystemInfoSnapshot()) })
    val uptimeSeconds by
        (viewModel?.uptimeState?.collectAsStateWithLifecycle() ?: remember { mutableStateOf(-1L) })
    val startupProgress by
        (viewModel?.startupProgress?.collectAsStateWithLifecycle()
            ?: remember { mutableStateOf<StartupProgress?>(null) })
    val uptime = formatUptime(uptimeSeconds)

    var showSubscriptionTraffic by rememberSaveable { mutableStateOf(false) }
    var showSpeedDetail by rememberSaveable { mutableStateOf(false) }
    val topConnectionRates by
        (viewModel?.topConnectionRates?.collectAsStateWithLifecycle()
            ?: remember { mutableStateOf(null) })

    if (showSpeedDetail) {
        DisposableEffect(viewModel) {
            viewModel?.startConnectionRateTracking()
            onDispose { viewModel?.stopConnectionRateTracking() }
        }
    }
    LaunchedEffect(uiState.isRunning) { if (!uiState.isRunning) showSpeedDetail = false }

    val isDualPane = rememberIsDualPane()

    Box(modifier.fillMaxSize()) {
        SettingsCollapsingAppBarScaffold(
            title = stringResource(R.string.home_title),
            modifier = Modifier.fillMaxSize(),
        ) { innerPadding ->
            if (isDualPane) {
                SettingsContent(
                    modifier = Modifier.fillMaxSize(),
                    maxWidth = WideDashboardMaxWidth,
                ) {
                    Row(
                        modifier =
                            Modifier.fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(
                                    top = innerPadding.calculateTopPadding() + 8.dp,
                                    bottom = bottomPadding + 96.dp,
                                    start = HomeContentPadding,
                                    end = HomeContentPadding,
                                ),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            StatusContent(
                                state = uiState,
                                uptime = uptime,
                                startupProgress = startupProgress,
                                onSwitchMode = onSwitchMode,
                                onSwitchTunStack = onSwitchTunStack,
                                horizontalPadding = 0.dp,
                            )
                            LatencyContent(
                                state = uiState,
                                onTestLatency = onTestLatency,
                                horizontalPadding = 0.dp,
                            )
                            QuickEntriesContent(
                                onNavigateLog = onNavigateLog,
                                onNavigateProvider = onNavigateProvider,
                                onNavigateConnection = onNavigateConnection,
                                onNavigateDnsQuery = onNavigateDnsQuery,
                                horizontalPadding = 0.dp,
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            OverviewCardsContent(
                                speed = speed,
                                state = uiState,
                                showHeader = false,
                                horizontalPadding = 0.dp,
                                onSpeedClick = { showSpeedDetail = true },
                                onSubscriptionClick = {
                                    showSubscriptionTraffic = true
                                    viewModel?.refreshProviderTraffic()
                                },
                            )
                            SystemCardsContent(
                                systemInfo = systemInfo,
                                horizontalPadding = 0.dp,
                            )
                        }
                    }
                }
            } else {
                SettingsContent(modifier = Modifier.fillMaxSize()) {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding =
                            PaddingValues(
                                top = innerPadding.calculateTopPadding() + 4.dp,
                                bottom = bottomPadding + 96.dp,
                            ),
                    ) {
                        statusSection(
                            state = uiState,
                            uptime = uptime,
                            startupProgress = startupProgress,
                            onSwitchMode = onSwitchMode,
                            onSwitchTunStack = onSwitchTunStack,
                        )
                        overviewCardsSection(
                            speed = speed,
                            state = uiState,
                            onSpeedClick = { showSpeedDetail = true },
                            onSubscriptionClick = {
                                showSubscriptionTraffic = true
                                viewModel?.refreshProviderTraffic()
                            },
                        )
                        systemCardsSection(systemInfo = systemInfo)
                        latencySection(uiState, onTestLatency)
                        quickEntriesSection(
                            onNavigateLog = onNavigateLog,
                            onNavigateProvider = onNavigateProvider,
                            onNavigateConnection = onNavigateConnection,
                            onNavigateDnsQuery = onNavigateDnsQuery,
                        )
                    }
                }
            }
        }

        ProxyPowerMenu(
            onRestart = onRestart,
            onStop = onStop,
            onReload = onReload,
            onStart = onStartProxy,
            isRunning = uiState.isRunning,
            isStarting = uiState.isStarting,
            isStopping = uiState.isStopping,
            modifier =
                Modifier.align(Alignment.BottomEnd)
                    .padding(
                        end = SettingsDimension.pagePadding - 8.dp,
                        bottom = bottomPadding + 8.dp,
                    ),
        )
    }

    SpeedDetailSheet(
        show = showSpeedDetail,
        rates = topConnectionRates,
        onDismiss = { showSpeedDetail = false },
    )

    SubscriptionTrafficDialog(
        show = showSubscriptionTraffic,
        providers = uiState.providerTraffic,
        isLoading = uiState.isProviderTrafficLoading,
        loadFailed = uiState.providerTrafficLoadFailed,
        onUpdateAll = { viewModel?.updateAllProviders() },
        onDismiss = { showSubscriptionTraffic = false },
    )
}
