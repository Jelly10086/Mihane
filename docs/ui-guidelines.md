# Mihane UI

The frontend uses Jetpack Compose and official AndroidX Material 3 Expressive (`androidx.compose.material3`). Dependency versions are defined in `gradle/libs.versions.toml`.

- Use `MishkaTheme` as the only theme entry. Resolve dark mode from `ThemeConfig`; use `MaterialTheme.colorScheme`, typography, shapes and motion tokens inside the UI.
- Dynamic system colors take precedence. With dynamic colors disabled, seed colors use Google's `SchemeExpressive`. Preserve persisted theme mode, pure black, density scale and navigation bar preference.
- UI text uses the Outfit / original MiSans / system fallback chain. Logs and source editors retain monospace. Font files keep their original licenses; MiSans is supplied from an official local archive and checked before packaging.
- Page headers use standard Material 3 Expressive `MediumFlexibleTopAppBar` / `TopAppBar` via `MihaneAppBarScaffold`, with compact top spacing on wide screens and clean edge-to-edge window insets consumed exactly once.
- Preferences and grouped rows use `PreferenceRow`, `SwitchPreferenceRow`, `RadioPreferenceRow`, `CustomPreferenceRow` and `SettingsPreferenceGroup` built directly on Material 3 Expressive tokens (`surfaceBright` grouped containers with outer/inner segmented radii).
- Selection menus use official Material 3 Expressive `DropdownMenuPopup`, `DropdownMenuGroup` and `DropdownMenuItem` (`MenuDefaults.groupShape` / `MenuDefaults.itemShape` with selected check indicator).
- Search uses official `AppBarWithSearch` / `ExpandedFullScreenContainedSearchBar`. Action buttons use Material 3 Expressive `Button` / `FilledTonalButton` / `OutlinedButton` / `TextButton` / `FilledTonalIconButton` with `ButtonDefaults.shapesFor` / `IconButtonDefaults.shapes()`.
- Adaptive navigation defaults to `ShortNavigationBar` on compact screens and `WideNavigationRail` on wide screens (`>= 600.dp`), with an appearance option to switch to an adaptive `HorizontalFloatingToolbar` floating navigation bar.
- Wide screens use balanced multi-column / dual-pane layouts for Home, Proxy and Settings (list-detail split pane on tablet/landscape).
- Navigation 3 owns destination lifetime and saveable state. Keep all routes serializable, and do not start services from composition or replay restored navigation as a new business action.
- Keep stable lazy keys and per-row virtualization. Collect high-frequency traffic only in the sections that render it.
- Keep all existing callbacks, error handling, service state and data ownership.
