---
name: gortex-tukiwatch-ui-settingsscreen
description: "Work in the tukiwatch/ui · SettingsScreen area — 75 symbols across 2 files (95% cohesion)"
---

# tukiwatch/ui · SettingsScreen

75 symbols | 2 files | 95% cohesion

## When to Use

Use this skill when working on files in:
- `app/ui/src/commonMain/kotlin/com/snowballons/tukiwatch/ui/SettingsScreen.kt`
- `app/ui/src/commonMain/kotlin/com/snowballons/tukiwatch/ui/theme/TukiShapes.kt`

## Key Files

| File | Symbols |
|------|---------|
| `app/ui/src/commonMain/kotlin/com/snowballons/tukiwatch/ui/SettingsScreen.kt` | subtitle, options, onReportProblem, onHapticsChange, onOpenPrivacyPolicy, ... |
| `app/ui/src/commonMain/kotlin/com/snowballons/tukiwatch/ui/theme/TukiShapes.kt` | TukiShapes |

## Entry Points

- `app/ui/src/commonMain/kotlin/com/snowballons/tukiwatch/ui/SettingsScreen.kt::Segmented`

## How to Explore

```
analyze(operation:"communities", id:"community-42")
explore(operation:"context", task:"understand tukiwatch/ui · SettingsScreen", format:"gcx")
relations(operation:"usages", target:{symbol:"app/ui/src/commonMain/kotlin/com/snowballons/tukiwatch/ui/SettingsScreen.kt::Segmented"}, format:"gcx")
```

_`format: "gcx"` returns the [GCX1 compact wire format](../../docs/wire-format.md) — round-trippable, ~27% fewer tokens than JSON. Drop it for JSON output; agents using `@gortex/wire` or the Go `github.com/gortexhq/gcx-go` package decode either._
