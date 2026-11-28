# Streambert for Android

Android port of [Streambert](https://github.com/truelockmc/streambert)
(desktop, Electron + React 18 + Vite, GPL-3.0).

**Status: in development — Stage 0 (preflight + repo setup) complete.**

## What it is

- Thin native Kotlin shell (single Activity, WebView,
  `androidx.webkit` WebViewAssetLoader, JS bridge) around the shared
  upstream React/Vite frontend — built from the same source as desktop.
- Playback is handed to the player you already have (VLC, MX Player,
  mpv-android) via Android intents, through a loopback header proxy.
- Rotate to landscape → full desktop-style UI with D-pad/gamepad
  navigation (TV feature).
- Built-in ad blocker (hosts, popups, redirects, cosmetic filters).

Not in this app (for now): downloads, anime sources, accounts,
analytics, tracking. Everything stays on your device.

## Repository layout

- `src/`, `index.js`, `vite.config.js`, … — upstream frontend (unchanged
  base, see `docs/UPSTREAM_INVENTORY.md`)
- `android/` — the Kotlin shell (added from Stage 1)
- `docs/` — ARCHITECTURE, DECISIONS, UPSTREAM_INVENTORY, later status
  and test docs
- `.github/workflows/` — CI: build, emulator smoke tests, release

## Building

CI builds everything (GitHub Actions). Locally: `npm ci && npx vite
build` for the frontend; Gradle lives under `android/` (see docs).

## Credits & license

Based on Streambert by the upstream authors —
https://github.com/truelockmc/streambert — GPL-3.0 (see `LICENSE` and
`NOTICE`).

Disclaimer: this app does not host any content.
