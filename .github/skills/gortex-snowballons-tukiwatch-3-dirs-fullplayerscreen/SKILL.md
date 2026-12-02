---
name: gortex-snowballons-tukiwatch-3-dirs-fullplayerscreen
description: "Work in the snowballons/tukiwatch +3 dirs · FullPlayerScreen area — 44 symbols across 5 files (83% cohesion)"
---

# snowballons/tukiwatch +3 dirs · FullPlayerScreen

44 symbols | 5 files | 83% cohesion

## When to Use

Use this skill when working on files in:
- `app/androidApp/src/main/kotlin/com/snowballons/tukiwatch/PlayerScreen.kt`
- `app/androidApp/src/main/kotlin/com/snowballons/tukiwatch/StreamViewModel.kt`
- `app/ui/src/commonMain/kotlin/com/snowballons/tukiwatch/ui/StreamUtils.kt`
- `app/ui/src/commonMain/kotlin/com/snowballons/tukiwatch/ui/state/StreamController.kt`
- `app/ui/src/jvmTest/kotlin/com/snowballons/tukiwatch/ui/StreamUtilsTest.kt`

## Key Files

| File | Symbols |
|------|---------|
| `app/androidApp/src/main/kotlin/com/snowballons/tukiwatch/PlayerScreen.kt` | isFavorite, enterFullscreen, onOpenQuality, onExpand, minimized, ... |
| `app/androidApp/src/main/kotlin/com/snowballons/tukiwatch/StreamViewModel.kt` | StreamViewModel, onPauseBackground, onCleared, onResumeForeground |
| `app/ui/src/commonMain/kotlin/com/snowballons/tukiwatch/ui/StreamUtils.kt` | detectPlatform, url, url, StreamUtils, deriveStreamerName |
| `app/ui/src/commonMain/kotlin/com/snowballons/tukiwatch/ui/state/StreamController.kt` | pause, orderedQualities, onPauseBackground |
| `app/ui/src/jvmTest/kotlin/com/snowballons/tukiwatch/ui/StreamUtilsTest.kt` | derivesTikTokHandleWithLivePath, derivesTwitchChannel, StreamUtilsTest, derivesYouTubeHandle, detectsPlatforms, ... |

## Entry Points

- `app/androidApp/src/main/kotlin/com/snowballons/tukiwatch/PlayerScreen.kt::FullPlayerScreen`
- `app/androidApp/src/main/kotlin/com/snowballons/tukiwatch/PlayerScreen.kt::StreamInfoContent`

## Connected Communities

- **snowballons/tukiwatch +5 dirs** (1 cross-edges)
- **snowballons/tukiwatch · stop** (1 cross-edges)
- **snowballons/tukiwatch · MainActivity** (1 cross-edges)
- **snowballons/tukiwatch +1 dirs · SubprocessStreamEngine** (1 cross-edges)
- **snowballons/tukiwatch · playStream** (1 cross-edges)
- **snowballons/tukiwatch +3 dirs · parse** (1 cross-edges)

## How to Explore

```
analyze(operation:"communities", id:"community-51")
explore(operation:"context", task:"understand snowballons/tukiwatch +3 dirs · FullPlayerScreen", format:"gcx")
relations(operation:"usages", target:{symbol:"app/androidApp/src/main/kotlin/com/snowballons/tukiwatch/PlayerScreen.kt::FullPlayerScreen"}, format:"gcx")
```

_`format: "gcx"` returns the [GCX1 compact wire format](../../docs/wire-format.md) — round-trippable, ~27% fewer tokens than JSON. Drop it for JSON output; agents using `@gortex/wire` or the Go `github.com/gortexhq/gcx-go` package decode either._
