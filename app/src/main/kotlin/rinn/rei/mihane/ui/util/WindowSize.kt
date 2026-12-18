package rinn.rei.mihane.ui.util

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import rinn.rei.mihane.ui.component.material.SettingsContent
import rinn.rei.mihane.ui.component.material.SettingsDimension
import rinn.rei.mihane.ui.theme.LocalPlatformDensity

/** 宽屏阈值：窗口宽度达到此值时启用 MD3E 侧边导航栏与紧凑顶栏（平板、横屏、展开态折叠屏、桌面）。 */
private val WideScreenMinWidth = 600.dp

/** 双栏阈值：窗口宽度达到此值时启用 HyperOS / MD3E 列表-详情双栏（Settings）与双列仪表盘（Home）。 */
private val DualPaneMinWidth = 760.dp

/** 单栏可读页面最大宽度，避免超宽窗口下表单与详情项被过度拉伸。 */
val MaxContentWidth: Dp = SettingsDimension.contentMaxWidth

/** 多列看板页面最大宽度。 */
val WideDashboardMaxWidth: Dp = SettingsDimension.wideContentMaxWidth

@Composable
fun rememberWindowWidthDp(): Dp {
    val containerSize = LocalWindowInfo.current.containerSize
    val density = LocalPlatformDensity.current ?: LocalDensity.current
    return with(density) { containerSize.width.toDp() }
}

/** 当前窗口是否达到宽屏尺寸（>= 600dp）。 */
@Composable
fun rememberIsWideScreen(): Boolean = rememberWindowWidthDp() >= WideScreenMinWidth

/** 当前窗口是否达到双栏尺寸（>= 760dp）。 */
@Composable
fun rememberIsDualPane(): Boolean = rememberWindowWidthDp() >= DualPaneMinWidth

/** 内容宽度按实际窗口约束限制，列表保留自己的滚动状态。 */
@Composable
fun WideContentBox(
    modifier: Modifier = Modifier,
    maxWidth: Dp = MaxContentWidth,
    content: @Composable (sidePadding: Dp) -> Unit,
) {
    SettingsContent(modifier = modifier.fillMaxSize(), maxWidth = maxWidth) { content(0.dp) }
}

/** 为内容补上水平方向（起始 + 末尾）的屏幕缺口 / 侧边导航栏 inset padding。 */
@Composable
fun Modifier.horizontalCutoutPadding(): Modifier =
    windowInsetsPadding(
        WindowInsets.displayCutout
            .union(WindowInsets.navigationBars)
            .only(WindowInsetsSides.Horizontal)
    )

@Composable
fun Modifier.sheetContentSafePadding(): Modifier =
    windowInsetsPadding(
        WindowInsets.systemBars.union(WindowInsets.displayCutout).only(WindowInsetsSides.Bottom)
    )

@Composable
fun Modifier.sheetHeightTransition(): Modifier =
    animateContentSize(androidx.compose.material3.MaterialTheme.motionScheme.defaultSpatialSpec())

/** Secondary pages have no navigation rail; keep their rows inside a readable window width. */
@Composable
fun readableContentPadding(
    insets: androidx.compose.foundation.layout.PaddingValues,
    maxWidth: Dp = MaxContentWidth,
): androidx.compose.foundation.layout.PaddingValues {
    val width = with(LocalDensity.current) { LocalWindowInfo.current.containerSize.width.toDp() }
    val side = ((width - maxWidth) / 2).coerceAtLeast(0.dp)
    val direction = androidx.compose.ui.platform.LocalLayoutDirection.current
    return androidx.compose.foundation.layout.PaddingValues(
        start = maxOf(side, insets.calculateStartPadding(direction)),
        end = maxOf(side, insets.calculateEndPadding(direction)),
        top = insets.calculateTopPadding(),
    )
}
