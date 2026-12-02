---
name: gortex-tukiwatch-ui-addscreen
description: "Work in the tukiwatch/ui · AddScreen area — 42 symbols across 4 files (89% cohesion)"
---

# tukiwatch/ui · AddScreen

42 symbols | 4 files | 89% cohesion

## When to Use

Use this skill when working on files in:
- `app/ui/src/commonMain/kotlin/com/snowballons/tukiwatch/ui/AddScreen.kt`
- `app/ui/src/commonMain/kotlin/com/snowballons/tukiwatch/ui/StreamCard.kt`
- `app/ui/src/commonMain/kotlin/com/snowballons/tukiwatch/ui/StreamComponents.kt`
- `app/ui/src/commonMain/kotlin/com/snowballons/tukiwatch/ui/theme/PlatformColors.kt`

## Key Files

| File | Symbols |
|------|---------|
| `app/ui/src/commonMain/kotlin/com/snowballons/tukiwatch/ui/AddScreen.kt` | AddScreen, onSelect, statusMessage, resolving, PlatformPickerModal, ... |
| `app/ui/src/commonMain/kotlin/com/snowballons/tukiwatch/ui/StreamCard.kt` | modifier, StreamCard, trailing, StreamRowCard, compact, ... |
| `app/ui/src/commonMain/kotlin/com/snowballons/tukiwatch/ui/StreamComponents.kt` | showThumbnailUrl, showStreamId, modifier, StatusPill, modifier, ... |
| `app/ui/src/commonMain/kotlin/com/snowballons/tukiwatch/ui/theme/PlatformColors.kt` | platform, platformColor, PlatformColors |

## Entry Points

- `app/ui/src/commonMain/kotlin/com/snowballons/tukiwatch/ui/AddScreen.kt::AddScreen`
- `app/ui/src/commonMain/kotlin/com/snowballons/tukiwatch/ui/StreamCard.kt::StreamCard`
- `app/ui/src/commonMain/kotlin/com/snowballons/tukiwatch/ui/AddScreen.kt::PlatformPickerModal`
- `app/ui/src/commonMain/kotlin/com/snowballons/tukiwatch/ui/StreamCard.kt::StreamRowCard`
- `app/ui/src/commonMain/kotlin/com/snowballons/tukiwatch/ui/StreamComponents.kt::StreamMetadataCard`

## Connected Communities

- **snowballons/tukiwatch +3 dirs · FullPlayerScreen** (1 cross-edges)

## How to Explore

```
analyze(operation:"communities", id:"community-45")
explore(operation:"context", task:"understand tukiwatch/ui · AddScreen", format:"gcx")
relations(operation:"usages", target:{symbol:"app/ui/src/commonMain/kotlin/com/snowballons/tukiwatch/ui/AddScreen.kt::AddScreen"}, format:"gcx")
```

_`format: "gcx"` returns the [GCX1 compact wire format](../../docs/wire-format.md) — round-trippable, ~27% fewer tokens than JSON. Drop it for JSON output; agents using `@gortex/wire` or the Go `github.com/gortexhq/gcx-go` package decode either._
