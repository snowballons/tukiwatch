---
name: gortex-snowballons-tukiwatch-3-dirs-parse
description: "Work in the snowballons/tukiwatch +3 dirs · parse area — 38 symbols across 4 files (88% cohesion)"
---

# snowballons/tukiwatch +3 dirs · parse

38 symbols | 4 files | 88% cohesion

## When to Use

Use this skill when working on files in:
- `app/androidApp/src/main/kotlin/com/snowballons/tukiwatch/PlatformLauncher.kt`
- `app/shared/src/commonMain/kotlin/com/snowballons/tukiwatch/db/FavoritesBackup.kt`
- `app/shared/src/commonMain/kotlin/com/snowballons/tukiwatch/model/Favorite.kt`
- `app/shared/src/jvmTest/kotlin/com/snowballons/tukiwatch/FavoritesPersistenceTest.kt`

## Key Files

| File | Symbols |
|------|---------|
| `app/androidApp/src/main/kotlin/com/snowballons/tukiwatch/PlatformLauncher.kt` | platform, openInOfficialApp, platform, context, constructNativeUrl, ... |
| `app/shared/src/commonMain/kotlin/com/snowballons/tukiwatch/db/FavoritesBackup.kt` | serialize, favorites, exportedAt, component2, parse, ... |
| `app/shared/src/commonMain/kotlin/com/snowballons/tukiwatch/model/Favorite.kt` | component2, component3, Favorite, copy, component1 |
| `app/shared/src/jvmTest/kotlin/com/snowballons/tukiwatch/FavoritesPersistenceTest.kt` | parseAcceptsBareArrayShape, exportEmitsSnakeCaseV1Envelope, parseRejectsPayloadWithoutFavoritesArray, exportRoundTripsThroughParse, parseSkipsBlankMalformedAndNullEntries |

## How to Explore

```
analyze(operation:"communities", id:"community-30")
explore(operation:"context", task:"understand snowballons/tukiwatch +3 dirs · parse", format:"gcx")
```

_`format: "gcx"` returns the [GCX1 compact wire format](../../docs/wire-format.md) — round-trippable, ~27% fewer tokens than JSON. Drop it for JSON output; agents using `@gortex/wire` or the Go `github.com/gortexhq/gcx-go` package decode either._
