---
name: gortex-snowballons-tukiwatch-5-dirs
description: "Work in the snowballons/tukiwatch +5 dirs area — 79 symbols across 6 files (92% cohesion)"
---

# snowballons/tukiwatch +5 dirs

79 symbols | 6 files | 92% cohesion

## When to Use

Use this skill when working on files in:
- `app/androidApp/src/main/kotlin/com/snowballons/tukiwatch/StreamViewModel.kt`
- `app/desktopApp/src/test/kotlin/com/snowballons/tukiwatch/TestFixtures.kt`
- `app/shared/src/commonMain/kotlin/com/snowballons/tukiwatch/StreamEngine.kt`
- `app/shared/src/commonTest/kotlin/com/snowballons/tukiwatch/StreamEngineContractTest.kt`
- `app/ui/src/commonMain/kotlin/com/snowballons/tukiwatch/ui/state/StreamController.kt`
- `app/ui/src/jvmTest/kotlin/com/snowballons/tukiwatch/ui/state/StreamControllerTest.kt`

## Key Files

| File | Symbols |
|------|---------|
| `app/androidApp/src/main/kotlin/com/snowballons/tukiwatch/StreamViewModel.kt` | error, toPlayerFailure, onPlayerError |
| `app/desktopApp/src/test/kotlin/com/snowballons/tukiwatch/TestFixtures.kt` | onlineResult |
| `app/shared/src/commonMain/kotlin/com/snowballons/tukiwatch/StreamEngine.kt` | component1, component1, copy, component6, component2, ... |
| `app/shared/src/commonTest/kotlin/com/snowballons/tukiwatch/StreamEngineContractTest.kt` | directPlayable_filters_non_direct |
| `app/ui/src/commonMain/kotlin/com/snowballons/tukiwatch/ui/state/StreamController.kt` | preferredStream, CODEC_UNSUPPORTED, play, kind, description, ... |
| `app/ui/src/jvmTest/kotlin/com/snowballons/tukiwatch/ui/state/StreamControllerTest.kt` | now, FakeEngine, seekToLiveEdge, codecFailureWithoutAlternativeReportsThePlayerError, items, ... |

## Entry Points

- `app/ui/src/jvmTest/kotlin/com/snowballons/tukiwatch/ui/state/StreamControllerTest.kt::StreamControllerTest.behindLiveWindowSeeksThenReResolvesAfterRetries`

## Connected Communities

- **snowballons/tukiwatch +3 dirs · FullPlayerScreen** (3 cross-edges)

## How to Explore

```
analyze(operation:"communities", id:"community-52")
explore(operation:"context", task:"understand snowballons/tukiwatch +5 dirs", format:"gcx")
relations(operation:"usages", target:{symbol:"app/ui/src/jvmTest/kotlin/com/snowballons/tukiwatch/ui/state/StreamControllerTest.kt::StreamControllerTest.behindLiveWindowSeeksThenReResolvesAfterRetries"}, format:"gcx")
```

_`format: "gcx"` returns the [GCX1 compact wire format](../../docs/wire-format.md) — round-trippable, ~27% fewer tokens than JSON. Drop it for JSON output; agents using `@gortex/wire` or the Go `github.com/gortexhq/gcx-go` package decode either._
