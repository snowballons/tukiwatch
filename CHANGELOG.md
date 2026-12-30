# Changelog

All notable changes to this project are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

The current Android version is declared in
`app/gradle.properties`. Releases are published as GitHub Releases with
the APK attached.

Entries for 1.1.4 and earlier describe the retired Expo/React Native app and
FastAPI backend; their paths are historical.

## [Unreleased]

### Added

- Branded launcher icon and splash screen built from the TukiWatch mark, with
  the “Every stream. One watchlist.” slogan and a dark, cyan-accented theme.
- GitHub Actions CI workflow covering Kotlin unit/UI tests, desktop harness
  tests, debug APK assembly, and the Python engine parity suite.
- Kotlin Multiplatform port (`app/`), Android-only, backend removed:
  - Phase 1 engine parity — the on-device Streamlink engine (Chaquopy) now returns
    `tukiwatch-core` metadata (title/author/category/stream_id/platform), the full
    error taxonomy (`no_plugin / browser_required / plugin_error / unexpected`)
    carrying the structured `{type, error, message, reason, alternative}` payload
    the Expo app rendered, and `twitch-supported-codecs` widened to `h264,h265,av1`.
  - Phase 2 data layer — SQLDelight `favorites` table with a schema identical to the
    Expo SQLite one and a 1:1 DAO port of `lib/db.ts`; JSON export/import v1 as the
    migration vehicle; DataStore prefs (theme mode, onboarding, update-skip version,
    BYO Helix keys); `networkErrors.ts` classification ported onto the
    Chaquopy/Streamlink cause chain; `LivenessRepository` running staggered
    foreground status with the 5-min cadence and `_fetchedAt` enrichment.
  - Desktop harness — `desktopApp` now opens a real Compose window over the shared
    engine/repositories instead of the Compose Multiplatform template. It resolves a
    URL, renders metadata, structured errors, qualities and engine timings, and drives
    My List (file-backed SQLite) with on-demand liveness. Covered by 5 state tests and
    3 Compose UI tests (the UI tests run with a display or skip when headless).
  - Shared UI module — `:ui` owns the Compose surface (theme/palette, status pill,
    metadata card, error card, My List row, quality chips). Android's player and
    My List consume it, and the desktop harness renders the same components. `:shared`
    is now headless: the template `App.kt` and its Compose dependencies were removed.
  - Shared state holders — `StreamController` (resolve, 45-min result cache, h264-first
    quality ordering, background pause/resume, live-edge recovery, codec fallback) and
    `LibraryController` (favorites membership, JSON v1 export/import, liveness state) now
    live in `:ui`. Android's ViewModels only own ExoPlayer, its error-code mapping and SAF
    `Uri` adapters; covered by 11 controller tests on the JVM.
  - Phase 3 full navigation & screens — Compose bottom navigation (Home / My List / Add /
    Settings) and stack overlays (Full Player, Privacy Policy, Terms of Service, Onboarding).
    - `HomeScreen`: live stream catalog with platform filters, search bar, and empty states.
    - `LibraryScreen`: complete favorites manager with search, platform filters, SAF JSON
      import/export, and delete confirmation dialogs.
    - `AddScreen`: preset platform selector (Twitch, YouTube, TikTok, Kick, Facebook,
      Instagram, custom), identifier input, on-device preview resolve, and direct save/play.
    - `FullPlayerScreen`: 16:9 ExoPlayer surface, live status badges, quality chip switcher,
      error card, and official platform app launcher via Android intents.
    - `SettingsScreen`: theme mode switching (System / Light / Dark), DataStore persistence,
      JSON backup shortcuts, build info, and legal links.
    - `OnboardingScreen`: first-run walkthrough with DataStore completion persistence.
    - `StreamCard`: responsive card with status pills, platform badges, and metadata.

### Fixed

- Live-edge recovery replayed the cached tokenized URL instead of re-extracting:
  `resolveAndPlay` now takes `forceRefresh` and the recovery path sets it, so an
  expired URL is not served from the 45-minute cache.
- Kotlin `EngineResult`/`StreamStatus` declared camelCase properties without
  `@SerialName`, so the Python bridge's snake_case keys (`original_url`,
  `stream_id`, `viewer_count`, `stream_types`, `best_quality`, `error_details`)
  decoded as null. The player metadata card lost stream types/viewer counts and
  the result object lost the resolved source URL and stream id.
- `stream_engine.py` now maps a surfaced Streamlink `NoStreamsError` to
  `offline` (as `tukiwatch-core` does) instead of classifying it as a plugin
  error; `check_status` honours the caller's `options_json` instead of silently
  resetting the session.
- `unexpected` failures now carry the same structured
  `{type, error, message, reason, alternative}` payload as the other error
  classes, so the player error card is populated.
- Desktop `SubprocessStreamEngine` invocations were parsed as
  `stream_engine.py <url> [wanted]`, so `resolve_details <url> {} all` used
  `"{}"` as the wanted quality. The script now dispatches on entrypoint while
  keeping the legacy URL form.
- Desktop `SubprocessStreamEngine` hardcoded one machine's `python3.11` and an
  absolute script path, so it failed wherever Streamlink lived in a venv. It now
  discovers a Streamlink-capable interpreter (repo `.venv` / `tukiwatch-core/.venv`,
  then PATH) and the engine script by walking up from the working directory, with
  `PYKOT_PYTHON` / `PYKOT_SCRIPT` still winning. Subprocesses now have a timeout,
  drain stdout on a side thread, and extract the JSON object past Streamlink logs.
- Restored the 14 PNG assets that the Phase 1 commit deleted unintentionally.
  They now live in `assets/` and `web/assets/` after the repository move.
- The full `:shared:jvmTest` suite deadlocked: `LivenessRepositoryTest` ran its
  own `runBlocking` on the same single-thread dispatcher it dispatched DB work
  to, then blocked that thread on a `CountDownLatch`. The fixture now seeds
  outside the DB dispatcher, uses `CompletableDeferred`, and a hanging test
  fails the build after five minutes.
- The offline banner was unreachable for real engine failures.
  `ChaquopyStreamEngine.checkStatus()` returns `plugin_error` results instead of
  throwing, so `isNetworkError()` never saw them. Python now flags transport
  failures with `error_details.error_class = "network"` (DNS, timeout,
  connection refused/reset, urllib3 retry text), `LivenessRepository` sets
  `tickDegraded` from that typed result, and the classifier also matches
  Python/urllib3 messages.
- Liveness was documented as foreground-only but used a composition-scoped
  `LaunchedEffect`; it now runs inside `repeatOnLifecycle(STARTED)`.
- Offline My List rows displayed the internal `"No streams available"` sentinel
  as a subtitle. `check_status` now returns the same `title`/`author`/
  `thumbnail` fallbacks as the resolve path with `error = null`.
- Removed `discovery.md`, which `3c08ce1` reintroduced identically to the file
  intentionally deleted in `2c67f22`.

### Changed

- The repository is now Android-only: the Kotlin Multiplatform app lives in
  `app/`, the static site in `web/`, and README assets in `assets/`. The Expo
  client, FastAPI backend, Docker/Railway deployment files, and legacy CI
  workflows were removed.
- Root documentation now describes the Kotlin app and the embedded Python
  engine instead of the retired Expo/API stack.
- Player and Add Stream now each use a single dropdown selector. Removed the
  redundant quick quality/platform chip rows and the player's Python timing line.
- Removed leftover KMP template scaffolding (`Greeting`, `Platform`), the three
  placeholder tests, and the unused `app_logo.png`. The launcher name is now
  `TukiWatch`.
- Centralized the app version in `app/gradle.properties`; Settings and desktop
  packaging read it. Chaquopy now defaults to `python3.11`, and the Python parity
  test moved to `src/test/python` so it is no longer packaged into the APK.
- Phase 3 scope: Discovery v1 is dropped (owner decision). No Discovery tab or
  default discovery source, and `twitch-live` is not part of v1.
- The KMP build now ships as `com.tukiwatch.app` (versionCode 13, v1.1.5) so it
  upgrades the Expo app in place. Release builds must be signed with the old
  keystore; debug installs require uninstalling the Expo app first.


## [1.2.7] - 2026-12-30

### Added

- **Separate APK for each ABI.** Releases now publish
  `androidApp-arm64-release.apk` for 64-bit devices and
  `androidApp-arm32-release.apk` for 32-bit devices, so each download carries
  only the native libraries and Python engine it needs.
- **More automated checks.** CI now runs Android lint, a release build and the
  Android host test task. `LibraryController` gained 9 JVM tests against a real
  in-memory SQLite database, and the connectivity offline rule and playback
  action routing moved to `:shared` with tests.

### Changed

- **Shorter splash, less frame work.** The brand intro now lasts 1.8 seconds
  instead of 3. Its motion is drawn in the draw and graphics layers, so each
  frame redraws the moving parts instead of recomposing the screen. A second
  Activity in the same process opens straight onto the app.
- **Python starts off the main thread.** Chaquopy now starts on a background
  thread and bridge calls wait for it, so the first frame does not wait for
  Python. On Waydroid the first frame moved from 4.5–6.0 s to 2.5–3.2 s over
  two runs.
- **My List updates one row at a time.** Adding or removing a favourite updates
  that row and checks only that URL instead of rechecking every favourite.
  Each liveness batch has a wall-clock limit, and the first batch after launch
  gets a longer budget so Python start does not time out every row.
- **Tab screens keep their state.** Search text, platform filters, Add form
  fields and the Discover list position survive tab switches.
- **Plain error messages.** Player and preview errors show a short message and
  a Retry action; raw engine fields sit behind Details.
- **Bigger touch targets.** Filter chips and Discover's Add button keep their
  small look but now have a 48 dp touch area.
- **Text moved to string resources.** All screen text in `:ui` and the Android
  host now lives in string resources (strings and plurals), ready for
  translation. Add Stream helper hints are structured values that the screen
  turns into text.
- **Smaller source files.** The player, app shell, Settings and Discover are
  split into smaller files, and `SettingsScreen` takes one actions object
  instead of 25 callbacks.

### Fixed

- **Same channel, one entry.** URLs are normalized before storage (scheme,
  `www.`, trailing slash, default port, tracking parameters), so two spellings
  of a channel cannot become two favourites. Existing rows are folded on first
  access. Adds use `INSERT OR IGNORE`, and backup imports run in one transaction.
- **Expired stream links recover once.** If the player reports an HTTP 401/403
  for a cached stream URL, the app clears that cache entry and resolves again
  once within a 30-second window.
- **Helix token encrypted on disk.** The Twitch/Helix access token is stored
  with AES-256-GCM using a key in the Android Keystore. A token saved in
  plaintext by an older build is still read, and a missing key reads as no
  token instead of crashing.
- **Cancelled work is not hidden.** Cancelled coroutines now rethrow
  `CancellationException` instead of treating it as an error.
- **Home empty state names the cause.** Home says when saved channels could not
  be checked or the device is offline, instead of telling the user to add
  channels.
- **Intent URLs are parsed in shared code with tests.** Share-sheet,
  `tukiwatch://` and web-link parsing moved to `:shared`; a bare `tukiwatch://`
  payload no longer accepts malformed values like `httpfoo`.

## [1.2.6] - 2026-12-23

### Added

- **Fixed live URLs in Discover.** 21 catalog sites now carry verified fixed
  live URLs. The site card and detail sheet list them as constant
  streams, and Add opens Add Stream with the URL filled in so you can preview or
  save it.

### Changed

- **Clearer offline behaviour.** Preview, quick add and playback now fail at
  once with a plain "No internet connection" message when the device is offline,
  instead of waiting for a network timeout. Home and My List say when the device
  is offline. An offline liveness tick marks existing rows offline and still
  shows favourites added while offline.
- **Simpler error cards with retry.** Error cards show a short title, a plain
  message and a Retry button. Raw engine fields moved behind an optional
  Details section. Network failures are classified correctly, including
  connection loss during playback, and the fullscreen player shows the error
  with Retry and Info actions.
- **Discover wording and layout.** Site headings and the info box now scroll
  with the list, technical plugin labels and option tables were removed, and
  constant streams open Add Stream instead of saving immediately.
- **Favourite state updates at once.** Saving or removing a stream updates the
  star and Save button before the database write and liveness refresh finish.
- **Faster splash.** The brand intro now lasts 3 seconds instead of 4.
- **Notification permission.** Android 13+ now asks for notification permission
  when background playback is on, so the playback control notification can
  show.
- **Security and privacy.** Helix credentials are excluded from Android backup
  and device transfer. Streamlink cookies are limited to the stream's own host,
  and bulk liveness checks use a separate session per worker.
- **Build and cleanup.** CI Python engine tests use Streamlink 8.6.3 to match
  the APK. The unused update reminder setting and dead library panel were
  removed.

### Fixed

- **Engine session and error details.** A session setup failure now returns the
  normal structured error details, and network failures keep their network
  classification instead of looking like plugin errors.

## [1.2.5] - 2026-12-16

### Added

- **Discover tab.** A new tab between Add and Settings browses the 132 sites in
  the pinned Streamlink 8.6.3 catalog. Filter chips narrow the list by Live, VOD,
  No sign-in, Regional and Browser required, and tapping a site opens a detail
  sheet with its domains, stream types, region, notes and plugin options.
- **URL-only Add Stream for long-tail sites.** The 17 catalog sites that map to a
  preset open Add Stream in preset mode. The other sites open Add Stream in
  URL-only mode with the site name as the field label and no invented template.
- **Open-site action for browser-only sites.** The "Browser required" warning now
  explains why the built-in player cannot play the site and offers an
  "Open <domain>" button that opens it in the browser.

### Changed

- **Search is a header icon.** Home, My List and Discover replace the
  always-visible search bar with a search icon in the header. Tapping it opens
  the focused field, and the close button clears the query. The list gains back
  the row the field used to take.
- **Discover layout.** The site count line under the Discover title is gone, and
  the filter chips wrap onto extra rows instead of being cut off.
- **Platform picker is a bottom sheet.** Add Stream's platform selector uses a
  full-width bottom sheet, so the preset names and subtitles are no longer
  truncated.
- **Auto picture-in-picture is off by default.** Settings → Playback explains how
  the in-app mini player, background playback and auto picture-in-picture
  interact. Users who already changed the setting keep their choice.
- **Consistent counts and labels.** Add and Discover show the same quick preset
  counts (20 presets, 17 match catalog sites), Home and My List use singular and
  plural wording ("1 channel live"), and live streams hide the seek bar and skip
  buttons behind a LIVE badge instead of showing controls that cannot apply.
- **Lists clear the tab bar.** Home, My List, Add, Discover and Settings add
  bottom padding so the last row ends above the floating tab bar.
- **Build override for the dev device.** `-PtargetSdk=33` overrides the Android
  target SDK for local testing; the release default stays 37.
- Repository: added a README download section, the interactive Discover demo in
  `demo/`, and README screenshots in `assets/`.

### Fixed

- **Fullscreen player.** The full-bleed video is now centered vertically on a
  portrait screen, immersive mode is re-applied after the window regains focus,
  and the header controls keep a minimum top inset so the clock never overlaps
  them.
- **Stale My List after a refresh.** A refresh request that arrived while a
  liveness tick was running was dropped. It is now queued and reruns once after
  the tick finishes.
- **Duplicate and placeholder text.** Cards hide the title when it repeats the
  streamer name, and the player metadata card hides author values that look like
  a placeholder word or a filename/URL tail.

## [1.2.4] - 2026-12-08

### Added

- **Four-page, swipable welcome tour.** The tour is a horizontal pager, so swiping
  leads and Continue and the page dots follow it. A new third page covers quality
  switching, background audio and picture-in-picture, the platform count in the
  copy matches the 20 presets the Add screen offers, and every page scrolls on its
  own so long copy survives short screens and large font scales. The dots are
  tappable 24 dp targets announced as "Page N of 4" to TalkBack.
- **Choreographed brand splash.** The plain fade is replaced by the full intro: a
  falling, squashing mark, staggered letter rise, purple glow burst, cyan rim
  light, masked shine sweep, pulsing loader dots and a 4-second zoom-blur exit.
  The mark is drawn in Compose Canvas, so `:ui` stays free of Android APIs, and
  the system "remove animations" setting is honoured.

### Changed

- **Live checks resolve five favourites at a time.** The engine's bulk check, the
  Android bridge and the liveness repository all move from three to five together
  — a mismatch between them silently capped the real width — and creation of the
  shared Streamlink session is now locked, since five worker threads reach it.
  On a large list this turns a 3+2 wave into a single wave per batch.
- **Settings reads as one list.** The subtitle under the Settings title and the
  "New" badge on Background playback are gone, and Auto picture-in-picture now
  says what it does: it keeps the stream in a floating window when you leave the
  app, on every version the app supports.
- **Refresh reads as refresh.** The icon is one continuous band ending in a solid
  arrow head instead of a ring with a separate head, which read as a loading
  spinner at small sizes.

### Fixed

- **Opening the official app no longer plays over it.** "Join live" and "Open in
  <platform>" launched the external app, which paused the activity; the lifecycle
  observer read that pause as a backgrounding and started foreground playback on
  top of the official stream. The handoff now pauses the player and suspends the
  playback service first, and marks the pause so background audio is not re-armed
  on the way out. A handoff that opens nothing resumes the stream rather than
  leaving it silently paused.
- The splash backdrop stays opaque until the stage exit finishes, removing the
  double-exposed app fade at the end of the intro.

## [1.2.3] - 2026-12-02

### Added

- **Join-live reminder.** The player is a preview — chat and the rest of the live
  experience only exist in the platform's own app — so after a while it now offers
  to hand over. Settings → Playback → Join live stream reminder sets the interval
  (5, 10, 20 or 30 minutes, or Off; default 10). Watch time counts only while the
  stream is playing on the open player, not the mini card, picture-in-picture or
  background audio, and the prompt appears once per stream. "Join live" opens the
  platform's own app; the prompt can also switch the reminder off.

### Changed

- **Refresh is an icon.** The Home and My List headers use a single glyph instead
  of the word, tinted like the layout toggle beside it; the loading spinner takes
  the same slot so nothing shifts while a check runs.
- **The player drops Save once the stream is saved.** A "★ Saved" button could only
  repeat what the header star already shows, so the action row now holds just
  "Open in official app"; the header star remains the un-save path.
- **Compact search fields.** Home, My List and Add Stream use a shared 42 dp field
  in place of Material's 56 dp `OutlinedTextField` and its untrimmable internal
  padding, keeping the placeholder, search IME action and clear button. Add
  Stream's identifier input uses the same field with its label as a caption above.
- **Smaller platform filter chips.** A shared 30 dp chip with a 12 sp label and
  tighter row spacing replaces the repeated Material3 `FilterChip` block on Home
  and My List, reclaiming vertical space while keeping checkbox semantics for
  TalkBack.

### Fixed

- The new refresh icon drew as a thin sliver: its filled ring was built from an
  outer and an inner outline in one path, so the nonzero fill rule cancelled the
  band. The ring is now two concentric circles under the even-odd rule with the
  arrow head as its own path.

## [1.2.2] - 2026-11-29

### Added

- **In-app mini player.** Leaving the player no longer stops playback: with
  Settings → Playback → In-app mini player on, Back collapses the stream into a
  160×90 card instead of closing it, and the card keeps decoding while you move
  between Home, My List, Add and Settings. The chrome minimize button collapses
  too; only the card's X stops playback. System picture-in-picture is unchanged
  and still arms only while the full player is on screen.
- Home listing layouts — Cards, Grid (2-column), and Compact (96×54 row thumbs).
  Toggle from the Home header icon or Settings → Home; the preference persists
  in DataStore like My List sort.
- `SECURITY.md` — supported versions, private reporting channel, in-scope
  surfaces, and what to expect after a report.
- `obtainium.json` and a one-tap Obtainium badge, so the app can be installed
  and updated straight from GitHub releases.

### Changed

- **Release notes are the changelog section, not a link to it.** The
  `Android Release APK` workflow normalises the `version` input (a leading `v`
  is stripped), so `v1.2.0` no longer yields the tag `vv1.2.0` or an empty
  changelog lookup, and it fails the run when `CHANGELOG.md` has no section for
  the version instead of silently publishing a "See CHANGELOG.md" placeholder.
  The arbitrary 120-line truncation of the notes was removed.
- Root documentation points at `SECURITY.md` for vulnerability reports.

### Fixed

- Persistent black gap under the status bar on every screen. The window still
  fitted system windows (no `enableEdgeToEdge()`), while `Scaffold` also padded
  for the status-bar inset — a double top inset that looked like spare space
  above "Good Morning". The activity now opts into edge-to-edge, drops the
  painted `statusBarColor`/`navigationBarColor`, and consumes the scaffold
  insets so nested screens cannot re-apply them.
- The collapsed player's stream title rendered black. The player is not inside a
  `Surface`, so `LocalContentColor` fell back to black on the app background;
  the header title and the fullscreen info sheet now use `onSurface`
  explicitly.
- The mini player's close button was unreliable. A 26 dp visual box left a ~24 dp
  touch target, so near-misses expanded the player instead of stopping it; the X
  now carries an invisible 48 dp hit area centred on the icon and stays above
  the expand layer.
- The collapsed player reserved a full-width strip above the tab bar for its
  card, which painted a blank band and clipped the content above it. The card is
  a true overlay now: content flows behind it and only its own slot is covered.

### Removed

- `version.json` — the retired Expo client's OTA manifest. Nothing in the KMP
  app reads it, and its `apkUrl` values (`tukiwatch-1.1.8-universal.apk`,
  `-arm64.apk`) never matched an asset on any published release, which ships a
  single `androidApp-release.apk`.

## [1.2.0] - 2026-11-15

### Added

- **Bulk/concurrent stream resolution** — the liveness ticker now resolves
  favorites in parallel batches (default 3 streams per batch) using Python's
  `ThreadPoolExecutor`. Streamlink's underlying network I/O releases the GIL
  during socket operations in C, so multiple streams are probed simultaneously
  rather than one-by-one. For a typical 9-stream library this cuts the full
  refresh cycle from ~27 s to ~9 s on a stable connection.
  - New Python entrypoints `check_status_bulk` and `resolve_details_bulk` in
    `stream_engine.py` accept a JSON array of URLs, dispatch them concurrently,
    and return an order-aligned JSON array of results. Each individual failure is
    isolated so a single bad URL never aborts the rest of the batch.
  - `StreamEngine` interface extended with `checkStatusBulk`; `ChaquopyStreamEngine`
    serialises the URL list, calls the Python bulk entrypoint via the Chaquopy bridge,
    and falls back to sequential per-URL resolution if the bridge call itself fails.
  - `LivenessSource` default `statusBulk` implementation wraps `status()` per-URL
    with per-item error isolation so custom sources automatically gain resilience.
  - `StreamlinkLivenessSource` overrides `statusBulk` to delegate to the engine's
    bulk path (`checkStatusBulk`), thread-safe on `Dispatchers.IO`.
  - `LivenessRepository.tick()` refactored from a sequential for-each to a
    batched for-each using `chunked(batchSize)`, with progressive `_streams`
    emissions after every batch so the UI reflects results incrementally.
  - New `refreshResolvesInBulkBatches` JVM test verifies chunk size, invocation
    count, and URL ordering for the bulk path.

- **Liveness cache for instant cold-start display** (`LivenessCache` / `JsonFileLivenessCache`)
  — the last known live-status result set is now persisted to
  `liveness_cache.json` in app-internal storage. On the next app open the
  cached rows are loaded synchronously before the network tick starts, so the My
  List shows stale-but-immediate data instead of a blank loading state.
  - `LiveStream` marked `@Serializable`; `LivenessCache` interface and
    `JsonFileLivenessCache` (kotlinx.serialization JSON) added to `:shared`.
  - `LivenessRepository.preload()` loads the cache on the IO dispatcher and
    emits it into `_streams` only when the list is still empty.
  - `preload()` is called at the top of `refresh()` for apps that skip the
    explicit warm-up step, and from `TukiWatchApp` on first composition.
  - `refreshSavesToCache` and `preloadLoadsFromCacheImmediately` JVM tests added.

- **Foreground media playback service with notification controls** (`PlaybackService`)
  — when *Background Playback* is toggled on in Settings the player now binds a
  foreground `Service` that holds a `PARTIAL_WAKE_LOCK` and posts a persistent
  media notification with **Play / Pause / Stop** actions.
  - Manifest permissions added: `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_MEDIA_PLAYBACK`,
    `POST_NOTIFICATIONS`, `WAKE_LOCK`.
  - `PlaybackService` manages the wake lock lifecycle and notification channel
    (`tukiwatch_playback`) with a `MediaStyle` controller wired to the active
    `ExoPlayer` session.
  - `StreamViewModel` starts and stops `PlaybackService` in response to player
    state and the `backgroundPlayback` DataStore preference.
  - `PlayerScreen` starts the service on composition when the preference is
    enabled, and stops it on `DisposableEffect` cleanup.

- **Scroll-position preservation across player back-navigation** — returning
  from the full-screen player to the Home or My List screen no longer resets the
  list to the top.
  - `LazyListState` for both `HomeScreen` and `LibraryScreen` is now hoisted into
    `AppContent` / `MainActivity` and threaded down as a parameter, so it
    survives recomposition triggered by back-stack changes.

- **Streamlink bumped to 8.6.3** — the Chaquopy pip dependency is updated from
  `8.6.2` to `8.6.3`, picking up upstream plugin fixes and reliability
  improvements. The parity test suite and all documentation references updated
  to match.

### Changed

- `LivenessRepository.tick()` now emits a progressive `_streams` update after
  each resolved batch rather than only at the end of the full tick, so the UI
  reflects partial results as they arrive.
- `LivenessRepository` constructor gains two new optional parameters:
  `cache: LivenessCache?` (default `null`) and `batchSize: Int` (default `3`).
  Existing call-sites are unaffected.
- `StreamlinkLivenessSource` constructor gains an optional `maxWorkers: Int`
  parameter (default `3`) forwarded to the Python bulk entrypoint.
- Saving an empty favorites list now also writes an empty list to the cache
  (clears stale data) instead of doing nothing.
- `AGENTS.md` toolchain pin updated to Streamlink 8.6.3.

### Fixed

- `oneFailingUrlDoesNotAbortTheTick` test correctly handles per-item error
  isolation now that the default `statusBulk` delegates through the per-URL
  `status()` guard wrapper rather than a bare sequential map, ensuring a
  `SocketTimeoutException` on one URL produces `status=error` for that item
  without affecting other URLs in the same batch.



### Added

- Floating capsule bottom navigation bar — detached rounded pill with animated
  selection pill, raised Add circle, haptic ticks, and accessibility `selectable(role = Tab)`.
- Full-bleed fullscreen and modern picture-in-picture — Media3 ExoPlayer surface
  goes edge-to-edge, no header in fullscreen, PiP window matches stream aspect ratio.
- GitHub issue templates (bug report, feature request, regression report) with
  app-specific guidance; "Report a problem" in Settings now lands on the bug
  template. Security issues route to email per the README.

### Fixed

- Right-side gap appearing across all screens on cutout / gesture-nav devices.
  The custom `FloatingBottomBar` did not consume horizontal system-bar/cutout
  insets, so `Scaffold` forwarded them into `innerPadding` which stacked on top
  of each screen's own horizontal padding. Fixed by consuming the horizontal
  insets on the bar's outer box.
- Persistent right-side gap after exiting fullscreen. `exitFullscreen()` set
  `layoutInDisplayCutoutMode = DEFAULT` on the window, a window-level constraint
  that forces the system to reserve the cutout strip and clip content out of it
  — a hard constraint `consumeWindowInsets` cannot undo. Restored
  `SHORT_EDGES` on exit and at app startup so the edge-to-edge content draws
  under the cutout in portrait, matching the transparent status/nav bars.

The entries below describe the retired Expo client and FastAPI backend. Paths
such as `app/src/`, `api/`, and the EAS workflows refer to the old layout and no
longer exist in the current Kotlin-only repository.

## [1.1.4] - 2026-09-08

### Added

- Global connectivity via @react-native-community/netinfo, shared
  isNetworkError classifier, OfflineBanner/OfflineEmpty with retry
- Dual Android artifacts: withAbiFilter config plugin + app.config.js
  ANDROID_ABI overlay, production-arm64/universal EAS profiles,
  release workflow builds/publishes both APKs, arch-aware updater
  (expo-device) and website fallback link
- Theme tokens split into DarkColors/LightColors (ThemeColors type);
  accent deepened for light-mode contrast, functional danger/warning/
  onPrimary tokens shared across modes
- ThemeProvider with system/light/dark mode, AsyncStorage persistence,
  live OS-scheme switching; all 16 Palette consumers migrated to
  useTheme + memoized makeStyles; shared settings styles now a hook                                                
 - Added selectApkSha256 function mirroring URL logic.                                                                                 
 - Created apkVerifier.ts implementing download, SHA‑256 verification, and safe install, with a cast for FileSystem.cacheDirectory.    

### Changed
- Settings System tab gains an Appearance selector; status bar follows
  mode; app.json userInterfaceStyle automatic
- UpdateManifest now includes required apkSha256 and optional apkSha256Arm64 fields. 
   - Updated SettingsSupporterSystemTabs:                                                                                                
   - Imported new services (checkForUpdate, selectApkUrl, selectApkSha256, verifyAndOpenApk).                                          
   - Added Spacing and ThemeColors imports.                                                                                            
   - Integrated verification flow: fetch manifest, resolve SHA‑256, alert on missing/hash mismatch, and invoke verifier. 
   
### Fixed
- Discovery: 15s timeout, typed errors, retry states, footer fix,
  auto-refresh pauses offline; banners on Home/Library/Add/Player


## [1.1.3] — 2026-09-06

### Added

- Supporter tier integration backed by Polar: license key validation, short-lived
  Bearer session management in Redis, and automated webhook lifecycle sync.
- Rate-limiting differentiation: free tier is IP-based while supporters receive
  higher rate limits identified by hashed session tokens.
- Runtime backend switching via QR code / deep link (`tukiwatch://connect`) —
  point a published build at any self-hosted backend without a rebuild.

### Changed

- Decoupled hardcoded backend, update manifest, and discovery URLs from source
  code for open-source safety; URLs are now injected via build-time environment
  variables (`EXPO_PUBLIC_*`).
- Added defensive offline and unconfigured-server guards across stream engine
  and discovery services.
- App migrated to Expo SDK 56 / React Native 0.85 / React 19 (Expo plugin
  config).
- API authentication (API key middleware) removed — the backend is
  intentionally unauthenticated and rate-limited; self-hosters protect it at
  the network level.
- Connect URIs accept a plain backend URL; legacy `key=` parameters are
  tolerated and ignored.
- Docs restructured into per-area READMEs (`app/`, `api/`) and a self-hosting
  guide; the root README now follows the repo's documented template.

## [1.1.2] — 2026-09-05

### Fixed

- Discovery screen failed with "failed to fetch streams: 404" — the
  discovery API fallback URL pointed at the TwitchTracker website instead of
  the `live-steams-api` wrapper. Default is now
  `https://live-steams-api.vercel.app` (build-time
  `EXPO_PUBLIC_TWITCH_TRACKER_URL` still overrides it).

## [1.1.1] — 2026-09-05

### Added

- Discovery screen — browse live Twitch streams (via TwitchTracker) with
  language filters, pull-to-refresh, and one-tap add to the library.
- Settings split into Profile / Connection / System tabs, with in-app update
  checking and runtime backend switching.
- Hosted backend (`https://streaming.snowballons.com`) is now the app's
  default server; Redis-backed shared rate limiting on the hosted API.

### Changed

- Biome CI and strict TypeScript clean across the app: typed navigation
  params, no explicit `any`, dead code removed.
- Lemon Squeezy remnants removed from the backend; supporter-tier rate-limit
  scaffolding kept for the upcoming Polar integration.
- README screenshots presented as labeled thumbnails.

### Fixed

- SVG transform crash in DiscoveryScreen; duplicate `useEffect` blocks in
  HomeScreen; preview-button navigation carrying proper stream data.

## [1.0.5] — 2026-08-18

### Added

- First automated Android APK release pipeline (EAS Build + GitHub Release +
  `version.json` bump).

### Changed

- Onboarding flow and custom splash screen polished for the release.
- Backend error handling improved for browser-dependent platforms (structured
  `error_details`).

## [1.0.1] — 2026-05-14

### Changed

- Backend hardening: expanded test coverage and robustness fixes.

## [1.0.0] — 2026-02-11

### Added

- Initial public release of the TukiWatch mobile app and FastAPI backend.
  Track favorite streams, check live status, and watch in-app.

[Unreleased]: https://github.com/snowballons/tukiwatch/compare/v1.2.7...HEAD
[1.2.7]: https://github.com/snowballons/tukiwatch/compare/v1.2.6...v1.2.7
[1.2.6]: https://github.com/snowballons/tukiwatch/compare/v1.2.5...v1.2.6
[1.2.5]: https://github.com/snowballons/tukiwatch/compare/v1.2.4...v1.2.5
[1.2.4]: https://github.com/snowballons/tukiwatch/compare/v1.2.3...v1.2.4
[1.2.3]: https://github.com/snowballons/tukiwatch/compare/v1.2.2...v1.2.3
[1.2.2]: https://github.com/snowballons/tukiwatch/compare/v1.2.0...v1.2.2
[1.2.0]: https://github.com/snowballons/tukiwatch/compare/v1.1.8...v1.2.0
[1.1.8]: https://github.com/snowballons/tukiwatch/compare/v1.1.4...v1.1.8
[1.1.4]: https://github.com/snowballons/tukiwatch/compare/v1.1.3...v1.1.4
[1.1.3]: https://github.com/snowballons/tukiwatch/compare/v1.1.2...v1.1.3
[1.1.2]: https://github.com/snowballons/tukiwatch/compare/v1.1.1...v1.1.2
[1.1.1]: https://github.com/snowballons/tukiwatch/compare/v1.0.6...v1.1.1
[1.0.5]: https://github.com/snowballons/tukiwatch/releases/tag/v1.0.5
[1.0.1]: https://github.com/snowballons/tukiwatch/releases/tag/v1.0.1
[1.0.0]: https://github.com/snowballons/tukiwatch/releases/tag/1.0.0
