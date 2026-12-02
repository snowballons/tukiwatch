---
name: gortex-ui-state-2-dirs
description: "Work in the ui/state +2 dirs area — 82 symbols across 4 files (85% cohesion)"
---

# ui/state +2 dirs

82 symbols | 4 files | 85% cohesion

## When to Use

Use this skill when working on files in:
- `app/androidApp/src/main/kotlin/com/snowballons/tukiwatch/MainActivity.kt`
- `app/shared/src/commonMain/kotlin/com/snowballons/tukiwatch/prefs/PrefsRepository.kt`
- `app/ui/src/commonMain/kotlin/com/snowballons/tukiwatch/ui/state/LibraryController.kt`
- `app/ui/src/commonMain/kotlin/com/snowballons/tukiwatch/ui/state/StreamController.kt`

## Key Files

| File | Symbols |
|------|---------|
| `app/androidApp/src/main/kotlin/com/snowballons/tukiwatch/MainActivity.kt` | onClick, tab, HOME, SETTINGS, FloatingBottomBar, ... |
| `app/shared/src/commonMain/kotlin/com/snowballons/tukiwatch/prefs/PrefsRepository.kt` | setAutoCheckFavorites, accessToken, PrefsRepository, completed, enabled, ... |
| `app/ui/src/commonMain/kotlin/com/snowballons/tukiwatch/ui/state/LibraryController.kt` | clearMessage |
| `app/ui/src/commonMain/kotlin/com/snowballons/tukiwatch/ui/state/StreamController.kt` | clearCache |

## Entry Points

- `app/androidApp/src/main/kotlin/com/snowballons/tukiwatch/MainActivity.kt::AppContent`
- `app/androidApp/src/main/kotlin/com/snowballons/tukiwatch/MainActivity.kt::FloatingBottomBar`
- `app/androidApp/src/main/kotlin/com/snowballons/tukiwatch/MainActivity.kt::RowScope.FloatingTabItem`

## Connected Communities

- **snowballons/tukiwatch +2 dirs · addFavorite** (3 cross-edges)
- **snowballons/tukiwatch +4 dirs** (3 cross-edges)
- **snowballons/tukiwatch +5 dirs** (3 cross-edges)
- **snowballons/tukiwatch · stop** (2 cross-edges)
- **tukiwatch/ui +1 dirs · Prefs** (2 cross-edges)
- **snowballons/tukiwatch +1 dirs · onCurrentUrlChanged** (1 cross-edges)
- **snowballons/tukiwatch +6 dirs** (1 cross-edges)
- **snowballons/tukiwatch +3 dirs · parse** (1 cross-edges)
- **tukiwatch/liveness +3 dirs** (1 cross-edges)

## How to Explore

```
analyze(operation:"communities", id:"community-3")
explore(operation:"context", task:"understand ui/state +2 dirs", format:"gcx")
relations(operation:"usages", target:{symbol:"app/androidApp/src/main/kotlin/com/snowballons/tukiwatch/MainActivity.kt::AppContent"}, format:"gcx")
```

_`format: "gcx"` returns the [GCX1 compact wire format](../../docs/wire-format.md) — round-trippable, ~27% fewer tokens than JSON. Drop it for JSON output; agents using `@gortex/wire` or the Go `github.com/gortexhq/gcx-go` package decode either._
