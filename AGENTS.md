# Agent Instructions

This repository is the TukiWatch Android app: Kotlin Multiplatform + Compose,
with an on-device Python 3.11 / Streamlink engine bundled through Chaquopy.
There is **no backend service**.

## Repository layout

- `app/androidApp/` — Android host: Compose activity, Chaquopy bridge, Media3
  player, SAF pickers, and `stream_engine.py`.
- `app/shared/` — headless core: engine contract, SQLDelight favourites, JSON
  backup, DataStore preferences, liveness, network-error classification. Keep
  this module free of Compose.
- `app/ui/` — shared Compose screens and plain state controllers.
- `app/desktopApp/` — JVM development harness; not shipped.
- `web/` — static landing/legal site; not part of the Android build.
- `assets/` — README screenshots and brand assets.

## Quality gates

Run the relevant checks from `app/` before finishing a change:

```bash
cd app

# Shared data/engine and UI state
./gradlew :shared:jvmTest :ui:jvmTest

# Android host tests
./gradlew :shared:testAndroidHostTest

# Android build
./gradlew :androidApp:assembleDebug
```

Desktop harness tests:

```bash
# Compose UI tests need a display; use xvfb on headless machines
xvfb-run -a ./gradlew :desktopApp:test
```

Python engine parity, when changing `stream_engine.py` (Python 3.11 +
streamlink 8.6.3):

```bash
python3.11 -m pytest androidApp/src/test/python/test_stream_engine.py
```

The Gradle build defaults to `python3.11`; if it lives elsewhere, pass
`-Pchaquopy.buildPython=/path/to/python3.11` to the Gradle build.

## Constraints

- Do not add a backend, server component, or cloud dependency.
- Do not add JavaScript/Node tooling to the Android app.
- Do not bundle API secrets in the APK.
- Keep `:shared` headless and platform-agnostic where practical.
- Do not commit `local.properties`, keystores, `.env` files, or build output.

## Session completion

When ending a work session, make sure all changes are committed and pushed:

```bash
git add -A
git commit -m "..."
git push
```

<!-- gortex:communities:start -->
## Community Skills

| Area | Description | Explore |
|------|-------------|---------|
| Ui State 2 Dirs | 82 symbols | `analyze(operation:"communities", id:"community-3")` |
| Snowballons Tukiwatch 5 Dirs | 79 symbols | `analyze(operation:"communities", id:"community-52")` |
| Tukiwatch Ui Settingsscreen | 75 symbols | `analyze(operation:"communities", id:"community-42")` |
| 2 Dirs Resolve Details | 65 symbols | `analyze(operation:"communities", id:"community-53")` |
| Snowballons Tukiwatch 4 Dirs | 64 symbols | `analyze(operation:"communities", id:"community-23")` |
| Tukiwatch Ui 1 Dirs Prefs | 61 symbols | `analyze(operation:"communities", id:"community-40")` |
| Snowballons Tukiwatch 6 Dirs | 56 symbols | `analyze(operation:"communities", id:"community-7")` |
| Snowballons Tukiwatch 3 Dirs Fullplayerscreen | 44 symbols | `analyze(operation:"communities", id:"community-51")` |
| 2 Dirs Extract Category From Json | 44 symbols | `analyze(operation:"communities", id:"community-54")` |
| Tukiwatch Ui Addscreen | 42 symbols | `analyze(operation:"communities", id:"community-45")` |
| Tukiwatch Liveness 3 Dirs | 41 symbols | `analyze(operation:"communities", id:"community-38")` |
| Snowballons Tukiwatch 3 Dirs Engineresult | 40 symbols | `analyze(operation:"communities", id:"community-35")` |
| Snowballons Tukiwatch 3 Dirs Parse | 38 symbols | `analyze(operation:"communities", id:"community-30")` |
| Snowballons Tukiwatch 1 Dirs Subprocessstreamengine | 37 symbols | `analyze(operation:"communities", id:"community-36")` |
| Tukiwatch Ui Tukipalette | 30 symbols | `analyze(operation:"communities", id:"community-50")` |
| Tukiwatch Liveness 2 Dirs | 29 symbols | `analyze(operation:"communities", id:"community-31")` |
| Tukiwatch Ui 1 Dirs Playerheader | 27 symbols | `analyze(operation:"communities", id:"community-46")` |
| Snowballons Tukiwatch Playbackservice | 24 symbols | `analyze(operation:"communities", id:"community-6")` |
| Snowballons Tukiwatch 2 Dirs Addfavorite | 23 symbols | `analyze(operation:"communities", id:"community-49")` |
| Snowballons Tukiwatch 2 Dirs Importfrom | 22 symbols | `analyze(operation:"communities", id:"community-47")` |

<!-- gortex:communities:end -->
