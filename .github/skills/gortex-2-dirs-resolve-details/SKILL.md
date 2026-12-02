---
name: gortex-2-dirs-resolve-details
description: "Work in the . +2 dirs · resolve_details area — 65 symbols across 4 files (87% cohesion)"
---

# . +2 dirs · resolve_details

65 symbols | 4 files | 87% cohesion

## When to Use

Use this skill when working on files in:
- ``
- `app/androidApp/src/main/python/stream_engine.py`
- `app/androidApp/src/test/python/test_stream_engine.py`
- `external-call::dep:streamlink.Streamlink`

## Key Files

| File | Symbols |
|------|---------|
| `` | keys, append, get, update, lower, ... |
| `app/androidApp/src/main/python/stream_engine.py` | author_fallback, options_json, session, stream, wanted, ... |
| `app/androidApp/src/test/python/test_stream_engine.py` | test_check_status_uses_caller_options, fake_get_session, monkeypatch, opts, test_kick_text_color, ... |
| `external-call::dep:streamlink.Streamlink` | streamlink.Streamlink |

## Connected Communities

- **. +2 dirs · extract_category_from_json** (4 cross-edges)
- **. +2 dirs · classify_error** (2 cross-edges)
- **androidApp/src · extract_platform_from_url** (2 cross-edges)
- **androidApp/src · is_network_error** (2 cross-edges)
- **androidApp/src · extract_viewer_count** (1 cross-edges)

## How to Explore

```
analyze(operation:"communities", id:"community-53")
explore(operation:"context", task:"understand . +2 dirs · resolve_details", format:"gcx")
```

_`format: "gcx"` returns the [GCX1 compact wire format](../../docs/wire-format.md) — round-trippable, ~27% fewer tokens than JSON. Drop it for JSON output; agents using `@gortex/wire` or the Go `github.com/gortexhq/gcx-go` package decode either._
