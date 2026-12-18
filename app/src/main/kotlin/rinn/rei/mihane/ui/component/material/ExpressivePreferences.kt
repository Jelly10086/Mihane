package rinn.rei.mihane.ui.component.material

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

@Composable
fun SettingsSectionHeader(title: String, modifier: Modifier = Modifier) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier =
            modifier
                .fillMaxWidth()
                .padding(
                    start = SettingsDimension.pagePadding + 4.dp,
                    end = SettingsDimension.pagePadding + 4.dp,
                    top = 14.dp,
                    bottom = 6.dp,
                ),
    )
}

@Composable
fun SettingsPreferenceGroup(
    title: String? = null,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        if (title != null) {
            SettingsSectionHeader(title = title)
        }
        Column(
            modifier =
                Modifier.fillMaxWidth()
                    .padding(horizontal = SettingsDimension.pagePadding),
            verticalArrangement = Arrangement.spacedBy(SettingsDimension.groupSpacing),
            content = content,
        )
    }
}

@Composable
fun PreferenceRow(
    title: String,
    summary: String? = null,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    selected: Boolean = false,
    icon: ImageVector? = null,
    iconContent: (@Composable () -> Unit)? = null,
    trailingContent: (@Composable RowScope.() -> Unit)? = null,
    index: Int = 0,
    itemCount: Int = 1,
    showSummary: Boolean = true,
    onClick: (() -> Unit)? = null,
) {
    val containerColor =
        if (selected) MaterialTheme.colorScheme.secondaryContainer
        else MaterialTheme.colorScheme.surfaceBright
    val titleColor =
        if (selected) MaterialTheme.colorScheme.onSecondaryContainer
        else MaterialTheme.colorScheme.onSurface
    val summaryColor =
        if (selected) MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f)
        else MaterialTheme.colorScheme.onSurfaceVariant
    val iconTint =
        if (selected) MaterialTheme.colorScheme.onSecondaryContainer
        else MaterialTheme.colorScheme.onSurfaceVariant

    PreferenceSurface(
        modifier = modifier,
        enabled = enabled,
        containerColor = containerColor,
        position = resolvePosition(index, itemCount),
        onClick = onClick,
    ) {
        CompositionLocalProvider(LocalContentColor provides iconTint) {
            if (iconContent != null) {
                Box(Modifier.padding(end = SettingsDimension.itemIconSpacing)) { iconContent() }
            } else if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(SettingsDimension.itemIconSize),
                )
                Spacer(Modifier.width(SettingsDimension.itemIconSpacing))
            }
        }
        Column(
            modifier =
                Modifier.weight(1f).padding(vertical = SettingsDimension.preferenceVerticalPadding)
        ) {
            Text(
                text = title,
                color = titleColor,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            if (showSummary && !summary.isNullOrEmpty()) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = summary,
                    color = summaryColor,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (trailingContent != null) {
            Spacer(Modifier.width(12.dp))
            trailingContent()
        }
    }
}

@Composable
fun SwitchPreferenceRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    summary: String? = null,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    index: Int = 0,
    itemCount: Int = 1,
) {
    PreferenceSurface(
        modifier = modifier,
        enabled = enabled,
        position = resolvePosition(index, itemCount),
        checked = checked,
        onCheckedChange = onCheckedChange,
        role = Role.Switch,
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(SettingsDimension.itemIconSize),
            )
            Spacer(Modifier.width(SettingsDimension.itemIconSpacing))
        }
        Column(
            modifier =
                Modifier.weight(1f).padding(vertical = SettingsDimension.preferenceVerticalPadding)
        ) {
            Text(
                text = title,
                color = MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            if (!summary.isNullOrEmpty()) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = summary,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        Switch(
            checked = checked,
            onCheckedChange = null,
            enabled = enabled,
            thumbContent =
                if (checked) {
                    {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            modifier = Modifier.size(SwitchDefaults.IconSize),
                        )
                    }
                } else null,
        )
    }
}

@Composable
fun RadioPreferenceRow(
    title: String,
    selected: Boolean,
    onClick: () -> Unit,
    summary: String? = null,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    index: Int = 0,
    itemCount: Int = 1,
) {
    val alphaValue = if (enabled) 1f else SettingsDimension.disabledAlpha
    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .alpha(alphaValue)
                .clip(preferenceShape(resolvePosition(index, itemCount)))
                .background(
                    if (selected) MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
                    else MaterialTheme.colorScheme.surfaceBright
                )
                .selectable(
                    selected = selected,
                    enabled = enabled,
                    role = Role.RadioButton,
                    onClick = onClick,
                )
    ) {
        Row(
            modifier =
                Modifier.fillMaxWidth()
                    .heightIn(min = SettingsDimension.preferenceMinHeight)
                    .padding(horizontal = SettingsDimension.preferencePadding),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            RadioButton(selected = selected, onClick = null, enabled = enabled)
            Spacer(Modifier.width(SettingsDimension.itemIconSpacing))
            Column(
                modifier =
                    Modifier.weight(1f)
                        .padding(vertical = SettingsDimension.preferenceVerticalPadding)
            ) {
                Text(
                    text = title,
                    color = MaterialTheme.colorScheme.onSurface,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                if (!summary.isNullOrEmpty()) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = summary,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
fun CustomPreferenceRow(
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    index: Int = 0,
    itemCount: Int = 1,
    containerColor: Color = MaterialTheme.colorScheme.surfaceBright,
    onClick: (() -> Unit)? = null,
    content: @Composable RowScope.() -> Unit,
) {
    PreferenceSurface(
        modifier = modifier,
        enabled = enabled,
        containerColor = containerColor,
        position = resolvePosition(index, itemCount),
        onClick = onClick,
        content = content,
    )
}

@Composable
private fun resolvePosition(index: Int, itemCount: Int): PreferenceGroupPosition =
    if (itemCount > 1) preferenceGroupPosition(index, itemCount)
    else LocalPreferenceGroupPosition.current

@Composable
internal fun PreferenceSurface(
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    containerColor: Color = MaterialTheme.colorScheme.surfaceBright,
    position: PreferenceGroupPosition = PreferenceGroupPosition.Single,
    onClick: (() -> Unit)? = null,
    checked: Boolean? = null,
    onCheckedChange: ((Boolean) -> Unit)? = null,
    role: Role? = null,
    content: @Composable RowScope.() -> Unit,
) {
    val alphaValue = if (enabled) 1f else SettingsDimension.disabledAlpha
    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .alpha(alphaValue)
                .clip(preferenceShape(position))
                .background(containerColor)
                .then(
                    when {
                        checked != null && onCheckedChange != null ->
                            Modifier.toggleable(
                                value = checked,
                                enabled = enabled,
                                role = role,
                                onValueChange = onCheckedChange,
                            )

                        onClick != null ->
                            Modifier.clickable(enabled = enabled, onClick = onClick)
                                .then(
                                    if (role != null) Modifier.semantics { this.role = role }
                                    else Modifier
                                )

                        else -> Modifier
                    }
                )
    ) {
        Row(
            modifier =
                Modifier.fillMaxWidth()
                    .heightIn(min = SettingsDimension.preferenceMinHeight)
                    .padding(horizontal = SettingsDimension.preferencePadding),
            verticalAlignment = Alignment.CenterVertically,
            content = content,
        )
    }
}
