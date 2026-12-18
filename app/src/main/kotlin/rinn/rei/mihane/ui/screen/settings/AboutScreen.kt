package rinn.rei.mihane.ui.screen.settings

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import rinn.rei.mihane.BuildConfig
import rinn.rei.mihane.R
import rinn.rei.mihane.ui.component.CardItem
import rinn.rei.mihane.ui.component.LocalPreferencePosition
import rinn.rei.mihane.ui.component.groupedCardItems
import rinn.rei.mihane.ui.component.material.CustomPreferenceRow
import rinn.rei.mihane.ui.component.material.PreferenceRow
import rinn.rei.mihane.ui.component.material.SettingsCollapsingAppBarScaffold
import rinn.rei.mihane.ui.component.material.SettingsContent
import rinn.rei.mihane.ui.component.material.SettingsDimension
import rinn.rei.mihane.ui.component.material.SettingsSectionHeader

private data class LicenseEntry(
    val title: String,
    val license: String,
    val asset: String,
    val url: String,
)

private val openSourceLicenses =
    listOf(
        LicenseEntry("Mihane", "GPL-3.0", "gpl-3.0.txt", "https://github.com/Jelly10086/Mihane"),
        LicenseEntry("Mishka", "GPL-3.0", "gpl-3.0.txt", "https://github.com/YuKongA/Mishka"),
        LicenseEntry("mihomo", "GPL-3.0", "gpl-3.0.txt", "https://github.com/MetaCubeX/mihomo"),
        LicenseEntry(
            "AndroidX / Material",
            "Apache-2.0",
            "apache-2.0.txt",
            "https://github.com/androidx/androidx",
        ),
        LicenseEntry(
            "Material Color Utilities (Kotlin)",
            "Apache-2.0",
            "apache-2.0.txt",
            "https://github.com/jordond/MaterialKolor",
        ),
        LicenseEntry(
            "scripta",
            "Apache-2.0",
            "apache-2.0.txt",
            "https://github.com/YuKongA/scripta",
        ),
        LicenseEntry(
            "Kotlin / kotlinx / Ktor",
            "Apache-2.0",
            "apache-2.0.txt",
            "https://github.com/JetBrains/kotlin",
        ),
        LicenseEntry(
            "Koin",
            "Apache-2.0",
            "apache-2.0.txt",
            "https://github.com/InsertKoinIO/koin",
        ),
        LicenseEntry(
            "AndroidHiddenApiBypass",
            "Apache-2.0",
            "apache-2.0.txt",
            "https://github.com/LSPosed/AndroidHiddenApiBypass",
        ),
        LicenseEntry(
            "quickie",
            "Apache-2.0",
            "apache-2.0.txt",
            "https://github.com/G00fY2/quickie",
        ),
        LicenseEntry(
            "Material Symbols Rounded",
            "Apache-2.0",
            "apache-2.0.txt",
            "https://github.com/google/material-design-icons",
        ),
    )

private val fontLicenses =
    listOf(
        LicenseEntry(
            "Outfit",
            "SIL Open Font License 1.1",
            "outfit.txt",
            "https://github.com/Outfitio/Outfit-Fonts",
        ),
        LicenseEntry(
            "MiSans",
            "MiSans 字体知识产权许可协议",
            "misans.txt",
            "https://hyperos.mi.com/font/zh/download/",
        ),
    )

private val allLicenses = openSourceLicenses + fontLicenses

@Composable
fun AboutScreen(
    onBack: () -> Unit = {},
    mihomoVersion: String = "",
    onOpenUrl: (String) -> Unit = {},
) {
    var selectedTitle by rememberSaveable { mutableStateOf<String?>(null) }
    val selected = allLicenses.firstOrNull { it.title == selectedTitle }
    val context = LocalContext.current
    var text by remember { mutableStateOf("") }
    LaunchedEffect(selected) {
        text = ""
        val entry = selected ?: return@LaunchedEffect
        text =
            withContext(Dispatchers.IO) {
                context.assets.open("licenses/${entry.asset}").bufferedReader().use {
                    it.readText()
                }
            }
    }
    if (selected != null) {
        val entry = selected
        BackHandler { selectedTitle = null }
        SettingsCollapsingAppBarScaffold(
            title = entry.title,
            showBackButton = true,
            onNavigateUp = { selectedTitle = null },
        ) { padding ->
            SettingsContent(Modifier.fillMaxSize()) {
                LazyColumn(
                    Modifier.fillMaxSize(),
                    contentPadding =
                        PaddingValues(
                            top = padding.calculateTopPadding() + 8.dp,
                            bottom = 24.dp,
                        ),
                ) {
                    item {
                        CustomPreferenceRow(
                            modifier =
                                Modifier.fillMaxWidth()
                                    .padding(horizontal = SettingsDimension.pagePadding)
                        ) {
                            Column(
                                Modifier.fillMaxWidth()
                                    .padding(vertical = SettingsDimension.preferenceVerticalPadding)
                            ) {
                                Text(entry.license, style = MaterialTheme.typography.titleMedium)
                                TextButton(
                                    onClick = { onOpenUrl(entry.url) },
                                    contentPadding = PaddingValues(0.dp),
                                    shapes = ButtonDefaults.shapes(),
                                ) {
                                    Text(entry.url)
                                }
                            }
                        }
                    }
                    item { SelectionContainerText(text) }
                    item { Spacer(Modifier.height(16.dp).navigationBarsPadding()) }
                }
            }
        }
    } else {
        val coreVersion = mihomoVersion.ifBlank { BuildConfig.MIHOMO_VERSION }
        SettingsCollapsingAppBarScaffold(
            title = stringResource(R.string.settings_about),
            showBackButton = true,
            onNavigateUp = onBack,
        ) { padding ->
            SettingsContent(Modifier.fillMaxSize()) {
                LazyColumn(
                    Modifier.fillMaxSize(),
                    contentPadding =
                        PaddingValues(
                            top = padding.calculateTopPadding() + 8.dp,
                            bottom = 24.dp,
                        ),
                ) {
                    item {
                        CustomPreferenceRow(
                            modifier =
                                Modifier.fillMaxWidth()
                                    .padding(horizontal = SettingsDimension.pagePadding)
                                    .padding(bottom = 8.dp)
                        ) {
                            Column(Modifier.fillMaxWidth().padding(vertical = 18.dp)) {
                                Text(
                                    stringResource(R.string.app_name),
                                    style = MaterialTheme.typography.headlineMediumEmphasized,
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    "v${BuildConfig.VERSION_NAME}",
                                    style = MaterialTheme.typography.bodyLarge,
                                )
                                if (coreVersion.isNotBlank()) {
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        "mihomo $coreVersion",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                    item {
                        SettingsSectionHeader(title = stringResource(R.string.about_open_source))
                    }
                    groupedCardItems(
                        keyPrefix = "about_oss",
                        items =
                            openSourceLicenses.map { entry ->
                                CardItem(entry.title) {
                                    PreferenceRow(
                                        title = entry.title,
                                        summary = entry.license,
                                        onClick = { selectedTitle = entry.title },
                                        index = LocalPreferencePosition.current.first,
                                        itemCount = LocalPreferencePosition.current.second,
                                    )
                                }
                            },
                    )
                    item {
                        SettingsSectionHeader(title = stringResource(R.string.about_font_resources))
                    }
                    groupedCardItems(
                        keyPrefix = "about_fonts",
                        items =
                            fontLicenses.map { entry ->
                                CardItem(entry.title) {
                                    PreferenceRow(
                                        title = entry.title,
                                        summary = entry.license,
                                        onClick = { selectedTitle = entry.title },
                                        index = LocalPreferencePosition.current.first,
                                        itemCount = LocalPreferencePosition.current.second,
                                    )
                                }
                            },
                    )
                    item { Spacer(Modifier.height(16.dp).navigationBarsPadding()) }
                }
            }
        }
    }
}

@Composable
private fun SelectionContainerText(text: String) {
    SelectionContainer {
        Text(
            text,
            Modifier.padding(horizontal = SettingsDimension.pagePadding + 4.dp, vertical = 16.dp),
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}
