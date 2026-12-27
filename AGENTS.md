# Mono

Minimalist Android launcher in the Niagara style: one vertical list of favourites with what they have to say in place, one bar under the thumb that is whatever the moment needs (search, player, timer, route, reply, edit tools), and an alphabetical drawer. Built for GrapheneOS. Strict Material 3 Expressive. Battery- and privacy-first: no network permission, zero telemetry, no Google services.

## 1. Non-Negotiable Hard Rules

| Rule | Why |
| --- | --- |
| **300 lines max per file** | Split when a file reaches 250 lines; 1 concept per file. |
| **No network, ever** | No `INTERNET` permission. A launcher has nothing to fetch; nothing leaves the device. |
| **`LauncherApps` is the app source** | Apps, profiles, shortcuts, launch, app info: always through `LauncherApps`, so work profiles behave. |
| **No polling** | React to `LauncherApps.Callback`, broadcasts and listener callbacks; re-check only on `onStart` what has no event. |
| **Rows, not screens** | The home list is a sealed `HomeRow`: apps, folders, widgets. What an app has to say opens in its row, in place. |
| **One bar** | Whatever is going on right now (player, timers, routes, progress, quiet mode, focus) is a page of the bar (`BarPage`), and so are the search field, the reply field and edit mode's tools. Never a second floating control, never a live row. |
| **Everything grows from what was touched** | A sheet, a page or a panel comes out of the thing that opened it and goes back to it, follows a back swipe, and never holds up the next touch while it closes. |
| **Sheets in home's own window** | `MonoSheet` (`ui/components/sheet`), never `ModalBottomSheet` or a dialog window; a time picker is the one exception. |
| **Strict Material 3 Expressive** | `MaterialExpressiveTheme`, wallpaper dynamic color, motion from `MaterialTheme.motionScheme`, never hand-rolled `spring()`. |
| **Explicit window insets** | Edge-to-edge needs manual container-edge padding. |
| **No Google services** | No Play Services, Firebase or GMS fonts. |
| **Strings in `strings.xml`** | Pass `@StringRes Int`; never hardcode user text in UI. |
| **No dead code & no fake fallbacks** | Surface explicit errors (`ActionResult.Failed`); no blanket `catch (e: Exception)`; never show placeholder data. |
| **Platform APIs before dependencies** | Justify any new dependency and ask approval first. |
| **Never push to `main`** | Feature branch and PR. |
| **No AI attribution** | No `Co-Authored-By` trailer for any AI and no "Generated with ..." line in commits or PR descriptions. |

## 2. Package Map

Single module `:app`, package root `com.wander.mono`.

| Package | Owns |
| --- | --- |
| `core/apps` | `LauncherApps` catalog, profile callbacks, shortcuts, icon cache, launch / app info / uninstall; what this phone uses for everyday needs (`EverydayApps`, first run only). |
| `core/notifications` | `MonoNotificationListener`, per-app notification counts and previews, live activities (ongoing timers, navigation, progress), the quiet digest (what arrived during quiet mode, in memory only), notification-access state; opening, replying and buttons (through the app lock). |
| `core/media` | Active media sessions (through the listener's grant), the playing item and opening its app (`PlayerApp`, through the app lock). |
| `core/calendar` | Opt-in upcoming events (`READ_CALENDAR`) from `CalendarContract.Instances`, observed, re-read only at event boundaries. |
| `core/system` | Clock tick and next alarm (and dismissing it), battery, from system broadcasts; wallpaper colours and hints; settings pages, web search and text hand-offs, clipboard, gestures. |
| `core/contacts` | Opt-in contact lookup by name for search (`READ_CONTACTS`), never cached. |
| `core/quiet` | Quiet mode state, its Quick Settings tile and Mono's own Do Not Disturb rule (`AutomaticZenRule`, opt-in policy access). |
| `core/security` | Hidden-apps lock and app lock (`AppLock`, `LockedApps`: launches and notification intents held until the screen lock, unlocked until screen off, in memory only); `BackupCipher`, the passphrase cipher for sealed backups. |
| `core/tiles` | Quick Settings tiles that act through home (`TileRequest`): Search, Private space; asking Android to add the latter (`PrivateSpaceTile`). |
| `core/usage` | Opt-in usage access (`UsageStatsManager`): today's foreground time per app, read on demand. |
| `core/widgets` | The `AppWidgetHost`, widget providers, binding and configure flow, placement and sizes. |
| `core/siblings` | Wanda and Phalanx providers (signature permission, `docs/design/sibling-contract.md`): up next, library search, per-room unread; absent means hidden. |
| `data` | DataStore, one small file per choice: ordered favourites, hidden apps, names, folders, swipe-left actions, routines, muted apps, daily usage limits, headphone and quiet apps, live rows, widgets; opened new apps, search history, the focused favourite and the app home's round button opens (`HomeButtonApp`) (never backed up). Locked apps live in `core/security`. |
| `data/backup` | Backup file the user saves and restores through the file picker: favourites, hidden apps, names, live rows, quiet apps, locked apps, home structure (folders, swipes, muted apps, limits, routines), settings (no widgets); optionally encrypted with a passphrase. |
| `data/settings` | User settings: `Setting` types, `SettingsStore` (its own DataStore file), one `*Settings.kt` per feature. |
| `di` | Hilt modules and the app coroutine scope. |
| `ui/home` | Glance header: the clock, the one line under it (`GlanceLine`: the fact nearest in time) and the day it unfolds (`DayCard`); `HomeRow` assembly, favourite rows with their messages in place (`MessagesCard`), the list's position, quiet and routine filters; home's letter rail (`HomeRail`, the held letter's apps in home's place: `HeldLetterGroup`). |
| `ui/home/folders` | Folder rows, their tile and their sheet. |
| `ui/bar` | The bar: its pages (`BarPage`), resting strip and open pane, the search, reply and edit contents, its round button and what that opens (`BarButtonViewModel`). |
| `ui/bar/live`, `ui/bar/media` | The parts of a live activity's page; the player's: artwork, transport, wavy scrub line, playback clock. |
| `ui/drawer` | Alphabetical list with its letters in the margin, letter rail, work and private space cards, list options, ranked search in one list (calculator, apps, private space, shortcuts, contacts, settings, web hand-off). The search field is the bar's. |
| `ui/edit` | Edit mode: drag reorder of favourites and widgets, live-row toggles, row swipes. Its tools are the bar's. |
| `ui/widgets` | Widget picker, options and size, as sheets. |
| `ui/onboarding` | First run: a card at the foot of a live home (`SetupCard`), its steps (home, everyday apps, notification access, calendar), and the one-time swipe hint. |
| `ui/quiet` | Quiet mode's drawer gate, how long it lasts (`QuietLengthPage`) and its view model. |
| `ui/components` | Shared composables: app icons, segmented lists, badges, wavy seek bar, press motion. |
| `ui/components/sheet` | The one kit every sheet is made of: host and layer, pages (`SheetPager`), rows, tiles, options, buttons, fields, the icon that flies in from its row. |
| `ui/sheet` | The sheets a long press opens: an app's (`AppSheet`), home's, the clock's, the player's, the bar button's (`LauncherSheet`). |
| `ui/settings` | Settings: hub, five pages, the row kit (`SettingRow`, `SettingBlock`, `Fold`), one `*Section.kt` per feature. |
| `ui/theme` | `MonoTheme`, reduced motion, icon mask, window backdrop (wallpaper or solid black). |

## 3. Window Insets & Motion

- The window shows the wallpaper (opaque black with "Solid black wallpaper", `ui/theme/WindowBackdrop.kt`); home draws a surface scrim so M3 text colors stay readable.
- Containers pad `WindowInsets.safeDrawing` on the edges they touch (`.only(...)` when only some matter). `safeDrawing` includes the IME; home pads system bars and cutout only, and adds the IME just while an inline reply is open (`replyImePadding`), so the drawer's keyboard never moves it.
- Animations take specs from `MaterialTheme.motionScheme`; reduced motion swaps in `NoMotionScheme` (1 ms tweens, not `snap()`).

## 4. Adding a Setting

Settings opens from the sheet of an empty spot on home (`HomeSheet`), from the drawer's list options and from search. It is an overlay driven by `LauncherViewModel.settingsOpen`, like the drawer, and closes on `leaveToHome`.

1. Declare the key in your own `data/settings/<Feature>Settings.kt`: `BooleanSetting(name, default)` or `EnumSetting(name, default, entries)` with an enum implementing `StoredEnum` (its `stored` string is what is saved; never change it).
2. Add rows in your own `ui/settings/<Feature>Section.kt` with `SettingsGroup`, `SwitchSetting`, `ChoiceSetting`, `SliderSetting`, `ToggleChipsSetting`. No icon on a plain setting: only a row that leads somewhere (`ActionRow`) has one. A row that depends on another setting goes in a `Fold`, never an `if`, so it unfolds.
3. Register the section with one line in `ui/settings/SettingsSections.kt`, in the hub page it belongs to (the pages are the categories in `ui/settings/SettingsCategory.kt`), and the setting in `backedUpSettings` (`data/settings/BackedUpSettings.kt`) so backups carry it. Read the value elsewhere with `SettingsStore[setting]` (a `Flow`). What a row opens outside settings goes through `SettingsLinks`.

```kotlin
object DrawerSettings { val NewApps = BooleanSetting("drawer_new_apps", default = true) }
@Composable fun DrawerSection(settings: SettingsViewModel) = SettingsGroup(R.string.drawer_settings_title) {
    SwitchSetting(settings, DrawerSettings.NewApps, title = R.string.drawer_new_apps)
}
```

## 5. Quick Commands

```bash
./gradlew :app:assembleDebug          # Build debug APK (installs as com.wander.mono.debug)
./gradlew :app:testDebugUnitTest      # Run local unit tests
./gradlew :app:lintDebug              # Run lint checks
./gradlew :app:detekt                 # Static analysis
```

The Android SDK lives on the Windows side: build from Android Studio or a Windows shell (`gradlew.bat`).
