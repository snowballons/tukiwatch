---
name: gortex-snowballons-tukiwatch-2-dirs-addfavorite
description: "Work in the snowballons/tukiwatch +2 dirs · addFavorite area — 23 symbols across 4 files (79% cohesion)"
---

# snowballons/tukiwatch +2 dirs · addFavorite

23 symbols | 4 files | 79% cohesion

## When to Use

Use this skill when working on files in:
- `app/androidApp/src/main/kotlin/com/snowballons/tukiwatch/LibraryPanel.kt`
- `app/androidApp/src/main/kotlin/com/snowballons/tukiwatch/LibraryViewModel.kt`
- `app/shared/src/commonMain/kotlin/com/snowballons/tukiwatch/db/FavoritesRepository.kt`
- `app/ui/src/commonMain/kotlin/com/snowballons/tukiwatch/ui/state/LibraryController.kt`

## Key Files

| File | Symbols |
|------|---------|
| `app/androidApp/src/main/kotlin/com/snowballons/tukiwatch/LibraryPanel.kt` | modifier, vm, LibraryPanel |
| `app/androidApp/src/main/kotlin/com/snowballons/tukiwatch/LibraryViewModel.kt` | LibraryViewModel, removeFavorite, url, addFavorite, toggleFavorite, ... |
| `app/shared/src/commonMain/kotlin/com/snowballons/tukiwatch/db/FavoritesRepository.kt` | idForUrl, originalUrl |
| `app/ui/src/commonMain/kotlin/com/snowballons/tukiwatch/ui/state/LibraryController.kt` | removeFavorite, toggleFavorite, url, addFavorite, LibraryController, ... |

## Entry Points

- `app/androidApp/src/main/kotlin/com/snowballons/tukiwatch/LibraryPanel.kt::LibraryPanel`

## Connected Communities

- **snowballons/tukiwatch +3 dirs · FullPlayerScreen** (1 cross-edges)
- **snowballons/tukiwatch +4 dirs** (1 cross-edges)

## How to Explore

```
analyze(operation:"communities", id:"community-49")
explore(operation:"context", task:"understand snowballons/tukiwatch +2 dirs · addFavorite", format:"gcx")
relations(operation:"usages", target:{symbol:"app/androidApp/src/main/kotlin/com/snowballons/tukiwatch/LibraryPanel.kt::LibraryPanel"}, format:"gcx")
```

_`format: "gcx"` returns the [GCX1 compact wire format](../../docs/wire-format.md) — round-trippable, ~27% fewer tokens than JSON. Drop it for JSON output; agents using `@gortex/wire` or the Go `github.com/gortexhq/gcx-go` package decode either._
