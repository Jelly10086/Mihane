package rinn.rei.mihane.ui.component.material

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.dp

object SettingsDimension {
    val pagePadding = 16.dp
    val pageBottomPadding = 20.dp
    val contentMaxWidth = 840.dp
    val wideContentMaxWidth = 1120.dp
    val preferenceMinHeight = 64.dp
    val preferencePadding = 18.dp
    val preferenceVerticalPadding = 12.dp
    val itemIconSize = 24.dp
    val itemIconSpacing = 16.dp
    val groupSpacing = 2.dp
    val groupOuterRadius = 20.dp
    val groupInnerRadius = 4.dp
    val sectionSpacing = 12.dp
    val disabledAlpha = 0.38f
}

enum class PreferenceGroupPosition {
    Single,
    Top,
    Middle,
    Bottom,
}

val LocalPreferenceGroupPosition = staticCompositionLocalOf { PreferenceGroupPosition.Single }

fun preferenceGroupPosition(index: Int, itemCount: Int): PreferenceGroupPosition =
    when {
        itemCount <= 1 -> PreferenceGroupPosition.Single
        index <= 0 -> PreferenceGroupPosition.Top
        index >= itemCount - 1 -> PreferenceGroupPosition.Bottom
        else -> PreferenceGroupPosition.Middle
    }

fun preferenceShape(position: PreferenceGroupPosition): RoundedCornerShape {
    val outer = SettingsDimension.groupOuterRadius
    val inner = SettingsDimension.groupInnerRadius
    return when (position) {
        PreferenceGroupPosition.Single -> RoundedCornerShape(outer)
        PreferenceGroupPosition.Top ->
            RoundedCornerShape(
                topStart = outer,
                topEnd = outer,
                bottomStart = inner,
                bottomEnd = inner,
            )
        PreferenceGroupPosition.Middle -> RoundedCornerShape(inner)
        PreferenceGroupPosition.Bottom ->
            RoundedCornerShape(
                topStart = inner,
                topEnd = inner,
                bottomStart = outer,
                bottomEnd = outer,
            )
    }
}
