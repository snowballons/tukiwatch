---
name: gortex-tukiwatch-ui-tukipalette
description: "Work in the tukiwatch/ui · TukiPalette area — 30 symbols across 3 files (98% cohesion)"
---

# tukiwatch/ui · TukiPalette

30 symbols | 3 files | 98% cohesion

## When to Use

Use this skill when working on files in:
- `app/ui/src/commonMain/kotlin/com/snowballons/tukiwatch/ui/TukiWatchTheme.kt`
- `app/ui/src/commonMain/kotlin/com/snowballons/tukiwatch/ui/theme/Palettes.kt`
- `app/ui/src/commonMain/kotlin/com/snowballons/tukiwatch/ui/theme/TukiPalette.kt`

## Key Files

| File | Symbols |
|------|---------|
| `app/ui/src/commonMain/kotlin/com/snowballons/tukiwatch/ui/TukiWatchTheme.kt` | hapticsEnabled, toColorScheme, content, palette, TukiWatchTheme |
| `app/ui/src/commonMain/kotlin/com/snowballons/tukiwatch/ui/theme/Palettes.kt` | key, systemDark, tukiPaletteFor |
| `app/ui/src/commonMain/kotlin/com/snowballons/tukiwatch/ui/theme/TukiPalette.kt` | component12, copy, component5, component9, component14, ... |

## How to Explore

```
analyze(operation:"communities", id:"community-50")
explore(operation:"context", task:"understand tukiwatch/ui · TukiPalette", format:"gcx")
```

_`format: "gcx"` returns the [GCX1 compact wire format](../../docs/wire-format.md) — round-trippable, ~27% fewer tokens than JSON. Drop it for JSON output; agents using `@gortex/wire` or the Go `github.com/gortexhq/gcx-go` package decode either._
