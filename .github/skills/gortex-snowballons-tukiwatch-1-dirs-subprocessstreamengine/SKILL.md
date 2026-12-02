---
name: gortex-snowballons-tukiwatch-1-dirs-subprocessstreamengine
description: "Work in the snowballons/tukiwatch +1 dirs · SubprocessStreamEngine area — 37 symbols across 3 files (91% cohesion)"
---

# snowballons/tukiwatch +1 dirs · SubprocessStreamEngine

37 symbols | 3 files | 91% cohesion

## When to Use

Use this skill when working on files in:
- `app/androidApp/src/main/kotlin/com/snowballons/tukiwatch/PlaybackService.kt`
- `app/androidApp/src/main/kotlin/com/snowballons/tukiwatch/TukiWatchApp.kt`
- `app/shared/src/jvmMain/kotlin/com/snowballons/tukiwatch/StreamEngineJvm.kt`

## Key Files

| File | Symbols |
|------|---------|
| `app/androidApp/src/main/kotlin/com/snowballons/tukiwatch/PlaybackService.kt` | start, streamerName, streamTitle, context |
| `app/androidApp/src/main/kotlin/com/snowballons/tukiwatch/TukiWatchApp.kt` | onCreate |
| `app/shared/src/jvmMain/kotlin/com/snowballons/tukiwatch/StreamEngineJvm.kt` | attr, url, args, checkStatus, url, ... |

## Entry Points

- `app/shared/src/jvmMain/kotlin/com/snowballons/tukiwatch/StreamEngineJvm.kt::SubprocessStreamEngine.discoverPython`

## Connected Communities

- **tukiwatch/liveness +3 dirs** (1 cross-edges)

## How to Explore

```
analyze(operation:"communities", id:"community-36")
explore(operation:"context", task:"understand snowballons/tukiwatch +1 dirs · SubprocessStreamEngine", format:"gcx")
relations(operation:"usages", target:{symbol:"app/shared/src/jvmMain/kotlin/com/snowballons/tukiwatch/StreamEngineJvm.kt::SubprocessStreamEngine.discoverPython"}, format:"gcx")
```

_`format: "gcx"` returns the [GCX1 compact wire format](../../docs/wire-format.md) — round-trippable, ~27% fewer tokens than JSON. Drop it for JSON output; agents using `@gortex/wire` or the Go `github.com/gortexhq/gcx-go` package decode either._
