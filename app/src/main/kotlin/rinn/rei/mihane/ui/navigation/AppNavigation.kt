package rinn.rei.mihane.ui.navigation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuOpen
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalFloatingToolbar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ShortNavigationBar
import androidx.compose.material3.ShortNavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.WideNavigationRail
import androidx.compose.material3.WideNavigationRailDefaults
import androidx.compose.material3.WideNavigationRailItem
import androidx.compose.material3.WideNavigationRailValue
import androidx.compose.material3.rememberWideNavigationRailState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.job
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import rinn.rei.mihane.BuildConfig
import rinn.rei.mihane.DeepLinkImportRequest
import rinn.rei.mihane.R
import rinn.rei.mihane.platform.BootStartManager
import rinn.rei.mihane.platform.FilePicker
import rinn.rei.mihane.platform.PlatformStorage
import rinn.rei.mihane.platform.StorageKeys
import rinn.rei.mihane.platform.WifiPolicyController
import rinn.rei.mihane.ui.component.AppIcons
import rinn.rei.mihane.ui.component.material.LocalEmbeddedPane
import rinn.rei.mihane.ui.screen.connection.ConnectionScreen
import rinn.rei.mihane.ui.screen.dns.DnsQueryScreen
import rinn.rei.mihane.ui.screen.home.HomeScreen
import rinn.rei.mihane.ui.screen.log.LogScreen
import rinn.rei.mihane.ui.screen.provider.ProviderScreen
import rinn.rei.mihane.ui.screen.proxy.ProxyScreen
import rinn.rei.mihane.ui.screen.settings.AboutScreen
import rinn.rei.mihane.ui.screen.settings.AppProxyScreen
import rinn.rei.mihane.ui.screen.settings.AutomationScreen
import rinn.rei.mihane.ui.screen.settings.BackupRestoreScreen
import rinn.rei.mihane.ui.screen.settings.ExternalControlScreen
import rinn.rei.mihane.ui.screen.settings.FileManagerEditorScreen
import rinn.rei.mihane.ui.screen.settings.FileManagerScreen
import rinn.rei.mihane.ui.screen.settings.MetaSettingsScreen
import rinn.rei.mihane.ui.screen.settings.NetworkSettingsScreen
import rinn.rei.mihane.ui.screen.settings.SettingsScreen
import rinn.rei.mihane.ui.screen.settings.ThemeSettingsScreen
import rinn.rei.mihane.ui.screen.settings.VpnSettingsScreen
import rinn.rei.mihane.ui.screen.settings.WifiPolicyScreen
import rinn.rei.mihane.ui.screen.subscription.SubscriptionAddScreen
import rinn.rei.mihane.ui.screen.subscription.SubscriptionAddUrlScreen
import rinn.rei.mihane.ui.screen.subscription.SubscriptionEditScreen
import rinn.rei.mihane.ui.screen.subscription.SubscriptionScreen
import rinn.rei.mihane.ui.theme.ThemeConfig
import rinn.rei.mihane.ui.util.rememberIsDualPane
import rinn.rei.mihane.ui.util.rememberIsWideScreen
import rinn.rei.mihane.viewmodel.AppProxyViewModel
import rinn.rei.mihane.viewmodel.AutomationViewModel
import rinn.rei.mihane.viewmodel.BackupViewModel
import rinn.rei.mihane.viewmodel.ConnectionViewModel
import rinn.rei.mihane.viewmodel.DnsQueryViewModel
import rinn.rei.mihane.viewmodel.ExternalControlViewModel
import rinn.rei.mihane.viewmodel.HomeUiState
import rinn.rei.mihane.viewmodel.HomeViewModel
import rinn.rei.mihane.viewmodel.LogViewModel
import rinn.rei.mihane.viewmodel.MetaSettingsViewModel
import rinn.rei.mihane.viewmodel.NetworkSettingsViewModel
import rinn.rei.mihane.viewmodel.ProviderViewModel
import rinn.rei.mihane.viewmodel.ProxyViewModel
import rinn.rei.mihane.viewmodel.SubscriptionViewModel

private val NavBackStackSaver =
    Saver<SnapshotStateList<Route>, List<String>>(
        save = { backStack ->
            backStack
                .map { Json.encodeToString<Route>(it) }
                .ifEmpty { listOf(Json.encodeToString<Route>(Route.Main)) }
        },
        restore = { savedRoutes ->
            val restoredRoutes =
                savedRoutes.mapNotNull { value ->
                    runCatching { Json.decodeFromString<Route>(value) }.getOrNull()
                }
            mutableStateListOf<Route>().apply {
                if (restoredRoutes.isEmpty()) {
                    add(Route.Main)
                } else {
                    if (restoredRoutes.first() !is Route.Main) add(Route.Main)
                    addAll(restoredRoutes)
                }
            }
        },
    )

private val SettingsDetailSaver =
    Saver<Route, String>(
        save = { Json.encodeToString<Route>(it) },
        restore = {
            runCatching { Json.decodeFromString<Route>(it) }.getOrDefault(Route.VpnSettings)
        },
    )

val LocalMainPagerState =
    staticCompositionLocalOf<MainPagerState> { error("LocalMainPagerState not provided") }

@Composable
fun AppNavigation(
    themeConfig: ThemeConfig = ThemeConfig(),
    onThemeConfigChange: (ThemeConfig) -> Unit = {},
    homeViewModel: HomeViewModel? = null,
    subscriptionViewModel: SubscriptionViewModel? = null,
    proxyViewModel: ProxyViewModel? = null,
    logViewModel: LogViewModel? = null,
    providerViewModel: ProviderViewModel? = null,
    connectionViewModel: ConnectionViewModel? = null,
    dnsQueryViewModel: DnsQueryViewModel? = null,
    networkSettingsViewModel: NetworkSettingsViewModel? = null,
    metaSettingsViewModel: MetaSettingsViewModel? = null,
    externalControlViewModel: ExternalControlViewModel? = null,
    automationViewModel: AutomationViewModel? = null,
    appProxyViewModel: AppProxyViewModel? = null,
    filePicker: FilePicker? = null,
    storage: PlatformStorage? = null,
    bootStartManager: BootStartManager? = null,
    mihomoVersion: String = BuildConfig.MIHOMO_VERSION,
    onScanQR: ((callback: (String?) -> Unit) -> Unit)? = null,
    wifiPolicyController: WifiPolicyController? = null,
    onRequestWifiPermission: (((Boolean) -> Unit) -> Unit)? = null,
    onPredictiveBackChange: ((Boolean) -> Unit)? = null,
    onHideTaskCardChange: ((Boolean) -> Unit)? = null,
    deepLinkImport: DeepLinkImportRequest? = null,
    onDeepLinkImportConsumed: () -> Unit = {},
    backupViewModel: BackupViewModel? = null,
    onRestartApp: () -> Unit = {},
) {
    val backStack =
        rememberSaveable(saver = NavBackStackSaver) { mutableStateListOf<Route>(Route.Main) }
    val navigator = remember(backStack) { Navigator(backStack) }
    val pagerState = rememberPagerState(pageCount = { 4 })
    val mainPagerState = rememberMainPagerState(pagerState = pagerState, animatePageChanges = true)

    LaunchedEffect(deepLinkImport) {
        if (deepLinkImport != null) {
            navigator.popUntil { key -> key is Route.Main }
            mainPagerState.animateToPage(2)
            navigator.push(
                Route.SubscriptionAddUrl(
                    initialUrl = deepLinkImport.url,
                    initialName = deepLinkImport.name,
                    initialIntervalText = deepLinkImport.intervalText,
                )
            )
            onDeepLinkImportConsumed()
        }
    }

    LaunchedEffect(mainPagerState.pagerState.currentPage) {
        mainPagerState.syncPage()
        if (mainPagerState.pagerState.currentPage == 1) proxyViewModel?.loadProxies()
    }

    MainScreenBackHandler(mainPagerState, navigator)

    val renderSettingsDetail: @Composable (Route, () -> Unit) -> Unit = { route, onBack ->
        val uriHandler = LocalUriHandler.current
        when (route) {
            Route.VpnSettings ->
                storage?.let {
                    VpnSettingsScreen(
                        storage = it,
                        isSystemProxySupported = true,
                        onBack = onBack,
                    )
                }

            Route.NetworkSettings ->
                networkSettingsViewModel?.let { NetworkSettingsScreen(viewModel = it, onBack = onBack) }

            Route.MetaSettings ->
                metaSettingsViewModel?.let { MetaSettingsScreen(viewModel = it, onBack = onBack) }

            Route.ExternalControl ->
                externalControlViewModel?.let { ExternalControlScreen(viewModel = it, onBack = onBack) }

            Route.Automation ->
                automationViewModel?.let { AutomationScreen(viewModel = it, onBack = onBack) }

            Route.AppProxy ->
                appProxyViewModel?.let { AppProxyScreen(viewModel = it, onBack = onBack) }

            Route.WifiPolicy ->
                storage?.let {
                    WifiPolicyScreen(
                        storage = it,
                        controller = wifiPolicyController,
                        onRequestPermission = onRequestWifiPermission,
                        onBack = onBack,
                    )
                }

            Route.ThemeSettings ->
                storage?.let {
                    ThemeSettingsScreen(
                        storage = it,
                        themeConfig = themeConfig,
                        onThemeConfigChange = onThemeConfigChange,
                        onPredictiveBackChange = onPredictiveBackChange,
                        onBack = onBack,
                    )
                }

            Route.BackupRestore ->
                if (backupViewModel != null && storage != null) {
                    BackupRestoreScreen(
                        viewModel = backupViewModel,
                        storage = storage,
                        filePicker = filePicker,
                        onRestartApp = onRestartApp,
                        onBack = onBack,
                    )
                }

            Route.FileManager ->
                FileManagerScreen(
                    subscriptionViewModel = subscriptionViewModel,
                    onBack = onBack,
                    onOpenFile = { uuid, relPath ->
                        navigator.push(Route.FileManagerEditor(uuid, relPath))
                    },
                )

            Route.About ->
                AboutScreen(
                    onBack = onBack,
                    mihomoVersion = mihomoVersion,
                    onOpenUrl = { url -> uriHandler.openUri(url) },
                )

            else -> Unit
        }
    }

    CompositionLocalProvider(
        LocalNavigator provides navigator,
        LocalMainPagerState provides mainPagerState,
    ) {
        NavDisplay(
            backStack = backStack,
            entryDecorators = listOf(rememberSaveableStateHolderNavEntryDecorator()),
            onBack = { navigator.pop() },
            transitionSpec = { settingsTransition(back = false) },
            popTransitionSpec = { settingsTransition(back = true) },
            predictivePopTransitionSpec = { _ -> settingsTransition(back = true) },
            entryProvider =
                entryProvider {
                    entry<Route.Main> {
                        MainPage(
                            homeViewModel = homeViewModel,
                            proxyViewModel = proxyViewModel,
                            subscriptionViewModel = subscriptionViewModel,
                            navigator = navigator,
                            mainPagerState = mainPagerState,
                            bootStartManager = bootStartManager,
                            themeConfig = themeConfig,
                            storage = storage,
                            onHideTaskCardChange = onHideTaskCardChange,
                            renderSettingsDetail = renderSettingsDetail,
                        )
                    }
                    entry<Route.SubscriptionAdd> {
                        var fileImportError by rememberSaveable { mutableStateOf("") }
                        SubscriptionAddScreen(
                            viewModel = subscriptionViewModel,
                            error = fileImportError,
                            onBack = { navigator.pop() },
                            onPickFile = {
                                filePicker?.pickYamlFile { result ->
                                    if (result != null && subscriptionViewModel != null) {
                                        fileImportError = ""
                                        subscriptionViewModel.addFromFile(
                                            fileName = result.fileName,
                                            content = result.content,
                                            onComplete = {
                                                navigator.popUntil { key -> key is Route.Main }
                                            },
                                            onError = { fileImportError = it },
                                        )
                                    }
                                }
                            },
                            onNavigateUrl = { navigator.push(Route.SubscriptionAddUrl()) },
                            onScanQR =
                                if (onScanQR != null) {
                                    {
                                        onScanQR { url ->
                                            if (url != null) {
                                                navigator.push(
                                                    Route.SubscriptionAddUrl(initialUrl = url)
                                                )
                                            }
                                        }
                                    }
                                } else null,
                        )
                    }
                    entry<Route.SubscriptionAddUrl> { route ->
                        subscriptionViewModel?.let {
                            SubscriptionAddUrlScreen(
                                viewModel = it,
                                initialUrl = route.initialUrl,
                                initialName = route.initialName,
                                initialIntervalText = route.initialIntervalText,
                                onBack = { navigator.pop() },
                                onSaved = { navigator.popUntil { key -> key is Route.Main } },
                            )
                        }
                    }
                    entry<Route.SubscriptionEdit> { route ->
                        subscriptionViewModel?.let {
                            SubscriptionEditScreen(
                                uuid = route.uuid,
                                viewModel = it,
                                onBack = { navigator.pop() },
                                onSaved = { navigator.pop() },
                            )
                        }
                    }
                    entry<Route.Log> {
                        logViewModel?.let { LogScreen(viewModel = it, onBack = { navigator.pop() }) }
                    }
                    entry<Route.Provider> {
                        providerViewModel?.let {
                            ProviderScreen(viewModel = it, onBack = { navigator.pop() })
                        }
                    }
                    entry<Route.Connection> {
                        connectionViewModel?.let {
                            ConnectionScreen(viewModel = it, onBack = { navigator.pop() })
                        }
                    }
                    entry<Route.DnsQuery> {
                        dnsQueryViewModel?.let {
                            DnsQueryScreen(viewModel = it, onBack = { navigator.pop() })
                        }
                    }
                    entry<Route.VpnSettings> { renderSettingsDetail(Route.VpnSettings) { navigator.pop() } }
                    entry<Route.NetworkSettings> { renderSettingsDetail(Route.NetworkSettings) { navigator.pop() } }
                    entry<Route.MetaSettings> { renderSettingsDetail(Route.MetaSettings) { navigator.pop() } }
                    entry<Route.AppProxy> { renderSettingsDetail(Route.AppProxy) { navigator.pop() } }
                    entry<Route.WifiPolicy> { renderSettingsDetail(Route.WifiPolicy) { navigator.pop() } }
                    entry<Route.ThemeSettings> { renderSettingsDetail(Route.ThemeSettings) { navigator.pop() } }
                    entry<Route.ExternalControl> { renderSettingsDetail(Route.ExternalControl) { navigator.pop() } }
                    entry<Route.Automation> { renderSettingsDetail(Route.Automation) { navigator.pop() } }
                    entry<Route.BackupRestore> { renderSettingsDetail(Route.BackupRestore) { navigator.pop() } }
                    entry<Route.FileManager> { renderSettingsDetail(Route.FileManager) { navigator.pop() } }
                    entry<Route.FileManagerEditor> { route ->
                        FileManagerEditorScreen(
                            uuid = route.uuid,
                            relativePath = route.relativePath,
                            subscriptionViewModel = subscriptionViewModel,
                            onBack = { navigator.pop() },
                        )
                    }
                    entry<Route.About> { renderSettingsDetail(Route.About) { navigator.pop() } }
                },
        )
    }
}

@Composable
private fun MainPage(
    homeViewModel: HomeViewModel?,
    proxyViewModel: ProxyViewModel?,
    subscriptionViewModel: SubscriptionViewModel?,
    navigator: Navigator,
    mainPagerState: MainPagerState,
    bootStartManager: BootStartManager? = null,
    themeConfig: ThemeConfig = ThemeConfig(),
    storage: PlatformStorage? = null,
    onHideTaskCardChange: ((Boolean) -> Unit)? = null,
    renderSettingsDetail: @Composable (Route, () -> Unit) -> Unit,
) {
    val homeUiState = homeViewModel?.uiState?.collectAsStateWithLifecycle()?.value ?: HomeUiState()
    val selectedPage = mainPagerState.selectedPage
    val isWideScreen = rememberIsWideScreen()
    val isDualPane = rememberIsDualPane()
    var selectedSettingsRoute by
        rememberSaveable(stateSaver = SettingsDetailSaver) { mutableStateOf(Route.VpnSettings) }

    fun openSettings(route: Route) {
        if (isDualPane) {
            selectedSettingsRoute = route
        } else {
            navigator.push(route)
        }
    }

    val pagerContent: @Composable (Modifier, Dp) -> Unit = { pagerModifier, bottomPadding ->
        HorizontalPager(
            modifier = pagerModifier,
            state = mainPagerState.pagerState,
            verticalAlignment = Alignment.Top,
            userScrollEnabled = !(isDualPane && selectedPage == 3),
        ) { page ->
            when (page) {
                0 ->
                    HomeScreen(
                        bottomPadding = bottomPadding,
                        uiState = homeUiState,
                        viewModel = homeViewModel,
                        onRestart = { homeViewModel?.restartProxy() },
                        onStop = { homeViewModel?.stopProxy() },
                        onReload = { homeViewModel?.reloadConfig() },
                        onTestLatency = { homeViewModel?.testLatency() },
                        onNavigateLog = { navigator.push(Route.Log) },
                        onNavigateProvider = { navigator.push(Route.Provider) },
                        onNavigateConnection = { navigator.push(Route.Connection) },
                        onNavigateDnsQuery = { navigator.push(Route.DnsQuery) },
                        onStartProxy = { homeViewModel?.startProxy() },
                        onSwitchMode = { homeViewModel?.switchMode(it) },
                        onSwitchTunStack = { homeViewModel?.switchTunStack(it) },
                    )

                1 -> ProxyScreen(bottomPadding = bottomPadding, viewModel = proxyViewModel)

                2 ->
                    subscriptionViewModel?.let {
                        SubscriptionScreen(
                            viewModel = it,
                            bottomPadding = bottomPadding,
                            onNavigateAdd = { navigator.push(Route.SubscriptionAdd) },
                            onNavigateEdit = { uuid ->
                                navigator.push(Route.SubscriptionEdit(uuid))
                            },
                            onActiveChanged = { homeViewModel?.onActiveSubscriptionChanged() },
                        )
                    }

                3 ->
                    if (isDualPane) {
                        Row(
                            Modifier.fillMaxSize()
                                .background(MaterialTheme.colorScheme.surfaceContainer)
                        ) {
                            SettingsScreen(
                                modifier = Modifier.width(340.dp).fillMaxHeight(),
                                bottomPadding = bottomPadding,
                                selectedDetail = selectedSettingsRoute,
                                onNavigateVpnSettings = { openSettings(Route.VpnSettings) },
                                onNavigateNetworkSettings = { openSettings(Route.NetworkSettings) },
                                onNavigateMetaSettings = { openSettings(Route.MetaSettings) },
                                onNavigateExternalControl = { openSettings(Route.ExternalControl) },
                                onNavigateAutomation = { openSettings(Route.Automation) },
                                onNavigateAppProxy = { openSettings(Route.AppProxy) },
                                onNavigateWifiPolicy = { openSettings(Route.WifiPolicy) },
                                onNavigateThemeSettings = { openSettings(Route.ThemeSettings) },
                                onNavigateFileManager = { openSettings(Route.FileManager) },
                                onNavigateBackup = { openSettings(Route.BackupRestore) },
                                onNavigateAbout = { openSettings(Route.About) },
                                bootStartManager = bootStartManager,
                                storage = storage,
                                onHideTaskCardChange = onHideTaskCardChange,
                            )
                            VerticalDivider(
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                            )
                            Box(Modifier.weight(1f).fillMaxHeight()) {
                                CompositionLocalProvider(LocalEmbeddedPane provides true) {
                                    renderSettingsDetail(selectedSettingsRoute) {}
                                }
                            }
                        }
                    } else {
                        SettingsScreen(
                            bottomPadding = bottomPadding,
                            onNavigateVpnSettings = { openSettings(Route.VpnSettings) },
                            onNavigateNetworkSettings = { openSettings(Route.NetworkSettings) },
                            onNavigateMetaSettings = { openSettings(Route.MetaSettings) },
                            onNavigateExternalControl = { openSettings(Route.ExternalControl) },
                            onNavigateAutomation = { openSettings(Route.Automation) },
                            onNavigateAppProxy = { openSettings(Route.AppProxy) },
                            onNavigateWifiPolicy = { openSettings(Route.WifiPolicy) },
                            onNavigateThemeSettings = { openSettings(Route.ThemeSettings) },
                            onNavigateFileManager = { openSettings(Route.FileManager) },
                            onNavigateBackup = { openSettings(Route.BackupRestore) },
                            onNavigateAbout = { openSettings(Route.About) },
                            bootStartManager = bootStartManager,
                            storage = storage,
                            onHideTaskCardChange = onHideTaskCardChange,
                        )
                    }
            }
        }
    }

    val labels =
        listOf(
                R.string.nav_home,
                R.string.nav_proxy,
                R.string.nav_subscription,
                R.string.nav_settings,
            )
            .map { stringResource(it) }
    val icons = listOf(AppIcons.Home, AppIcons.Tune, AppIcons.UploadCloud, AppIcons.Settings)

    when {
        themeConfig.floatingNavigationBar -> {
            FloatingNavigationScaffold(
                labels = labels,
                icons = icons,
                selectedPage = selectedPage,
                onSelectPage = { mainPagerState.animateToPage(it) },
                pagerContent = pagerContent,
            )
        }

        isWideScreen -> {
            val savedExpanded =
                remember(storage) {
                    storage?.getString(StorageKeys.NAV_RAIL_EXPANDED, "false") == "true"
                }
            val railState =
                rememberWideNavigationRailState(
                    initialValue =
                        if (savedExpanded) WideNavigationRailValue.Expanded
                        else WideNavigationRailValue.Collapsed
                )
            val scope = rememberCoroutineScope()
            val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

            Row(
                modifier =
                    Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surfaceContainer)
            ) {
                WideNavigationRail(
                    state = railState,
                    colors =
                        WideNavigationRailDefaults.colors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                        ),
                    header = {
                        val isExpanded = railState.targetValue == WideNavigationRailValue.Expanded
                        IconButton(
                            onClick = {
                                val nextExpanded = !isExpanded
                                storage?.putString(
                                    StorageKeys.NAV_RAIL_EXPANDED,
                                    nextExpanded.toString(),
                                )
                                scope.launch {
                                    if (nextExpanded) railState.expand() else railState.collapse()
                                }
                            },
                            modifier = Modifier.padding(start = 18.dp, top = 4.dp),
                            shapes = IconButtonDefaults.shapes(),
                        ) {
                            Icon(
                                imageVector =
                                    if (isExpanded) Icons.AutoMirrored.Rounded.MenuOpen
                                    else Icons.Rounded.Menu,
                                contentDescription = null,
                            )
                        }
                    },
                ) {
                    val railExpanded = railState.targetValue == WideNavigationRailValue.Expanded
                    labels.forEachIndexed { index, label ->
                        WideNavigationRailItem(
                            railExpanded = railExpanded,
                            selected = selectedPage == index,
                            onClick = { mainPagerState.animateToPage(index) },
                            icon = { Icon(icons[index], contentDescription = label) },
                            label = {
                                Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            },
                        )
                    }
                }
                Box(Modifier.weight(1f).fillMaxHeight()) {
                    pagerContent(Modifier.fillMaxSize(), navBarBottom)
                }
            }
        }

        else -> {
            Scaffold(
                containerColor = MaterialTheme.colorScheme.surfaceContainer,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                bottomBar = {
                    ShortNavigationBar(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    ) {
                        labels.forEachIndexed { index, label ->
                            ShortNavigationBarItem(
                                selected = selectedPage == index,
                                onClick = { mainPagerState.animateToPage(index) },
                                icon = { Icon(icons[index], contentDescription = label) },
                                label = {
                                    Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                },
                            )
                        }
                    }
                },
            ) { padding ->
                pagerContent(Modifier.fillMaxSize(), padding.calculateBottomPadding())
            }
        }
    }
}

@Composable
private fun FloatingNavigationScaffold(
    labels: List<String>,
    icons: List<androidx.compose.ui.graphics.vector.ImageVector>,
    selectedPage: Int,
    onSelectPage: (Int) -> Unit,
    pagerContent: @Composable (Modifier, Dp) -> Unit,
) {
    val navigationSizeMotion = MaterialTheme.motionScheme.defaultSpatialSpec<IntSize>()
    val navigationFadeMotion = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val floatingBottomClearance = navBarBottom + 88.dp

    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surfaceContainer)) {
        pagerContent(Modifier.fillMaxSize(), floatingBottomClearance)

        Box(
            modifier =
                Modifier.align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
            contentAlignment = Alignment.Center,
        ) {
            HorizontalFloatingToolbar(
                expanded = true,
                modifier = Modifier.selectableGroup(),
                expandedShadowElevation = 6.dp,
                collapsedShadowElevation = 6.dp,
            ) {
                labels.forEachIndexed { index, label ->
                    val selected = selectedPage == index
                    val itemModifier =
                        Modifier.semantics {
                            this.selected = selected
                            role = Role.Tab
                        }
                    AnimatedContent(
                        targetState = selected,
                        modifier = itemModifier,
                        label = "navigation-$index",
                        transitionSpec = {
                            (fadeIn(navigationFadeMotion) togetherWith
                                    fadeOut(navigationFadeMotion))
                                .using(SizeTransform { _, _ -> navigationSizeMotion })
                        },
                    ) { isSelected ->
                        if (isSelected) {
                            FilledTonalButton(
                                onClick = { onSelectPage(index) },
                                contentPadding = PaddingValues(horizontal = 14.dp),
                            ) {
                                Icon(icons[index], null, Modifier.size(22.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        } else {
                            IconButton(onClick = { onSelectPage(index) }) {
                                Icon(icons[index], label)
                            }
                        }
                    }
                }
            }
        }
    }
}

// === MainPagerState ===

@Stable
class MainPagerState(
    val pagerState: PagerState,
    private val coroutineScope: CoroutineScope,
    private val animatePageChanges: Boolean,
) {
    var selectedPage by mutableIntStateOf(pagerState.currentPage)
        private set

    var isNavigating by mutableStateOf(false)
        private set

    private var navJob: Job? = null

    fun animateToPage(targetIndex: Int) {
        if (targetIndex == selectedPage) return

        navJob?.cancel()
        selectedPage = targetIndex
        isNavigating = true

        navJob =
            coroutineScope.launch {
                val myJob = coroutineContext.job
                try {
                    if (animatePageChanges) {
                        pagerState.animateScrollToPage(targetIndex)
                    } else {
                        pagerState.scrollToPage(targetIndex)
                    }
                } finally {
                    if (navJob == myJob) {
                        isNavigating = false
                        if (pagerState.currentPage != targetIndex) {
                            selectedPage = pagerState.currentPage
                        }
                    }
                }
            }
    }

    fun syncPage() {
        if (!isNavigating && selectedPage != pagerState.currentPage) {
            selectedPage = pagerState.currentPage
        }
    }
}

@Composable
fun rememberMainPagerState(
    pagerState: PagerState,
    coroutineScope: CoroutineScope = rememberCoroutineScope(),
    animatePageChanges: Boolean = true,
): MainPagerState =
    remember(pagerState, coroutineScope, animatePageChanges) {
        MainPagerState(pagerState, coroutineScope, animatePageChanges)
    }

// === 返回键处理 ===

@Composable
private fun MainScreenBackHandler(mainState: MainPagerState, navigator: Navigator) {
    val isPagerBackHandlerEnabled by remember {
        derivedStateOf {
            navigator.current() is Route.Main &&
                navigator.backStackSize() == 1 &&
                mainState.selectedPage != 0
        }
    }

    val navEventState = rememberNavigationEventState(NavigationEventInfo.None)

    NavigationBackHandler(
        state = navEventState,
        isBackEnabled = isPagerBackHandlerEnabled,
        onBackCompleted = { mainState.animateToPage(0) },
    )
}
