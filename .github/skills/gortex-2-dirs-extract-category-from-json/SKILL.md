---
name: gortex-2-dirs-extract-category-from-json
description: "Work in the . +2 dirs · extract_category_from_json area — 44 symbols across 3 files (91% cohesion)"
---

# . +2 dirs · extract_category_from_json

44 symbols | 3 files | 91% cohesion

## When to Use

Use this skill when working on files in:
- ``
- `app/androidApp/src/main/python/stream_engine.py`
- `app/androidApp/src/test/python/test_stream_engine.py`

## Key Files

| File | Symbols |
|------|---------|
| `` | upper, strip, startswith, lstrip, replace, ... |
| `app/androidApp/src/main/python/stream_engine.py` | parse_url_metadata, text, get_stream_types_from_streams, extract_category_keywords, url_type, ... |
| `app/androidApp/src/test/python/test_stream_engine.py` | test_tiktok_channel_live, test_kick_channel, test_string_form_failure, test_twitch_falls_back_to_title, test_youtube_video, ... |

## Connected Communities

- **. +2 dirs · resolve_details** (8 cross-edges)

## How to Explore

```
analyze(operation:"communities", id:"community-54")
explore(operation:"context", task:"understand . +2 dirs · extract_category_from_json", format:"gcx")
```

_`format: "gcx"` returns the [GCX1 compact wire format](../../docs/wire-format.md) — round-trippable, ~27% fewer tokens than JSON. Drop it for JSON output; agents using `@gortex/wire` or the Go `github.com/gortexhq/gcx-go` package decode either._
