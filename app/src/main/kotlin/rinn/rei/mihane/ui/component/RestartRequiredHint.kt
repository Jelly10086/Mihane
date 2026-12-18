package rinn.rei.mihane.ui.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import rinn.rei.mihane.R
import rinn.rei.mihane.ui.component.material.CustomPreferenceRow
import rinn.rei.mihane.ui.component.material.SettingsDimension

@Composable
fun RestartRequiredHint(modifier: Modifier = Modifier) {
    HintCard(
        text = stringResource(R.string.settings_override_restart_hint),
        modifier = modifier.padding(top = 8.dp),
        bottomPadding = 8.dp,
    )
}

@Composable
fun HintCard(text: String, modifier: Modifier = Modifier, bottomPadding: Dp = 12.dp) {
    CustomPreferenceRow(
        modifier =
            modifier
                .fillMaxWidth()
                .padding(horizontal = SettingsDimension.pagePadding)
                .padding(bottom = bottomPadding),
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        Column(Modifier.fillMaxWidth().padding(vertical = SettingsDimension.preferenceVerticalPadding)) {
            Text(
                text = text,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}
