# Architecture — Streambert for Android

Short map of how the pieces fit (Stage 0 stub; grows per stage).

## Folders

```
/ (repo root)
├── src/                  upstream React frontend (shared with desktop)
├── index.js, preload.js  upstream Electron main process (reference only
│                         on Android — its jobs move to the shell/bridge)
├── android/              Kotlin shell (added Stage 1)
│   └── app/src/main/     MainActivity, WebView setup, bridge, proxy,
│                         ad-block hooks, assets (frontend + rules)
├── assets (in android/)  built frontend dist, adblock hosts.json,
│                         source rules JSON — data only, no remote code
├── docs/                 architecture, decisions, inventories, status
└── .github/workflows/    build.yml, emulator.yml, release.yml (CI does
                          ALL builds, tests, APK artifacts, releases)
```

## How the shell loads the frontend

1. CI runs `npm ci && npx vite build` → `dist/` is copied into
   `android/app/src/main/assets/frontend/`.
2. `MainActivity` (single Activity) loads
   `https://appassets.androidplatform.net/index.html` through
   `WebViewAssetLoader` — fixed https origin, **no `file://`, no
   localhost server** for the UI.
3. WebView settings: JS on, DOM storage on, no file access from URLs,
   remote debugging only in debug builds, `configChanges` handles
   rotation without Activity recreation or page reload.

## The bridge

- `window.AndroidBridge` — versioned native API (Kotlin
  `@JavascriptInterface`): storage, version/platform, external links,
  share, clipboard, haptics, network status.
- A JS-side `platform` module detects Android vs Electron and keeps the
  frontend building for desktop; `window.electron` is satisfied on
  Android by a shim that maps each upstream call to the bridge or marks
  it not-applicable (full mapping: `docs/UPSTREAM_INVENTORY.md`).

## Proxy (Stage 3)

Loopback-only HTTP proxy on 127.0.0.1, random port, per-session token in
the URL path. Injects Referer/Origin/User-Agent/Cookie, supports Range,
rewrites HLS playlists so segments/keys also pass through, rejects
missing/wrong tokens, runs as a foreground/bound service while a player
is open, stops when idle. External players play
`http://127.0.0.1:<port>/s/<token>/…` URLs.

## Ad blocker (Stage 4)

Three layers: (1) `shouldInterceptRequest` host/path blocking from
`assets/adblock/hosts.json` (fast hash-set + suffix match, 204 empty
responses); (2) popup/redirect layer — `window.open`, `onCreateWindow`,
`shouldOverrideUrlLoading`, `intent://`/`market:// blocks; (3) cosmetic
CSS/JS injected from the rules file. Lists are versioned + SHA-256
checksummed in-repo; app fetches updates, verifies checksum, falls back
to bundled copy. Data only — never remote code.

## TV mode / D-pad (Stage 5)

Landscape (or manual TV-mode override) switches the frontend to the
desktop layout live — no reload. Upstream's existing gamepad stack is
kept; `@noriginmedia/norigin-spatial-navigation` (MIT) is added only
where D-pad fails. Manifest declares leanback not-required,
touchscreen not-required, TV banner — APK installs on Android TV.

## CI

- `build.yml` — on push/PR: JDK + Android SDK, frontend build, Gradle
  unit tests, debug APK artifact `streambert-debug-<sha>.apk`.
- `emulator.yml` — KVM emulator smoke test (launch, no-crash, rotation,
  screenshots, logcat); honest fallback to Robolectric if KVM missing.
- `release.yml` — tag-triggered signed release (Stage 7), never
  deletes/overwrites tags or releases.
