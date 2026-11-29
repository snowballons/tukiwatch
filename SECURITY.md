# Security Policy

TukiWatch is an on-device Android app. It has no backend, no account system and
no analytics, so the attack surface is the APK itself: the embedded Python
engine, the intents it accepts, and the files it reads and writes.

## Supported versions

| Version | Supported |
|---|---|
| 1.2.x | Yes |
| 1.1.x and earlier | No — please update first |

Only the latest GitHub release is patched. There are no security backports to
older tags, and no long-term-support branch.

## Reporting a vulnerability

**Email `tukiwatch@snowballons.com`.** Do not open a public issue, and do not
include exploit details in a pull request or discussion — the repository has
secret scanning and push protection enabled, but nothing stops a public issue
from being indexed.

If GitHub private vulnerability reporting is enabled on this repository, you can
use **Security → Report a vulnerability** instead; the same address receives it.

A useful report includes:

- The app version (Settings → About) and `versionCode`.
- Android version and device model, plus whether the build is from GitHub
  Releases, F-Droid, or a local build.
- Reproduction steps, and the exact URL or file that triggers the issue.
- The crash log or `adb logcat` excerpt, if there is one.
- Impact as you understand it.

Please give a reasonable window to ship a fix before publishing. There is no
bug bounty; this is a small project and reports are handled on a best-effort
basis, usually within a few days.

## In scope

- **Stream URL handling** — share-sheet text (`ACTION_SEND`), `tukiwatch://`
  deep links, and intercepted `https://` hosts in `MainActivity`, including
  URL parsing and the values handed to Streamlink.
- **The Chaquopy bridge and `stream_engine.py`** — JSON in and out, argument
  handling, and anything that lets a crafted URL or playlist escape the
  intended request flow.
- **Backup import** — the JSON favourites backup (`FavoritesBackup`) is
  attacker-controlled input if a user is persuaded to import a file.
- **Local storage** — SQLDelight favourites, DataStore preferences, the
  liveness cache, and the optional user-supplied Twitch Helix credentials.
  Secrets must never be logged or bundled in the APK.
- **Exported components** — `MainActivity` is exported by necessity (launcher,
  share target, deep links); the playback service is not.

## Out of scope

- Vulnerabilities in **Streamlink**, Python, ExoPlayer/Media3 or any platform
  the app talks to. Report those upstream; we will pick up the fix through a
  dependency bump.
- **Terms-of-service or DRM** questions about third-party streaming platforms.
  The app resolves publicly reachable stream URLs with the user's own network
  connection; it does not bypass paywalls, authentication or DRM.
- Anything requiring a **rooted device**, a modified APK, or physical access.
- Missing hardening with no demonstrated impact (for example, the absence of
  certificate pinning for third-party stream CDNs, whose hostnames and keys are
  not ours to pin).
- Denial of service against third-party platforms, or testing that sends
  unusual traffic to them.

## What the app does with your data

- Favourites, settings and the liveness cache stay in app-internal storage.
  There is no sync and no server to sync to.
- Stream resolution and playback connect directly to the platform you added and
  its CDN. Nothing is proxied through a TukiWatch service, because none exists.
- No API secrets ship in the APK. The optional Twitch client ID/token are
  entered by the user and stored locally, and only used for the requests the
  user triggers.
