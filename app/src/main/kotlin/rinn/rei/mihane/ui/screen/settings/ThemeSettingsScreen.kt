package rinn.rei.mihane.ui.screen.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import rinn.rei.mihane.R
import rinn.rei.mihane.platform.PlatformStorage
import rinn.rei.mihane.platform.StorageKeys
import rinn.rei.mihane.ui.component.CardItem
import rinn.rei.mihane.ui.component.LocalPreferencePosition
import rinn.rei.mihane.ui.component.groupedCardItems
import rinn.rei.mihane.ui.component.material.CustomPreferenceRow
import rinn.rei.mihane.ui.component.material.MenuPreference
import rinn.rei.mihane.ui.component.material.SettingsCollapsingAppBarScaffold
import rinn.rei.mihane.ui.component.material.SettingsContent
import rinn.rei.mihane.ui.component.material.SettingsDimension
import rinn.rei.mihane.ui.component.material.SettingsSectionHeader
import rinn.rei.mihane.ui.component.material.SwitchPreferenceRow
import rinn.rei.mihane.ui.theme.MaxDensityScale
import rinn.rei.mihane.ui.theme.MinDensityScale
import rinn.rei.mihane.ui.theme.ThemeAccentColor
import rinn.rei.mihane.ui.theme.ThemeColorModes
import rinn.rei.mihane.ui.theme.ThemeConfig
import rinn.rei.mihane.ui.theme.label
import rinn.rei.mihane.ui.theme.normalizeDensityScale
import rinn.rei.mihane.ui.theme.themeColorModeLabel
import rinn.rei.mihane.ui.theme.writeThemeConfig

@Composable
fun ThemeSettingsScreen(
    storage: PlatformStorage,
    themeConfig: ThemeConfig,
    onThemeConfigChange: (ThemeConfig) -> Unit,
    onPredictiveBackChange: ((Boolean) -> Unit)? = null,
    onBack: () -> Unit = {},
) {
    var predictiveBack by remember {
        mutableStateOf(storage.getString(StorageKeys.PREDICTIVE_BACK, "false") == "true")
    }
    fun update(config: ThemeConfig) {
        writeThemeConfig(storage, config)
        onThemeConfigChange(config)
    }
    SettingsCollapsingAppBarScaffold(
        title = stringResource(R.string.settings_theme_title),
        showBackButton = true,
        onNavigateUp = onBack,
    ) { insets ->
        SettingsContent(Modifier.fillMaxSize()) {
            LazyColumn(
                Modifier.fillMaxSize(),
                contentPadding =
                    PaddingValues(
                        top = insets.calculateTopPadding() + 4.dp,
                        bottom = 24.dp,
                    ),
            ) {
                item { SettingsSectionHeader(title = stringResource(R.string.settings_theme_title)) }
                groupedCardItems(
                    keyPrefix = "theme_colors",
                    items =
                        listOf(
                            CardItem("colorMode") {
                                MenuPreference(
                                    title = stringResource(R.string.settings_theme_mode),
                                    items = ThemeColorModes.map { themeColorModeLabel(it) },
                                    selectedIndex = themeConfig.colorMode,
                                    onSelectedIndexChange = {
                                        update(themeConfig.copy(colorMode = it))
                                    },
                                )
                            },
                            CardItem("monet") {
                                SwitchPreferenceRow(
                                    title = stringResource(R.string.settings_theme_monet),
                                    checked = themeConfig.useMonet,
                                    onCheckedChange = { update(themeConfig.copy(useMonet = it)) },
                                    index = LocalPreferencePosition.current.first,
                                    itemCount = LocalPreferencePosition.current.second,
                                )
                            },
                            CardItem("accent") {
                                MenuPreference(
                                    title = stringResource(R.string.settings_theme_accent_title),
                                    items = ThemeAccentColor.entries.map { it.label() },
                                    selectedIndex = themeConfig.accentColor.ordinal,
                                    onSelectedIndexChange = {
                                        update(
                                            themeConfig.copy(
                                                accentColor = ThemeAccentColor.entries[it]
                                            )
                                        )
                                    },
                                    enabled = !themeConfig.useMonet,
                                )
                            },
                            CardItem("pureBlack") {
                                SwitchPreferenceRow(
                                    title = stringResource(R.string.settings_theme_pure_black),
                                    checked = themeConfig.pureBlack,
                                    onCheckedChange = { update(themeConfig.copy(pureBlack = it)) },
                                    index = LocalPreferencePosition.current.first,
                                    itemCount = LocalPreferencePosition.current.second,
                                )
                            },
                        ),
                )

                groupedCardItems(
                    keyPrefix = "theme_layout",
                    items =
                        buildList {
                            add(
                                CardItem("floatingNav") {
                                    SwitchPreferenceRow(
                                        title =
                                            stringResource(
                                                R.string.settings_theme_floating_bottom_bar
                                            ),
                                        summary =
                                            stringResource(
                                                R.string.settings_theme_floating_bottom_bar_summary
                                            ),
                                        checked = themeConfig.floatingNavigationBar,
                                        onCheckedChange = {
                                            update(themeConfig.copy(floatingNavigationBar = it))
                                        },
                                        index = LocalPreferencePosition.current.first,
                                        itemCount = LocalPreferencePosition.current.second,
                                    )
                                }
                            )
                            if (onPredictiveBackChange != null) {
                                add(
                                    CardItem("predictiveBack") {
                                        SwitchPreferenceRow(
                                            title =
                                                stringResource(R.string.settings_predictive_back),
                                            checked = predictiveBack,
                                            onCheckedChange = { enabled ->
                                                predictiveBack = enabled
                                                storage.putString(
                                                    StorageKeys.PREDICTIVE_BACK,
                                                    enabled.toString(),
                                                )
                                                onPredictiveBackChange(enabled)
                                            },
                                            summary =
                                                stringResource(
                                                    R.string.settings_predictive_back_summary
                                                ),
                                            index = LocalPreferencePosition.current.first,
                                            itemCount = LocalPreferencePosition.current.second,
                                        )
                                    }
                                )
                            }
                            add(
                                CardItem("densityScale") {
                                    CustomPreferenceRow(
                                        index = LocalPreferencePosition.current.first,
                                        itemCount = LocalPreferencePosition.current.second,
                                    ) {
                                        var draft by
                                            remember(themeConfig.densityScale) {
                                                mutableFloatStateOf(themeConfig.densityScale)
                                            }
                                        Column(
                                            Modifier.fillMaxWidth()
                                                .padding(
                                                    vertical =
                                                        SettingsDimension.preferenceVerticalPadding
                                                )
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically,
                                            ) {
                                                Text(
                                                    stringResource(
                                                        R.string.settings_theme_density_scale
                                                    ),
                                                    style = MaterialTheme.typography.titleMedium,
                                                )
                                                Text(
                                                    "${(draft * 100).toInt()}%",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = MaterialTheme.colorScheme.primary,
                                                )
                                            }
                                            Text(
                                                stringResource(
                                                    R.string.settings_theme_density_scale_summary
                                                ),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.padding(top = 2.dp),
                                            )
                                            Slider(
                                                value = draft,
                                                onValueChange = { draft = it },
                                                valueRange = MinDensityScale..MaxDensityScale,
                                                onValueChangeFinished = {
                                                    update(
                                                        themeConfig.copy(
                                                            densityScale =
                                                                normalizeDensityScale(draft)
                                                        )
                                                    )
                                                },
                                                modifier = Modifier.padding(top = 4.dp),
                                            )
                                        }
                                    }
                                }
                            )
                        },
                )
                item { Spacer(Modifier.height(16.dp).navigationBarsPadding()) }
            }
        }
    }
}
