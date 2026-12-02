---
name: gortex-tukiwatch-ui-1-dirs-prefs
description: "Work in the tukiwatch/ui +1 dirs · Prefs area — 61 symbols across 5 files (88% cohesion)"
---

# tukiwatch/ui +1 dirs · Prefs

61 symbols | 5 files | 88% cohesion

## When to Use

Use this skill when working on files in:
- `app/shared/src/commonMain/kotlin/com/snowballons/tukiwatch/prefs/PrefsRepository.kt`
- `app/ui/src/commonMain/kotlin/com/snowballons/tukiwatch/ui/Haptics.kt`
- `app/ui/src/commonMain/kotlin/com/snowballons/tukiwatch/ui/HomeScreen.kt`
- `app/ui/src/commonMain/kotlin/com/snowballons/tukiwatch/ui/LibraryScreen.kt`
- `app/ui/src/commonMain/kotlin/com/snowballons/tukiwatch/ui/SettingsScreen.kt`

## Key Files

| File | Symbols |
|------|---------|
| `app/shared/src/commonMain/kotlin/com/snowballons/tukiwatch/prefs/PrefsRepository.kt` | Prefs, component10, component18, component1, component8, ... |
| `app/ui/src/commonMain/kotlin/com/snowballons/tukiwatch/ui/Haptics.kt` | hapticFeedbackType, NoopHaptics, rememberHaptics, performHapticFeedback |
| `app/ui/src/commonMain/kotlin/com/snowballons/tukiwatch/ui/HomeScreen.kt` | onLayoutChange, modifier, layout, nextHomeLayout, listState, ... |
| `app/ui/src/commonMain/kotlin/com/snowballons/tukiwatch/ui/LibraryScreen.kt` | onStreamClick, loading, showOffline, onDeleteFavorite, listState, ... |
| `app/ui/src/commonMain/kotlin/com/snowballons/tukiwatch/ui/SettingsScreen.kt` | prefs |

## Entry Points

- `app/ui/src/commonMain/kotlin/com/snowballons/tukiwatch/ui/HomeScreen.kt::HomeScreen`
- `app/ui/src/commonMain/kotlin/com/snowballons/tukiwatch/ui/LibraryScreen.kt::LibraryScreen`

## Connected Communities

- **tukiwatch/ui +1 dirs · PlayerHeader** (1 cross-edges)

## How to Explore

```
analyze(operation:"communities", id:"community-40")
explore(operation:"context", task:"understand tukiwatch/ui +1 dirs · Prefs", format:"gcx")
relations(operation:"usages", target:{symbol:"app/ui/src/commonMain/kotlin/com/snowballons/tukiwatch/ui/HomeScreen.kt::HomeScreen"}, format:"gcx")
```

_`format: "gcx"` returns the [GCX1 compact wire format](../../docs/wire-format.md) — round-trippable, ~27% fewer tokens than JSON. Drop it for JSON output; agents using `@gortex/wire` or the Go `github.com/gortexhq/gcx-go` package decode either._
