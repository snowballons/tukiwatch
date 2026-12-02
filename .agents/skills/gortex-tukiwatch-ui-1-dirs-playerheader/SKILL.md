---
name: gortex-tukiwatch-ui-1-dirs-playerheader
description: "Work in the tukiwatch/ui +1 dirs · PlayerHeader area — 27 symbols across 5 files (86% cohesion)"
---

# tukiwatch/ui +1 dirs · PlayerHeader

27 symbols | 5 files | 86% cohesion

## When to Use

Use this skill when working on files in:
- `app/androidApp/src/main/kotlin/com/snowballons/tukiwatch/MainActivity.kt`
- `app/androidApp/src/main/kotlin/com/snowballons/tukiwatch/PlayerScreen.kt`
- `app/ui/src/commonMain/kotlin/com/snowballons/tukiwatch/ui/HomeScreen.kt`
- `app/ui/src/commonMain/kotlin/com/snowballons/tukiwatch/ui/LegalScreens.kt`
- `app/ui/src/commonMain/kotlin/com/snowballons/tukiwatch/ui/TukiIcons.kt`

## Key Files

| File | Symbols |
|------|---------|
| `app/androidApp/src/main/kotlin/com/snowballons/tukiwatch/MainActivity.kt` | FloatingAddItem, selected, onClick |
| `app/androidApp/src/main/kotlin/com/snowballons/tukiwatch/PlayerScreen.kt` | modifier, contentColor, infoHasError, onToggleInfo, showInfo, ... |
| `app/ui/src/commonMain/kotlin/com/snowballons/tukiwatch/ui/HomeScreen.kt` | homeLayoutIcon, layout |
| `app/ui/src/commonMain/kotlin/com/snowballons/tukiwatch/ui/LegalScreens.kt` | onBack, TermsOfServiceScreen, onBack, modifier, modifier, ... |
| `app/ui/src/commonMain/kotlin/com/snowballons/tukiwatch/ui/TukiIcons.kt` | TukiIcons |

## Entry Points

- `app/androidApp/src/main/kotlin/com/snowballons/tukiwatch/MainActivity.kt::RowScope.FloatingAddItem`
- `app/ui/src/commonMain/kotlin/com/snowballons/tukiwatch/ui/LegalScreens.kt::PrivacyPolicyScreen`
- `app/ui/src/commonMain/kotlin/com/snowballons/tukiwatch/ui/LegalScreens.kt::TermsOfServiceScreen`

## How to Explore

```
analyze(operation:"communities", id:"community-46")
explore(operation:"context", task:"understand tukiwatch/ui +1 dirs · PlayerHeader", format:"gcx")
relations(operation:"usages", target:{symbol:"app/androidApp/src/main/kotlin/com/snowballons/tukiwatch/MainActivity.kt::RowScope.FloatingAddItem"}, format:"gcx")
```

_`format: "gcx"` returns the [GCX1 compact wire format](../../docs/wire-format.md) — round-trippable, ~27% fewer tokens than JSON. Drop it for JSON output; agents using `@gortex/wire` or the Go `github.com/gortexhq/gcx-go` package decode either._
