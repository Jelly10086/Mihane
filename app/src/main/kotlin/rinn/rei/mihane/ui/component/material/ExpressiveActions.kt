package rinn.rei.mihane.ui.component.material

import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

enum class SettingsButtonSize {
    ExtraSmall,
    Small,
    Medium,
    Large,
    ExtraLarge,
}

enum class SettingsButtonStyle {
    Filled,
    Tonal,
    Outlined,
    Text,
    Elevated,
}

@Composable
fun SettingsActionButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    size: SettingsButtonSize = SettingsButtonSize.Small,
    style: SettingsButtonStyle = SettingsButtonStyle.Filled,
) {
    val height =
        when (size) {
            SettingsButtonSize.ExtraSmall -> ButtonDefaults.ExtraSmallContainerHeight
            SettingsButtonSize.Small -> ButtonDefaults.MinHeight
            SettingsButtonSize.Medium -> ButtonDefaults.MediumContainerHeight
            SettingsButtonSize.Large -> ButtonDefaults.LargeContainerHeight
            SettingsButtonSize.ExtraLarge -> ButtonDefaults.ExtraLargeContainerHeight
        }
    val shapes = ButtonDefaults.shapesFor(height)
    val padding = ButtonDefaults.contentPaddingFor(height)
    val sized = modifier.heightIn(min = height)
    val content: @Composable RowScope.() -> Unit = {
        Text(label, style = ButtonDefaults.textStyleFor(height))
    }
    when (style) {
        SettingsButtonStyle.Elevated ->
            ElevatedButton(
                onClick = onClick,
                modifier = sized,
                enabled = enabled,
                shapes = shapes,
                contentPadding = padding,
                content = content,
            )
        SettingsButtonStyle.Filled ->
            Button(
                onClick = onClick,
                modifier = sized,
                enabled = enabled,
                shapes = shapes,
                contentPadding = padding,
                content = content,
            )
        SettingsButtonStyle.Tonal ->
            FilledTonalButton(
                onClick = onClick,
                modifier = sized,
                enabled = enabled,
                shapes = shapes,
                contentPadding = padding,
                content = content,
            )
        SettingsButtonStyle.Outlined ->
            OutlinedButton(
                onClick = onClick,
                modifier = sized,
                enabled = enabled,
                shapes = shapes,
                contentPadding = padding,
                content = content,
            )
        SettingsButtonStyle.Text ->
            TextButton(
                onClick = onClick,
                modifier = sized,
                enabled = enabled,
                shapes = shapes,
                contentPadding = padding,
                content = content,
            )
    }
}
