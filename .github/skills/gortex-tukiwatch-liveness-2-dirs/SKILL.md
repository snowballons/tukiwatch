---
name: gortex-tukiwatch-liveness-2-dirs
description: "Work in the tukiwatch/liveness +2 dirs area — 29 symbols across 4 files (84% cohesion)"
---

# tukiwatch/liveness +2 dirs

29 symbols | 4 files | 84% cohesion

## When to Use

Use this skill when working on files in:
- `app/shared/src/androidMain/kotlin/com/snowballons/tukiwatch/liveness/JsonFileLivenessCache.kt`
- `app/shared/src/commonMain/kotlin/com/snowballons/tukiwatch/liveness/LivenessCache.kt`
- `app/shared/src/commonMain/kotlin/com/snowballons/tukiwatch/liveness/LivenessRepository.kt`
- `app/ui/src/commonMain/kotlin/com/snowballons/tukiwatch/ui/StreamComponents.kt`

## Key Files

| File | Symbols |
|------|---------|
| `app/shared/src/androidMain/kotlin/com/snowballons/tukiwatch/liveness/JsonFileLivenessCache.kt` | load, JsonFileLivenessCache, save, streams |
| `app/shared/src/commonMain/kotlin/com/snowballons/tukiwatch/liveness/LivenessCache.kt` | LivenessCache, load, streams, save |
| `app/shared/src/commonMain/kotlin/com/snowballons/tukiwatch/liveness/LivenessRepository.kt` | component14, component6, component9, component5, component4, ... |
| `app/ui/src/commonMain/kotlin/com/snowballons/tukiwatch/ui/StreamComponents.kt` | row, modifier, trailing, FavoriteRow, onClick |

## Entry Points

- `app/ui/src/commonMain/kotlin/com/snowballons/tukiwatch/ui/StreamComponents.kt::FavoriteRow`

## How to Explore

```
analyze(operation:"communities", id:"community-31")
explore(operation:"context", task:"understand tukiwatch/liveness +2 dirs", format:"gcx")
relations(operation:"usages", target:{symbol:"app/ui/src/commonMain/kotlin/com/snowballons/tukiwatch/ui/StreamComponents.kt::FavoriteRow"}, format:"gcx")
```

_`format: "gcx"` returns the [GCX1 compact wire format](../../docs/wire-format.md) — round-trippable, ~27% fewer tokens than JSON. Drop it for JSON output; agents using `@gortex/wire` or the Go `github.com/gortexhq/gcx-go` package decode either._
