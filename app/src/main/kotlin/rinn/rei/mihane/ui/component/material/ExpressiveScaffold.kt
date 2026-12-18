package rinn.rei.mihane.ui.component.material

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MediumFlexibleTopAppBar
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import rinn.rei.mihane.R
import rinn.rei.mihane.ui.util.rememberIsWideScreen

/** When true, secondary screens render inside a dual-pane detail pane (no back button, compact centered header). */
val LocalEmbeddedPane = compositionLocalOf { false }

@Composable
fun SettingsToolbarActionButton(
    imageVector: ImageVector,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    iconSize: Dp = 22.dp,
    buttonSize: Dp = 48.dp,
    containerSize: Dp = 40.dp,
) {
    Box(modifier.size(buttonSize), contentAlignment = Alignment.Center) {
        FilledTonalIconButton(
            onClick = onClick,
            modifier = Modifier.size(containerSize),
            shapes = IconButtonDefaults.shapes(),
            colors =
                IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
        ) {
            Icon(imageVector, contentDescription, modifier = Modifier.size(iconSize))
        }
    }
}

@Composable
fun SettingsCollapsingAppBarScaffold(
    title: String,
    modifier: Modifier = Modifier,
    showBackButton: Boolean = false,
    onNavigateUp: () -> Unit = {},
    actions: @Composable RowScope.() -> Unit = {},
    titleContent: (@Composable () -> Unit)? = null,
    startCollapsed: Boolean = false,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainer,
    floatingActionButton: @Composable () -> Unit = {},
    content: @Composable (PaddingValues) -> Unit,
) {
    val isWideScreen = rememberIsWideScreen()
    val isEmbedded = LocalEmbeddedPane.current
    val effectiveBack = showBackButton && !isEmbedded
    val useCompactBar = isWideScreen || startCollapsed || isEmbedded || titleContent != null

    val scrollBehavior =
        if (useCompactBar) TopAppBarDefaults.pinnedScrollBehavior()
        else TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    val topBarColors =
        TopAppBarDefaults.topAppBarColors(
            containerColor = containerColor,
            scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            titleContentColor = MaterialTheme.colorScheme.onSurface,
            navigationIconContentColor = MaterialTheme.colorScheme.onSurface,
            actionIconContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        )

    val navIcon: @Composable () -> Unit = {
        if (effectiveBack) {
            SettingsToolbarActionButton(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = stringResource(R.string.common_back),
                onClick = onNavigateUp,
                modifier = Modifier.padding(start = 6.dp),
                iconSize = 20.dp,
            )
        }
    }

    val topInsets = WindowInsets.statusBars.only(WindowInsetsSides.Top)

    Scaffold(
        modifier = modifier.fillMaxSize().nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = containerColor,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        floatingActionButton = floatingActionButton,
        topBar = {
            when {
                isEmbedded && titleContent == null -> {
                    CenterAlignedTopAppBar(
                        title = {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.titleLargeEmphasized,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        },
                        actions = {
                            actions()
                        },
                        windowInsets = topInsets,
                        colors = topBarColors,
                        scrollBehavior = scrollBehavior,
                    )
                }

                useCompactBar -> {
                    TopAppBar(
                        title = {
                            titleContent?.invoke()
                                ?: Text(
                                    text = title,
                                    style = MaterialTheme.typography.headlineSmallEmphasized,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier =
                                        Modifier.padding(
                                            start = if (effectiveBack) 4.dp else 4.dp
                                        ),
                                )
                        },
                        navigationIcon = navIcon,
                        actions = {
                            actions()
                        },
                        windowInsets = topInsets,
                        colors = topBarColors,
                        scrollBehavior = scrollBehavior,
                    )
                }

                else -> {
                    MediumFlexibleTopAppBar(
                        title = {
                            Text(
                                text = title,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        },
                        navigationIcon = navIcon,
                        actions = {
                            actions()
                        },
                        windowInsets = topInsets,
                        colors = topBarColors,
                        scrollBehavior = scrollBehavior,
                    )
                }
            }
        },
        content = content,
    )
}

@Composable
fun SettingsScreenScaffold(
    title: String,
    modifier: Modifier = Modifier,
    showBackButton: Boolean = false,
    onNavigateUp: () -> Unit = {},
    actions: @Composable RowScope.() -> Unit = {},
    header: (@Composable () -> Unit)? = null,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainer,
    content: @Composable (PaddingValues) -> Unit,
) {
    val isEmbedded = LocalEmbeddedPane.current
    val effectiveBack = showBackButton && !isEmbedded
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    val topBarColors =
        TopAppBarDefaults.topAppBarColors(
            containerColor = containerColor,
            scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            titleContentColor = MaterialTheme.colorScheme.onSurface,
        )
    val topInsets = WindowInsets.statusBars.only(WindowInsetsSides.Top)

    Scaffold(
        modifier = modifier.fillMaxSize().nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = containerColor,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            Column(Modifier.fillMaxWidth()) {
                if (isEmbedded) {
                    CenterAlignedTopAppBar(
                        title = {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.titleLargeEmphasized,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        },
                        actions = actions,
                        windowInsets = topInsets,
                        colors = topBarColors,
                        scrollBehavior = scrollBehavior,
                    )
                } else {
                    TopAppBar(
                        title = {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.titleLargeEmphasized,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        },
                        navigationIcon = {
                            if (effectiveBack) {
                                SettingsToolbarActionButton(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = stringResource(R.string.common_back),
                                    onClick = onNavigateUp,
                                    modifier = Modifier.padding(start = 6.dp),
                                    iconSize = 20.dp,
                                )
                            }
                        },
                        actions = actions,
                        windowInsets = topInsets,
                        colors = topBarColors,
                        scrollBehavior = scrollBehavior,
                    )
                }
                header?.invoke()
            }
        },
        content = content,
    )
}

@Composable
fun SettingsContent(
    modifier: Modifier = Modifier,
    maxWidth: Dp = SettingsDimension.contentMaxWidth,
    content: @Composable () -> Unit,
) {
    Box(modifier = modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
        Box(modifier = Modifier.fillMaxWidth().widthIn(max = maxWidth)) { content() }
    }
}
