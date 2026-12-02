---
name: gortex-tukiwatch-liveness-3-dirs
description: "Work in the tukiwatch/liveness +3 dirs area — 41 symbols across 5 files (87% cohesion)"
---

# tukiwatch/liveness +3 dirs

41 symbols | 5 files | 87% cohesion

## When to Use

Use this skill when working on files in:
- `app/androidApp/src/main/kotlin/com/snowballons/tukiwatch/AndroidConnectivity.kt`
- `app/shared/src/commonMain/kotlin/com/snowballons/tukiwatch/db/FavoritesRepository.kt`
- `app/shared/src/commonMain/kotlin/com/snowballons/tukiwatch/liveness/LivenessCache.kt`
- `app/shared/src/commonMain/kotlin/com/snowballons/tukiwatch/liveness/LivenessRepository.kt`
- `app/shared/src/jvmTest/kotlin/com/snowballons/tukiwatch/LivenessRepositoryTest.kt`

## Key Files

| File | Symbols |
|------|---------|
| `app/androidApp/src/main/kotlin/com/snowballons/tukiwatch/AndroidConnectivity.kt` | AndroidDeviceConnectivity |
| `app/shared/src/commonMain/kotlin/com/snowballons/tukiwatch/db/FavoritesRepository.kt` | removeFavorite, originalUrl, streamerName, id, addFavorite |
| `app/shared/src/commonMain/kotlin/com/snowballons/tukiwatch/liveness/LivenessCache.kt` | save, load, MemoryLivenessCache, streams |
| `app/shared/src/commonMain/kotlin/com/snowballons/tukiwatch/liveness/LivenessRepository.kt` | DeviceConnectivity, LivenessSource, intervalMs, autoRefreshLoop, LivenessRepository, ... |
| `app/shared/src/jvmTest/kotlin/com/snowballons/tukiwatch/LivenessRepositoryTest.kt` | offline, refreshIsDroppedWhileOneIsInFlight, statusShapedPluginFailureIsNotDegraded, emptyFavoritesClearsStreams, blankStatusFallsBackToError, ... |

## Entry Points

- `app/shared/src/jvmTest/kotlin/com/snowballons/tukiwatch/LivenessRepositoryTest.kt::LivenessRepositoryTest.tickEnrichesFavoritesAndStampsOnce`
- `app/shared/src/jvmTest/kotlin/com/snowballons/tukiwatch/LivenessRepositoryTest.kt::LivenessRepositoryTest.oneFailingUrlDoesNotAbortTheTick`
- `app/shared/src/jvmTest/kotlin/com/snowballons/tukiwatch/LivenessRepositoryTest.kt::LivenessRepositoryTest.refreshProgressivelyUpdatesStreams`
- `app/shared/src/jvmTest/kotlin/com/snowballons/tukiwatch/LivenessRepositoryTest.kt::LivenessRepositoryTest.refreshResolvesInBulkBatches`
- `app/shared/src/jvmTest/kotlin/com/snowballons/tukiwatch/LivenessRepositoryTest.kt::LivenessRepositoryTest.refreshIsDroppedWhileOneIsInFlight`

## Connected Communities

- **snowballons/tukiwatch +4 dirs** (2 cross-edges)
- **tukiwatch/liveness · enrich** (1 cross-edges)

## How to Explore

```
analyze(operation:"communities", id:"community-38")
explore(operation:"context", task:"understand tukiwatch/liveness +3 dirs", format:"gcx")
relations(operation:"usages", target:{symbol:"app/shared/src/jvmTest/kotlin/com/snowballons/tukiwatch/LivenessRepositoryTest.kt::LivenessRepositoryTest.tickEnrichesFavoritesAndStampsOnce"}, format:"gcx")
```

_`format: "gcx"` returns the [GCX1 compact wire format](../../docs/wire-format.md) — round-trippable, ~27% fewer tokens than JSON. Drop it for JSON output; agents using `@gortex/wire` or the Go `github.com/gortexhq/gcx-go` package decode either._
