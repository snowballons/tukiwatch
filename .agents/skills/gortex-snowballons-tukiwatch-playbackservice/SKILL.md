---
name: gortex-snowballons-tukiwatch-playbackservice
description: "Work in the snowballons/tukiwatch · PlaybackService area — 24 symbols across 2 files (86% cohesion)"
---

# snowballons/tukiwatch · PlaybackService

24 symbols | 2 files | 86% cohesion

## When to Use

Use this skill when working on files in:
- `app/androidApp/src/main/kotlin/com/snowballons/tukiwatch/PlaybackService.kt`
- `app/androidApp/src/main/kotlin/com/snowballons/tukiwatch/TukiWatchApp.kt`

## Key Files

| File | Symbols |
|------|---------|
| `app/androidApp/src/main/kotlin/com/snowballons/tukiwatch/PlaybackService.kt` | intent, CHANNEL_ID, isPlaying, EXTRA_STREAM_TITLE, PlaybackService, ... |
| `app/androidApp/src/main/kotlin/com/snowballons/tukiwatch/TukiWatchApp.kt` | TukiWatchApp |

## Entry Points

- `app/androidApp/src/main/kotlin/com/snowballons/tukiwatch/PlaybackService.kt::PlaybackService.onStartCommand`

## Connected Communities

- **snowballons/tukiwatch · stop** (1 cross-edges)

## How to Explore

```
analyze(operation:"communities", id:"community-6")
explore(operation:"context", task:"understand snowballons/tukiwatch · PlaybackService", format:"gcx")
relations(operation:"usages", target:{symbol:"app/androidApp/src/main/kotlin/com/snowballons/tukiwatch/PlaybackService.kt::PlaybackService.onStartCommand"}, format:"gcx")
```

_`format: "gcx"` returns the [GCX1 compact wire format](../../docs/wire-format.md) — round-trippable, ~27% fewer tokens than JSON. Drop it for JSON output; agents using `@gortex/wire` or the Go `github.com/gortexhq/gcx-go` package decode either._
