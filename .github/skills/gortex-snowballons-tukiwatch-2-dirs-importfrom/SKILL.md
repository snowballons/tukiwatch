---
name: gortex-snowballons-tukiwatch-2-dirs-importfrom
description: "Work in the snowballons/tukiwatch +2 dirs · importFrom area — 22 symbols across 3 files (77% cohesion)"
---

# snowballons/tukiwatch +2 dirs · importFrom

22 symbols | 3 files | 77% cohesion

## When to Use

Use this skill when working on files in:
- `app/androidApp/src/main/kotlin/com/snowballons/tukiwatch/LibraryViewModel.kt`
- `app/shared/src/commonMain/kotlin/com/snowballons/tukiwatch/db/FavoritesRepository.kt`
- `app/ui/src/commonMain/kotlin/com/snowballons/tukiwatch/ui/state/LibraryController.kt`

## Key Files

| File | Symbols |
|------|---------|
| `app/androidApp/src/main/kotlin/com/snowballons/tukiwatch/LibraryViewModel.kt` | uri, text, importFrom, exportTo, read, ... |
| `app/shared/src/commonMain/kotlin/com/snowballons/tukiwatch/db/FavoritesRepository.kt` | items, ImportOutcome, component2, copy, importAll, ... |
| `app/ui/src/commonMain/kotlin/com/snowballons/tukiwatch/ui/state/LibraryController.kt` | read, importFrom, BackupIo, io, exportTo, ... |

## Connected Communities

- **snowballons/tukiwatch +3 dirs · parse** (2 cross-edges)
- **snowballons/tukiwatch +2 dirs · addFavorite** (1 cross-edges)
- **snowballons/tukiwatch +4 dirs** (1 cross-edges)
- **tukiwatch/liveness +3 dirs** (1 cross-edges)

## How to Explore

```
analyze(operation:"communities", id:"community-47")
explore(operation:"context", task:"understand snowballons/tukiwatch +2 dirs · importFrom", format:"gcx")
```

_`format: "gcx"` returns the [GCX1 compact wire format](../../docs/wire-format.md) — round-trippable, ~27% fewer tokens than JSON. Drop it for JSON output; agents using `@gortex/wire` or the Go `github.com/gortexhq/gcx-go` package decode either._
