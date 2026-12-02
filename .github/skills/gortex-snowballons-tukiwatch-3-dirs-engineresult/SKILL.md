---
name: gortex-snowballons-tukiwatch-3-dirs-engineresult
description: "Work in the snowballons/tukiwatch +3 dirs · EngineResult area — 40 symbols across 4 files (79% cohesion)"
---

# snowballons/tukiwatch +3 dirs · EngineResult

40 symbols | 4 files | 79% cohesion

## When to Use

Use this skill when working on files in:
- `app/desktopApp/src/main/kotlin/com/snowballons/tukiwatch/DesktopApp.kt`
- `app/shared/src/commonMain/kotlin/com/snowballons/tukiwatch/StreamEngine.kt`
- `app/shared/src/commonTest/kotlin/com/snowballons/tukiwatch/StreamEngineContractTest.kt`
- `app/ui/src/jvmTest/kotlin/com/snowballons/tukiwatch/ui/state/StreamControllerTest.kt`

## Key Files

| File | Symbols |
|------|---------|
| `app/desktopApp/src/main/kotlin/com/snowballons/tukiwatch/DesktopApp.kt` | harness, round1, result, TimingsCard |
| `app/shared/src/commonMain/kotlin/com/snowballons/tukiwatch/StreamEngine.kt` | component17, component3, component14, component4, component5, ... |
| `app/shared/src/commonTest/kotlin/com/snowballons/tukiwatch/StreamEngineContractTest.kt` | decodeNetworkErrorClass_fromPluginErrorPayload, decodePythonUnexpectedErrorPayload_carriesErrorDetails, engineResult_error_roundTrip_preserves_error_details, engineResult_roundTrip_preserves_metadata_and_error_details, decodePythonResolvePayload_mapsSnakeCaseFields, ... |
| `app/ui/src/jvmTest/kotlin/com/snowballons/tukiwatch/ui/state/StreamControllerTest.kt` | optionsJson, url, optionsJson, resolveDetails, wanted, ... |

## Entry Points

- `app/shared/src/commonTest/kotlin/com/snowballons/tukiwatch/StreamEngineContractTest.kt::StreamEngineContractTest.engineResult_roundTrip_preserves_metadata_and_error_details`
- `app/shared/src/commonTest/kotlin/com/snowballons/tukiwatch/StreamEngineContractTest.kt::StreamEngineContractTest.decodePythonResolvePayload_mapsSnakeCaseFields`

## How to Explore

```
analyze(operation:"communities", id:"community-35")
explore(operation:"context", task:"understand snowballons/tukiwatch +3 dirs · EngineResult", format:"gcx")
relations(operation:"usages", target:{symbol:"app/shared/src/commonTest/kotlin/com/snowballons/tukiwatch/StreamEngineContractTest.kt::StreamEngineContractTest.engineResult_roundTrip_preserves_metadata_and_error_details"}, format:"gcx")
```

_`format: "gcx"` returns the [GCX1 compact wire format](../../docs/wire-format.md) — round-trippable, ~27% fewer tokens than JSON. Drop it for JSON output; agents using `@gortex/wire` or the Go `github.com/gortexhq/gcx-go` package decode either._
