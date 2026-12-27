# Mono — UI/UX spec

Status: v2, the bar (2026-12-27). Scope: home, the bar, drawer/search, sheets, settings, onboarding.
Reference screenshots live in `docs/design/references/<launcher>/` (local only, gitignored; sources in `references/SOURCES.md`). Cited below as `ref:<launcher>/<NN>`.

Hard constraints from `AGENTS.md` that shape every decision here: no `INTERNET` permission, no polling, `LauncherApps` as the app source, rows not screens (`HomeRow`), strict Material 3 Expressive with `MaterialTheme.motionScheme`, no Google services, strings in `strings.xml`, never placeholder data.

---

## 1. Design principles

1. **One calm column.** The apps you chose live in one vertical list. No pages, no grid, no dock. If it is not worth a row, it is not on home.
2. **One bar under the thumb.** What is going on right now (music, a timer, a route, quiet mode) and what you do with your thumb (search, reply, edit) share one bar that never moves, on home and over the drawer. What an app has to say stays in its own row.
3. **Quiet by default, rich on request.** At rest a row is one line of big text and the bar one line of words. Detail opens in place, on touch.
4. **Everything grows from what was touched.** A sheet, a page, a panel comes out of what opened it and goes back to it; a back swipe shows where it leads; closing never holds up the next touch.
5. **Legible on any wallpaper.** Typography and scrims adapt to the wallpaper; we never trust the user's wallpaper to be "nice".
6. **Private and honest.** All data stays on device; every permission is asked for in context with the exact reason; missing permissions show a real prompt row, never fake data.

---

## 2. What we take / reject from each reference

| Launcher | Take | Reject | Refs |
| --- | --- | --- | --- |
| **Niagara** | Single left-aligned list with large labels; glance header (clock + date) directly above the list; right-edge alphabet rail with a *wave* that bulges toward the finger; music card inline in the list; notification preview opening from the row with reply + smart chips; text-first look on dark wallpapers | Decorative display clocks ("MON" split typography) as default; agenda+weather as a separate bottom sheet (we inline it); theme marketplace | `ref:niagara/01`, `03`, `07`, `09`, `06`, `11` |
| **Kvaesitso** | Widgets as a vertical column of full-width cards (weather/music/calendar), "Edit widgets" mode; search that returns typed result cards (calculator, unit converter, files) | Cards stacked as a separate screen away from apps; heavy opaque cards on wallpaper; Wikipedia/web results (needs network) | `ref:kvaesitso/02`, `04`, `05`, `06` |
| **Smart Launcher 6** | Glance header that carries *next event + alarm* in two quiet lines; responsive widgets that reflow to the width they get; locked private space concept | Glassmorphism grid, icon bubbles, colour pickers with hex values (breaks dynamic colour), Google search pill | `ref:smart-launcher/01`, `03`, `06`, `02`, `04` |
| **Lawnchair** | Themed monochrome icons that follow dynamic colour; At a Glance toggles per data source (date, battery, now playing) in settings; plain M3 settings list | Grid home, dock, Google search bar | `ref:lawnchair/02`, `04`, `03` |
| **Olauncher** | Text-only mode: no icons, generous line height, nothing else; keyboard-first drawer (type to filter) | Hard-coded white text with no scrim (fails on light wallpapers, see snow in `02`) | `ref:olauncher/01`, `02`, `03` |
| **Before Launcher** | Notification *filter*: chosen apps go to a quiet inbox instead of buzzing; drawer sections (pinned / recent / A–Z) | Right-aligned list (hurts scanning for LTR); filtered inbox as a separate screen | `ref:before-launcher/02`, `03`, `01` |
| **Ratio** | Usage-awareness on the long-press sheet; "essentials vs favourites" tiers | Neon accent tiles, dense grid, paid/proprietary model | `ref:ratio/01`, `03` |
| **Nothing Launcher** | Bold, single-purpose widgets that read in one glance; big shape-masked icons as a deliberate *focus* element | Dot-matrix brand typography and red accent (trade dress); icon grid | `ref:nothing-launcher/01`, `03` |
| **Android 16 system UI / M3 Expressive** | Media card with wavy progress (`LinearWavyProgressIndicator`) and pill play button; expressive shape morphing on press; emphasized type; large rounded tonal containers | Copying Pixel's clock font or At a Glance layout literally | `ref:android16-system-ui/02`, `03`, `ref:m3-expressive/02`, `03` |

---

## 3. Information architecture

```
Home (list)  ── swipe up ──▶  Drawer (all apps)
   │                              │
   ├─ the bar: search, player, timer, route, reply, edit tools (same place on both)
   ├─ long-press an app ─▶ its sheet (its icon flies into it)
   ├─ long-press empty ─▶ home's sheet ─▶ edit, widget, quiet mode, settings
   ├─ tap / long-press the clock ─▶ the day / the clock's sheet
   └─ swipe down ─▶ system notification shade
```

| Place | Lives here | Why |
| --- | --- | --- |
| **Home** | Glance header, favourites (≤ ~9) and folders, widget rows, a permission prompt row | One-thumb daily surface; everything here earns its pixels. |
| **The bar** | A round button and one strip: a page per thing going on, the search field, the reply field, edit mode's tools | The thumb always finds it at the same place, so nothing else has to float |
| **Drawer/search** | All apps A–Z, letter rail, search (apps, shortcuts incl. Phalanx conversations, settings, calculator, contacts later), hidden apps entry at the very end | Search and browse are the same task: find the thing. Keyboard opens immediately when entered via the search gesture. |
| **Sheets** | An app's options (with its pages: name, folder, swipe left, daily limit), home's, the clock's, the player's, the bar button's; widgets, folders, backup | Keeps home free of chrome. Drawn in home's own window, so they move with it. |
| **Edit mode** | Drag to reorder, remove, add a favourite or a widget, density, list position | Spatial edits need a spatial mode, not a settings page. |
| **Settings** | Home, appearance, drawer, focus, privacy (§10) | Configuration that is rarely touched. Reached from home's sheet, the drawer's list options and search. |

---

## 4. Home layout

### 4.1 Anatomy (default, with icons)

```
┌──────────────────────────────────────┐
│ status bar (transparent)             │
│                                      │
│  14:08                               │  the clock
│  Standup in 12 min                   │  one line: the fact nearest in time
│                                      │
│                                      │  ← flexible space (list bottom-anchored)
│  ◐  Wanda                            │
│  ◐  Phalanx                     ● 3  │  count; opens the messages in place
│     Léa: see you at 7 pm?            │  latest message (1 line)
│  ◐  Calendar                         │
│  ◐  Camera                           │
│  ◐  Firefox                          │
│                                      │
│ ┌───────────────────────────┐  ╭───╮ │
│ │ ▣ Harvest Moon · N. Young │  │ ⌕ │ │  the bar: what is going on, and the button
│ └───────────────────────────┘  ╰───╯ │
└──────────────────────────────────────┘   letter rail appears on edge touch
```

- **Bottom-anchored list.** Favourites stack upward from the search affordance, so the most-used rows are in the thumb zone (Niagara and Olauncher both centre/bottom their lists: `ref:niagara/09`, `ref:olauncher/01`). Header stays top-left.
- **Row order is user order.** Nothing live reorders favourites.
- **Round button** at the bar's end: search by default, or an app chosen from its sheet (long press). With nothing going on, the bar is this button alone. The swipe up still opens the drawer.
- **Rail on home.** A finger on home's end edge, anywhere from under the status bar to the button, brings out the letter rail (§7.5). Holding a letter fades and sinks home's content (to 96 %) and shows that letter's apps where the drawer's list would; ★ brings home back. Lifting on a letter fades the drawer in at that letter without rising; lifting on ★ stays home.

### 4.2 Glance header

The clock, then **one line**: the fact nearest in time among those allowed in settings.

| Fact | Source (no network) | Said when |
| --- | --- | --- |
| Next event | `CalendarContract` (`READ_CALENDAR`), observed | Granted and switched on, event close enough to matter |
| Next alarm | `AlarmManager.getNextAlarmClock()` + its broadcast | Rings within 12 h |
| Battery | `ACTION_BATTERY_CHANGED` sticky | Low, charging or saving |
| Date | `ACTION_TIME_TICK` | Nothing nearer |

- Tapping the clock or the line, or pulling home down, unfolds the **day** under it (`DayCard`): what is ahead, each with its action.
- Long-pressing the clock opens its sheet: the clock's settings under the clock itself, which follows each change.
- No weather: requires network. Do not offer it (no fake fallback).

### 4.3 Favourite row

| Property | Value |
| --- | --- |
| Height | 60 dp min (default density), 52 dp (compact), 68 dp (comfortable) |
| Label | `headlineSmall` (24 sp) default; `titleLarge` compact; `headlineMedium` comfortable |
| Icon | 32 dp, themed monochrome if available (`AdaptiveIconDrawable.getMonochrome()`), else full icon; or none in text-only mode |
| Badge | Count pill (`Badge`) aligned to label baseline, right edge 24 dp; dot only if count unknown |
| Work profile | Small briefcase badge on icon (from `LauncherApps` user badge) |
| Press | Shape morph of the row's pressed container (rounded 12 → 28 dp, `MaterialShapes` not needed) + label scale 0.98 |

### 4.4 The bar (`ui/bar`)

A strip of 64 dp and a round button, at the same place on home and over the drawer. It holds one page at a time; with several things going on, a swipe along it goes from one to the next.

| Page | Data source | Resting | Open (tap) |
| --- | --- | --- | --- |
| **Music** | `MediaSessionManager` via the listener grant; callbacks only | Artwork, title, artist, play/pause; progress along the strip | Artwork, transport, wavy seek line, what is up next |
| **Live activity** (timer, route, progress) | Ongoing notifications | What it says, its time | Its words in full and its own actions |
| **Quiet mode**, **focus on one app** | Mono | What is on, until when | How to end or extend it |
| **Search** | — | The field, in the drawer or from the button | Results rise above it, best one nearest the thumb |
| **Reply** | `RemoteInput` of the conversation answered from its row | The field, and who it goes to | — |
| **Edit** | — | Add, density, list position, done | — |

Rules:
- Only real data: nothing going on, no page. No permission → a single prompt row on home.
- The strip opens upwards out of itself and closes on a tap outside, a scroll, a drag down or back.
- Sibling-app contract (Wanda, Phalanx): optional signature-protected provider so they can publish richer data (Wanda: "Up next"; Phalanx: unread per room). No network. Mono works fully without it.

**Messages** stay with their app: its count or its preview line opens them under its row, in place, with reply, mark read and the notification's own actions. **Widgets** are rows next to the app they belong to.

### 4.5 Empty state (first launch, no favourites)

```
│  09:41                               │
│  Thu 29 Oct                          │
│                                      │
│  Your calm place.                    │  headlineMedium
│  Pick the few apps you use every day.│  bodyLarge, onSurfaceVariant
│                                      │
│  [ Choose favourites ]               │  filled button (M3 Expressive, round)
│  Swipe up for all apps               │  labelLarge hint
```

### 4.6 Edit mode

Entry: long-press empty space → *Edit*, or drag a held favourite.

- The rows become cards with a handle and a remove button; the wallpaper dims.
- The bar becomes the tools: add an app or a widget, density, where the list sits, done.
- Drag uses haptic `SEGMENT_TICK` on each slot change, `GESTURE_END` on drop.
- Accessible alternative: each row exposes custom actions "Move up", "Move down", "Remove".

---

## 5. Visual system

### 5.1 Type scale

Font: **Google Sans Flex** bundled as a variable font (`res/font/google_sans_flex.ttf`, OFL, the same file Wanda and Phalanx ship; no GMS downloadable fonts). Display, headline and title styles set the `ROND` axis to 65 and run heavier (SemiBold to ExtraBold, tight tracking); body and label styles stay at `ROND` 0. Scale in `ui/theme/Type.kt`.

| Role | M3 token | Size / line | Use |
| --- | --- | --- | --- |
| Clock | `clockStyle` | 88/92 sp, ExtraBold, -2 sp, tabular figures; AM/PM at 0.4 em | Header time |
| Header meta | `titleMedium` | 16/24 sp | Date, alarm, event |
| Row label (default) | `headlineSmall` | 24/32 sp | Favourites |
| Row label (compact) | `titleLarge` | 22/28 sp | Dense lists |
| Live row title | `titleMedium` | 16/24 sp | Track, sender |
| Live row body | `bodyMedium` | 14/20 sp | Artist, preview |
| Drawer item | `titleLarge` | 22/28 sp | All apps |
| Rail letter | `labelMedium` | 12/16 sp | Alphabet |
| Rail bubble | `headlineSmall` | 24/32 sp | Scrub indicator |

Clock styles (setting): Default (above), Stacked (hours over minutes, like `ref:kvaesitso/01` / `ref:android16-system-ui/01`), Small (one line). No novelty fonts.

### 5.2 Spacing grid

- Base unit **4 dp**; layout steps 8 / 12 / 16 / 24 / 32.
- Screen side gutter **36 dp** (compact width), **48 dp** (medium); rows never span tablets wider than 560 dp — centre the column (`ref:niagara/09` foldable).
- Icon ↔ label gap 24 dp. Row vertical padding 8 dp. Live card inner padding 16 dp, outer inset start = label start.
- Header → list gap ≥ 44 dp; list → search affordance 16 dp.

### 5.3 Shapes (M3 Expressive)

| Element | Shape |
| --- | --- |
| Scale | 8 / 12 / 18 / 26 / 36 dp (`ui/theme/Shape.kt`), rounder than baseline, shared with Wanda and Phalanx |
| Grouped lists (drawer letters, search results, settings, sheets) | Segmented: 26 dp outer corners, 8 dp at the seams, 2 dp gaps (`SegmentedColumn`) |
| The bar | A 64 dp pill whose corners ease to 32 dp as it opens |
| A choice in a row | Connected buttons; the chosen one rounds out and takes a little more of the row |
| Play/pause | Round → squircle on press (`ToggleButton`/`IconButton` shape morph) |
| Rail bubble | A circle (`CircleShape`) in `inverseSurface`, 56 dp, scaling up from 60 % on scrub start; its letter swaps at once |
| Sheets | Round top corners on `surfaceContainerLow`; main actions as tall tonal tiles whose corners tighten on press |
| Icon mask (full-colour adaptive icons) | System mask by default; setting: Circle, Squircle, Cookie (`Cookie9Sided`), Clover (`Clover4Leaf`). Work icons keep the system mask under their badge |

### 5.4 Colour over arbitrary wallpapers

- Theme: `MaterialExpressiveTheme` with `dynamicDarkColorScheme`/`dynamicLightColorScheme` from wallpaper.
- **Legibility scrim:** home draws a vertical gradient scrim behind header and list only (not the whole screen): `surface` at alpha α behind the whole header and every row, even across a phone; where the two stand far apart (a large window) it eases (smoothstep, no visible band) to 0 halfway between them. A soft `surface` halo under home text carries legibility where the scrim thins. α is computed once per wallpaper change from `WallpaperManager.getWallpaperColors()` + `HINT_SUPPORTS_DARK_TEXT`:
  - dark-text-friendly wallpaper in light theme → α 0.35, `onSurface` text;
  - otherwise dark scheme text, α 0.45 (0.65 if wallpaper is busy, see below).
  - Listen to `WallpaperManager.OnColorsChangedListener` (no polling).
- **Busy wallpaper fallback:** optional "Text shadow" setting (1 dp y-offset, 4 dp blur, `scrim` 40 %) for users who refuse a scrim (fixes the `ref:olauncher/02` snow case).
- Target contrast: row labels ≥ 4.5:1 against the scrimmed wallpaper; badges and icons ≥ 3:1.
- Live cards are opaque `surfaceContainer` (never glass), so their contents always meet contrast regardless of wallpaper (reject `ref:smart-launcher/02`).
- The player's page may tint from artwork (`Palette`-free: derive seed with `dynamicColorScheme`-style quantization in-app, or keep `secondaryContainer`) — must still pass 4.5:1.

### 5.5 Icons vs text-only

| Mode | Look |
| --- | --- |
| **Icons (default)** | 32 dp themed monochrome icons in `onSurfaceVariant`; full-colour fallback for apps without monochrome layer |
| **Colour icons** | Original icons, masked |
| **Text only** | No icons; label start = gutter; badges remain (`ref:olauncher/01`) |

### 5.6 Themes

| Theme | Behaviour |
| --- | --- |
| System | Follows dark/light |
| Light / Dark | Forced |
| **AMOLED** | Dark scheme with `surface*` roles mapped to `#000000` and container roles lifted by 4–8 % lightness; with it on, a "Solid black wallpaper" toggle makes the window opaque black instead of showing the wallpaper |

---

## 6. Motion & haptics

All specs from `MaterialTheme.motionScheme` (Expressive scheme via `MaterialExpressiveTheme(motionScheme = MotionScheme.expressive())`). Reduced motion → `NoMotionScheme` (existing).

| Transition | Spec | Notes |
| --- | --- | --- |
| Drawer open/close (swipe-up) | Opens on `defaultSpatialSpec()`, drawn with its slight overshoot so it lands softly; closes on `fastSpatialSpec()`; `defaultEffectsSpec()` for scrim alpha | Follows finger 1:1; settles with spring overshoot on release |
| Drawer list rows | Rise 24 dp and fade in, staggered, on `defaultSpatialSpec()` | Only as the drawer opens |
| Drawer list ends | Rubber band past the end (up to 64 dp), back on `defaultSpatialSpec()` without wobble; a fling into the end is nudged past it by a third of its leftover speed | Replaces the platform stretch; the top end still pulls the drawer down |
| Drawer → search keyboard | `fastEffectsSpec()` fade of list chrome | IME inset animated by `WindowInsets.ime` (system) |
| The bar opening, a row's messages | `defaultSpatialSpec()` for height (`animateContentSize`), shape morph large→extraLarge via same spec; content `fastEffectsSpec()` fade-in after 50 % | One expanded at a time |
| A page comes to the bar (media starts) | `slowSpatialSpec()` height from 0 + `defaultEffectsSpec()` alpha | The strip grows out of the button |
| Badge count change | `fastSpatialSpec()` scale 0.8→1 | No bounce for decrements |
| Letter rail scrub | Wave centre and bubble follow the finger one to one (direct manipulation); the bend comes in on `fastSpatialSpec()` and settles back on `defaultSpatialSpec()` (a little overshoot); bubble scale `fastSpatialSpec()`; on home the letters fade in from the finger outward | Bend 40 dp on touch plus up to 48 dp more as the finger slides toward the list, raised-cosine falloff over ±9 letters, no letter zoom (`ref:niagara/03`) |
| Press feedback | `fastSpatialSpec()` shape/scale | |
| Edit mode enter | `defaultEffectsSpec()` scrim + `defaultSpatialSpec()` handles slide in | |
| Sheets | `defaultSpatialSpec()`, home stepping back behind them; the app's icon flies from its row into the sheet's head and back | Drawn in home's window; a closing sheet takes no touches |
| Settings, and each of its pages | A window onto it grows from what was touched (the finger, the hub's row) to the whole screen on `defaultSpatialSpec()`, its content following in; back into it on `fastSpatialSpec()`. A back swipe makes it a card, 90 % and 44 dp round, leaning off the swiped edge | Touches go to what is under it as soon as it leaves; the hub dims and steps back to 95 % |
| Setup's card | Up from the foot on `defaultSpatialSpec()`; steps slide in 46 dp from the side they come from, the card growing to fit | Home's rows stand on its edge |
| A setting that depends on another | Unfolds in its card, whose corners follow | |

Haptics (`View.performHapticFeedback`, respects system setting):

| Event | Constant |
| --- | --- |
| Rail letter change | `SEGMENT_FREQUENT_TICK` (fallback `CLOCK_TICK`) |
| Long-press opens sheet | `LONG_PRESS` |
| Drag slot change (edit) | `SEGMENT_TICK` |
| Drop / drawer settle open | `GESTURE_END` |
| Play/pause, send reply | `CONFIRM`; failure (`ActionResult.Failed`) → `REJECT` |

---

## 7. UX flows

### 7.1 First run / onboarding

Shipped (`ui/onboarding`). Setup is a card at the foot of a live home: what is chosen shows above it at once. The card grows and shrinks with each step on the spatial spring, and home's rows stand on its top edge (`standingAbove`), so they come down to their place as it leaves and the bar takes its own. Five short bars say how far it is. Never blocks: Mono works with zero permissions, and a step that asks Android for something has *Later* beside its main button. Steps the system already reports done are passed over, also on the way back from a system screen. Until the end, touches on home stop at the card's layer.

1. **Welcome** — "A phone that leaves you alone." Primary: *Get started*.
2. **Set as home** — `RoleManager.createRequestRoleIntent(ROLE_HOME)`. If already holder, passed over.
3. **Everyday apps** — up to ten chips: today's most used with usage access, then what the phone uses for calls, messages, photos, the web… (`EverydayApps`); no private space. A touch puts the app on home there and then, in the order touched; another takes it off. *Another app* opens the drawer to pick from, the card stepping aside meanwhile. Past 9: "Fewer is calmer".
4. **Notifications (optional)** — `ACTION_NOTIFICATION_LISTENER_DETAIL_SETTINGS` with Mono's component. Primary: *Allow*, then *Try again*.
   - 4a. **Restricted settings (Android 13+ / GrapheneOS):** a row, *Is the switch greyed out?*, opens a sheet with the three steps: *Open App info*, tap ⋮ → *Allow restricted settings*, come back and try again.
5. **Calendar (optional)** — `READ_CALENDAR` request; granted turns the Calendar setting on and ends setup, Later leaves it off.

Home then has a one-time "Swipe up for all apps" chip, shown until the drawer is first opened.

Until it is known whether setup was done (a few ms on a cold start) nothing is drawn over home, so normal starts never flash a card.

### 7.2 Adding a favourite

1. Drawer → long-press app → sheet → *Add to home*. (Or edit mode → *+ App* → picker.)
2. Row is inserted at the bottom of the list (closest to thumb); toast-free: the drawer closes and the new row pulses once (`defaultEffectsSpec` highlight).
3. If it has notifications, its count and preview line are there at once.

### 7.3 Adding a widget

1. Home's sheet → *Widget*, or edit mode → add.
2. A sheet lists the installed widgets by app; picking one binds it, then its own setup if it has one.
3. It is a row: drag it in edit mode, long-press it for its size and options.

### 7.4 Searching & launching

1. Tap the bar's button → its strip becomes the field, with the keyboard up. Swiping up opens the drawer, where the same button does the same. Left empty, the field folds back.
2. Typing filters instantly (case/accent-insensitive, initials match — existing ranking). Results are one list: calculator result → apps (best first) → the private space, by name → shortcuts (e.g. Phalanx rooms) → contacts (opt-in) → settings → "Search in <browser>" (only when nothing else matched; the browser does the searching).
3. *Go* on keyboard launches the top result; the top result has a tonal highlight so users know what Go does.
4. Launch: app opens with the system launch animation from the row's bounds (`ActivityOptions.makeClipRevealAnimation` / `makeScaleUpAnimation`).
5. Back/home returns to a cleared search.

### 7.5 Scrubbing the alphabet rail (drawer and home)

1. Rail sits right edge, 24 dp wide touch target 48 dp, letters only for those present; ★ at top for favourites (`ref:niagara/01`).
2. Touch-down: bubble appears left of finger with current letter; the rail bends toward the list at once, one long curve centred on the finger.
3. Move: list jumps to section start (`scrollToItem`, not animated, during scrub); haptic tick per letter.
4. Release: bubble shrinks back and fades; list stays. Lift outside rail cancels nothing — position is kept.
5. From home: the same rail, over home; the held letter's apps take home's place (§4.1) and a lift on a letter opens the drawer there.
6. TalkBack: rail is replaced by a "Jump to letter" action on the list and an adjustable rail node (swipe up/down = next/prev letter).

### 7.6 Interacting with now-playing

| Gesture on the bar's music page | Action |
| --- | --- |
| Tap play/pause | `transportControls.play()/pause()` |
| Tap the strip | Open the player (transport, seek, up next) |
| Tap the artwork or the title, player open | Open its app (`sessionActivity`) |
| Swipe the artwork, player open | Next / previous track |
| Drag on the wavy line | Seek (`seekTo`), if supported |
| Long-press | The player's sheet: its settings |
| Session ends | The page leaves after the time paused chosen in settings, or at once when the session is destroyed |

### 7.7 Reading / replying to a notification inline

1. Phalanx's row shows its count and one preview line (latest message, `MessagingStyle` sender: text).
2. Tapping either opens its conversations under the row, in place.
3. *Reply* → the bar becomes the field, over the keyboard, naming who it goes to; the row stays in view above it.
4. Send → fires the notification's `RemoteInput` action; on success haptic `CONFIRM`; on failure an error (no silent drop).
5. *Mark read* / other actions → fire the notification's own actions; Mono never invents actions.
6. Tap a conversation → opens the notification's `contentIntent` (deep link into the room).
7. Sensitive content: if the system redacts content (Android 15 OTP redaction, lock-screen privacy), show "Content hidden", not a guess.

### 7.8 Hiding apps

1. Drawer long-press → *Hide*. Snackbar with *Undo*.
2. Hidden apps disappear from drawer and search.
3. Drawer bottom: "Hidden apps (n)" row → list with *Unhide*. Optional setting: require device credential (`BiometricPrompt` with `DEVICE_CREDENTIAL`) to view hidden apps.
4. For real separation, point users to Android **Private space** / work profile; Mono shows those profile apps badged (inspired by `ref:smart-launcher/06`, but using the OS feature).

### 7.9 Focus / quiet mode

1. Toggle from: home's sheet or Settings, which ask for how long, or a Quick Settings tile (`TileService`).
2. Effects (shipped): home shows only the favourites chosen as quiet apps, without badges or previews, plus the playing media and a quiet app's running timer or directions (progress rows stay out); every other row is hidden rather than dimmed. Opening the drawer meets a gate ("Quiet mode is on") with *Show all apps* and *Back to home*, the friction Before-style launchers add (`ref:before-launcher/01`).
3. Optional: link to an Android **Mode** via `NotificationManager.addAutomaticZenRule` (needs `ACCESS_NOTIFICATION_POLICY`), so DND and Mono's quiet mode switch together.
4. The bar's first page says it is on and until when; tap → end now or extend.

### 7.10 Private space (Android 15)

Five ways in, all to the same card at the foot of the drawer: the lock under the drawer's letters, the end of home's rail, the drawer's list options, searching "private", Settings → Privacy (with its Quick Settings tile). Locked, it asks Android's own lock. Hidden while locked, nothing shows but a search for its full name.

---

## 8. Gesture map

| Where | Gesture | Default action | Configurable |
| --- | --- | --- | --- |
| Home | Swipe up | Open drawer | Yes (drawer / search with keyboard) |
| Home | Swipe down | Expand notification shade | Yes (shade / quick settings / search) |
| Home | Double-tap empty | Nothing by default; optional "Lock screen" needs an opt-in accessibility service (`GLOBAL_ACTION_LOCK_SCREEN`), explained before enabling | Yes, off by default |
| Home | Long-press empty | Home's sheet | No |
| Home | Tap / long-press clock | The day under it / the clock's sheet | No |
| Home | Touch end edge | Letter rail over home: hold a letter to see its apps, lift on it to open the drawer there | No |
| Bar | Tap / swipe along / long-press | Open the page / next page / its sheet | No |
| Bar | Tap / long-press round button | Search (or the chosen app) / choose what it opens | Yes (search or an app) |
| Row | Tap | Launch app | No |
| Row | Long-press | Row sheet | No |
| Row | Swipe right on row with notifications | Open its messages | No |
| Row | Swipe left | The app's own action | Yes, per app |
| Drawer | Scroll down at top / back | Close drawer | No |
| Drawer | Touch rail | Scrub letters | No |
| Drawer | Tap the button / the list options | The field / whose apps, categories, newest first, private space, settings | No |
| Drawer | Long-press app | App sheet | No |
| Search | Keyboard Go | Launch top result | No |
| Any | System back | Close what is open, the topmost first, following the swipe → nothing on home | No |

---

## 9. Accessibility

| Area | Requirement |
| --- | --- |
| **TalkBack** | Each row is one focusable node: "Phalanx, 3 unread. Double-tap to open." The bar is a node of its own with its page's controls and custom actions (next, previous). Rail: adjustable node + list "Jump to letter" action. Edit mode: Move up/down/Remove custom actions. Header slots are individual nodes. |
| **Font scale 200 %** | Rows grow in height (no fixed heights; `heightIn(min=)`); labels ellipsize after 1 line, never clip. Clock caps at 1.3× scale to keep list visible. Verify with `@Preview(fontScale = 2f)`. |
| **Reduced motion** | `NoMotionScheme`; wave rail becomes a flat highlight; no shape morphs; drawer still follows the finger (direct manipulation is not "motion"). Respect `Settings.Global.ANIMATOR_DURATION_SCALE == 0`. |
| **Contrast on wallpaper** | Scrim algorithm (5.4) targets 4.5:1 for labels; "Increase contrast" setting raises α by 0.2 and switches icons to full-contrast `onSurface`. Honour system contrast level (`UiModeManager.getContrast()`, Android 14+). |
| **One-handed reach** | Bottom-anchored list; the bar at the bottom; rail usable with thumb (right side, mirrored in RTL); option to pin rail to left. |
| **Touch targets** | ≥ 48 dp for every interactive element, including rail letters (the visual letter is smaller). |
| **RTL** | Mirror rail, gutters and swipe-to-expand direction. |
| **Colour-independence** | Badges carry numbers; quiet-mode dimming also adds a "Paused" label for TalkBack. |

---

## 10. Settings structure

A hub of five pages (`ui/settings/SettingsCategory.kt`), each a list of sections (`SettingsSections.kt`):

| Page | Contents |
| --- | --- |
| Home | The clock live on the wallpaper, over: clock, under the clock (with upcoming events), music, notifications, gestures and the bar's button |
| Appearance | Looks, colours, wallpaper, icons, layout, readability |
| Drawer | List, what search also finds, history |
| Focus | Quiet mode, routines, screen time and the apps with a limit |
| Privacy | "Nothing leaves this phone", what Mono can read (live state, link to Android's page), private space, hidden apps, backup |

- Segmented M3 cards; a title and one short line, no icon unless the row leads somewhere. Where a setting stands is said at the end of its row.
- A row that depends on another setting unfolds with it.
- The hub ends on the version, which opens the fonts' licences.

---

## 11. Roadmap

Effort: **S** ≤ 1 day, **M** 2–4 days, **L** ≥ 1 week. Status (2026-10-30): every item below has shipped. The bar (2026-12) then moved the player and live activities off the list; the sections above describe the code.

### v0.2 — "Calm list, done right"
| Item | Effort |
| --- | --- |
| Bottom-anchored favourites + new type scale & spacing grid | S |
| Wallpaper-aware legibility scrim (`OnColorsChangedListener`) + text-shadow option | M |
| Themed monochrome icons + text-only mode | S |
| Now-playing row v2: wavy progress, expand to controls, swipe next/prev | M |
| Badge counts (not just dots) | S |
| Wave alphabet rail with bubble, haptic ticks, TalkBack adjustable | M |
| Onboarding flow incl. restricted-settings helper, favourites and calendar steps | M |
| Empty state | S |
| AMOLED theme + solid black wallpaper | S |

### v0.3 — "Hub"
| Item | Effort |
| --- | --- |
| Notification preview row + inline reply (RemoteInput) | L |
| Calendar row + header next event (`CalendarContract`) | M |
| Edit mode (drag reorder, live-row toggles, floating toolbar) | L |
| Search: settings + calculator results, top-result highlight | M |
| Quiet mode (local) + QS tile | M |
| Hidden apps with credential lock | S |
| Accessibility pass (200 % font, custom actions, contrast mode) | M |

### Later
| Item | Effort |
| --- | --- |
| Sibling-app contract (Wanda "up next", Phalanx per-room unread) via signature provider | M |
| Hosted third-party `AppWidget` rows | L |
| Quiet mode ↔ Android Modes (`AutomaticZenRule`) | M |
| Contacts in search (`READ_CONTACTS`, opt-in) | M |
| Tablet/foldable centred column & landscape | M |
| Usage-aware long-press sheet (`UsageStatsManager`, opt-in, `ref:ratio/01`) | M |

### Next — "Home, shaped"
| Item | Effort |
| --- | --- |
| Folders on home: grouped favourites that open in place | M |
| Live updates: ongoing timers, navigation and progress as rows under their app | L |
| Routines: a daily window that brings chosen apps first | M |
| App lock: launches and notifications of a locked app wait for the screen lock | M |
| Wide layout: home with the bar under it, the drawer beside it as a card with its apps in columns, two-pane settings | M |
| Reachable layout: clock low, everything in thumb reach | S |
| Simple mode ("Large and simple"): bigger rows and text, only the clock and date | S |
