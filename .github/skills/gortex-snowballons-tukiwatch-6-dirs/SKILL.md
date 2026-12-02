---
name: gortex-snowballons-tukiwatch-6-dirs
description: "Work in the snowballons/tukiwatch +6 dirs area — 56 symbols across 7 files (82% cohesion)"
---

# snowballons/tukiwatch +6 dirs

56 symbols | 7 files | 82% cohesion

## When to Use

Use this skill when working on files in:
- `app/androidApp/src/main/kotlin/com/snowballons/tukiwatch/StreamEngineAndroidApp.kt`
- `app/desktopApp/src/test/kotlin/com/snowballons/tukiwatch/TestFixtures.kt`
- `app/shared/src/commonMain/kotlin/com/snowballons/tukiwatch/StreamEngine.kt`
- `app/shared/src/commonTest/kotlin/com/snowballons/tukiwatch/StreamEngineContractTest.kt`
- `app/shared/src/jvmTest/kotlin/com/snowballons/tukiwatch/LivenessRepositoryTest.kt`
- `app/ui/src/commonMain/kotlin/com/snowballons/tukiwatch/ui/StreamComponents.kt`
- `app/ui/src/jvmTest/kotlin/com/snowballons/tukiwatch/ui/state/StreamControllerTest.kt`

## Key Files

| File | Symbols |
|------|---------|
| `app/androidApp/src/main/kotlin/com/snowballons/tukiwatch/StreamEngineAndroidApp.kt` | attr, ChaquopyStreamEngine, checkStatus, args, version, ... |
| `app/desktopApp/src/test/kotlin/com/snowballons/tukiwatch/TestFixtures.kt` | optionsJson, url, checkStatus |
| `app/shared/src/commonMain/kotlin/com/snowballons/tukiwatch/StreamEngine.kt` | component4, component8, component6, component5, component2, ... |
| `app/shared/src/commonTest/kotlin/com/snowballons/tukiwatch/StreamEngineContractTest.kt` | streamStatus_roundTrip_preserves_liveness |
| `app/shared/src/jvmTest/kotlin/com/snowballons/tukiwatch/LivenessRepositoryTest.kt` | urls, statusBulk |
| `app/ui/src/commonMain/kotlin/com/snowballons/tukiwatch/ui/StreamComponents.kt` | details, modifier, elapsedMs, StreamErrorCard |
| `app/ui/src/jvmTest/kotlin/com/snowballons/tukiwatch/ui/state/StreamControllerTest.kt` | url, checkStatus, optionsJson |

## Entry Points

- `app/ui/src/commonMain/kotlin/com/snowballons/tukiwatch/ui/StreamComponents.kt::StreamErrorCard`

## How to Explore

```
analyze(operation:"communities", id:"community-7")
explore(operation:"context", task:"understand snowballons/tukiwatch +6 dirs", format:"gcx")
relations(operation:"usages", target:{symbol:"app/ui/src/commonMain/kotlin/com/snowballons/tukiwatch/ui/StreamComponents.kt::StreamErrorCard"}, format:"gcx")
```

_`format: "gcx"` returns the [GCX1 compact wire format](../../docs/wire-format.md) — round-trippable, ~27% fewer tokens than JSON. Drop it for JSON output; agents using `@gortex/wire` or the Go `github.com/gortexhq/gcx-go` package decode either._
