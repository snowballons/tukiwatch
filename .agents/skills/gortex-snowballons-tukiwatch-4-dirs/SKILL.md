---
name: gortex-snowballons-tukiwatch-4-dirs
description: "Work in the snowballons/tukiwatch +4 dirs area — 64 symbols across 9 files (83% cohesion)"
---

# snowballons/tukiwatch +4 dirs

64 symbols | 9 files | 83% cohesion

## When to Use

Use this skill when working on files in:
- `app/androidApp/src/main/kotlin/com/snowballons/tukiwatch/LibraryViewModel.kt`
- `app/desktopApp/src/main/kotlin/com/snowballons/tukiwatch/DesktopApp.kt`
- `app/desktopApp/src/main/kotlin/com/snowballons/tukiwatch/DesktopHarness.kt`
- `app/desktopApp/src/main/kotlin/com/snowballons/tukiwatch/main.kt`
- `app/desktopApp/src/test/kotlin/com/snowballons/tukiwatch/DesktopHarnessTest.kt`
- `app/desktopApp/src/test/kotlin/com/snowballons/tukiwatch/TestFixtures.kt`
- `app/shared/src/commonMain/kotlin/com/snowballons/tukiwatch/db/FavoritesRepository.kt`
- `app/shared/src/jvmTest/kotlin/com/snowballons/tukiwatch/FavoritesPersistenceTest.kt`
- `app/shared/src/jvmTest/kotlin/com/snowballons/tukiwatch/LivenessRepositoryTest.kt`

## Key Files

| File | Symbols |
|------|---------|
| `app/androidApp/src/main/kotlin/com/snowballons/tukiwatch/LibraryViewModel.kt` | refresh |
| `app/desktopApp/src/main/kotlin/com/snowballons/tukiwatch/DesktopApp.kt` | MyListPane, modifier, result, ResolveCard, label, ... |
| `app/desktopApp/src/main/kotlin/com/snowballons/tukiwatch/DesktopHarness.kt` | deriveName, resolveUrl, target, resolveOnce, target, ... |
| `app/desktopApp/src/main/kotlin/com/snowballons/tukiwatch/main.kt` | main |
| `app/desktopApp/src/test/kotlin/com/snowballons/tukiwatch/DesktopHarnessTest.kt` | favoriteBeforeResolveUsesTheFieldUrlAndDerivesAName, DesktopHarnessTest, resolvePublishesMetadataAndQualities, resolveSurfacesStructuredErrorDetails, initialUrlMembershipIsLoadedForTheButtonLabel, ... |
| `app/desktopApp/src/test/kotlin/com/snowballons/tukiwatch/TestFixtures.kt` | FakeEngine, favorites, version, engine, newHarness |
| `app/shared/src/commonMain/kotlin/com/snowballons/tukiwatch/db/FavoritesRepository.kt` | originalUrl, isFavorite, FavoritesRepository, getFavorites |
| `app/shared/src/jvmTest/kotlin/com/snowballons/tukiwatch/FavoritesPersistenceTest.kt` | fileBackedDriverReopensWithoutRecreatingTheTable, duplicateUrlIsRejectedAndKeepsTheFirstRow, uniqueIndexRejectsDuplicatesEvenWhenTheGuardIsBypassed, removeFavoriteIgnoresUnknownId, repo, ... |
| `app/shared/src/jvmTest/kotlin/com/snowballons/tukiwatch/LivenessRepositoryTest.kt` | tearDown |

## Entry Points

- `app/desktopApp/src/main/kotlin/com/snowballons/tukiwatch/DesktopApp.kt::MyListPane`
- `app/desktopApp/src/test/kotlin/com/snowballons/tukiwatch/DesktopHarnessTest.kt::DesktopHarnessTest.resolvePublishesMetadataAndQualities`
- `app/shared/src/jvmTest/kotlin/com/snowballons/tukiwatch/FavoritesPersistenceTest.kt::FavoritesPersistenceTest.fileBackedDriverReopensWithoutRecreatingTheTable`
- `app/shared/src/jvmTest/kotlin/com/snowballons/tukiwatch/FavoritesPersistenceTest.kt::FavoritesPersistenceTest.addThenListPreservesInsertOrderAndIds`
- `app/desktopApp/src/main/kotlin/com/snowballons/tukiwatch/DesktopApp.kt::ResolveCard`

## Connected Communities

- **snowballons/tukiwatch +2 dirs · addFavorite** (2 cross-edges)
- **tukiwatch/liveness +3 dirs** (2 cross-edges)
- **snowballons/tukiwatch +2 dirs · importFrom** (1 cross-edges)

## How to Explore

```
analyze(operation:"communities", id:"community-23")
explore(operation:"context", task:"understand snowballons/tukiwatch +4 dirs", format:"gcx")
relations(operation:"usages", target:{symbol:"app/desktopApp/src/main/kotlin/com/snowballons/tukiwatch/DesktopApp.kt::MyListPane"}, format:"gcx")
```

_`format: "gcx"` returns the [GCX1 compact wire format](../../docs/wire-format.md) — round-trippable, ~27% fewer tokens than JSON. Drop it for JSON output; agents using `@gortex/wire` or the Go `github.com/gortexhq/gcx-go` package decode either._
