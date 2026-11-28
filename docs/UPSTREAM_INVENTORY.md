# Upstream Inventory — truelockmc/streambert 2.7.0 @ 7855b6f

Compiled Stage 0 (2026-11-28) from a full-history clone (346 commits,
`git describe` = `2.7.0-3-g7855b6f`, tag `2.7.0` = `270d5fa`).
Purpose: every feature, source, and Electron/IPC call the React code
makes, with its planned Android replacement (acceptance A0.3).

## 1. Identity

- name `streambert`, version `2.7.0`, license `GPL-3.0`, 7 runtime
  dependencies (see `package.json`).
- Stack upstream: Electron + React 18 + Vite; entry `index.js`
  (Electron main), `preload.js` + `popout-preload.js`, `src/` renderer.

## 2. Feature list (2.6.0 → 2.7.0 + baseline)

| Feature | Notes / commit |
|---|---|
| Search, trending, discover, movie/TV details, seasons/episodes | baseline |
| Watchlist, favourites, history / continue-watching | baseline |
| Settings, themes, language (8 locales: en,de,es,fr,it,zh + …) | baseline |
| Import/export backup (`src/utils/backup.js`) | baseline |
| Trailer playback (trailer session in index.js) | baseline |
| Ad blocker (BLOCKED_HOSTS webRequest filtering) | index.js:51 |
| Source switching + per-source quirks (UA, idType, progress) | api.js:136 |
| Subtitles (wyzie service, file-based search/download) | ipc + Settings |
| Update check / download-install updates | `src/utils/updates.js` |
| Cast & crew modal | #200 (2ffba66) |
| Release countdown on unreleased episodes | #188 (18207c4) |
| Series status information | #161 (44e0264) |
| Controller / D-pad support (upstream gamepad stack) | #182 (4afe564) |
| Open streams in external mpv/vlc (desktop) | #202 (51f8666) |
| New sources | #189 (44682f5) |
| Discord RPC | 1a4bf7e — DROPPED on Android |
| Picture-in-Picture + popout windows | desktop-only → N/A |
| Scheduled backups to folder | desktop-only → N/A (manual export remains) |
| Downloads manager | OUT OF SCOPE (hidden) |
| HiAnime / anime sources | OUT OF SCOPE (disabled) |

## 3. Sources and status (probed 2026-11-28 unless noted)

`PLAYER_SOURCES` (api.js:136):

| id | base | reachability probe |
|---|---|---|
| vidsrc | https://vsembed.su/embed/movie\|tv/… | **200 OK** (embed page) |
| vidfast | vidfast base | **200/301 OK** (movie embed earlier same day) |
| vidlove | — | not probed today → Stage 3 live probe before enabling |
| aether | — | not probed today → Stage 3 |
| vidrift | — | `/anime/1535` → 000 unreachable (2026-11-28) → Stage 3 re-probe |
| vidnest | — | `/anime/1535` → 000 unreachable (2026-11-28); movie embed 200 earlier same day → Stage 3 re-probe |
| deviosrc | — | movie embed 200 earlier same day → Stage 3 |
| frembed | — | not probed today → Stage 3 |

Anime: `ANIME_DEFAULT_SOURCE = "hianime"` (api.js:726) — resolver
`src/ipc/hianime.js`. Owner reports HiAnime shut down (2026); probe
2026-11-28: `hianime.to` → 000 unreachable. AllManga removed upstream in
2.7.0 (legacy key only in `src/utils/storage.js`). **All anime paths to
be disabled/hidden (out of scope).**
`NON_ANIME_DEFAULT_SOURCE = "vidrift"` (api.js:727) — vidrift needs a
live probe before it can be the default (Stage 3 `docs/SOURCE_STATUS.md`).
Known dead since 2026-11-28 (owner + DNS probes): **videasy, vidking**
(not in upstream 2.7.0 list; kept out).

## 4. Electron/IPC surface → planned Android replacement

Renderer calls observed in `src/` (`window.electron.*`), plus the 12
`ipcMain.handle/on` channels in `index.js` (their main-process halves).

| Call(s) | Category | Android replacement |
|---|---|---|
| secureGet, secureSet | secure storage | `AndroidBridge.storage` → EncryptedSharedPreferences (Stage 2); format kept for desktop export compatibility |
| getAppVersion, getPlatform | app info | Bridge → `BuildConfig` / `"android"` (Stage 1 shim) |
| openExternal, openStreamExternal | open URL outside app | `Intent.ACTION_VIEW` (Stage 2/3) |
| openPath, openPathAtTime, showInFolder, pickFolder, scanDirectory, fileExists | desktop filesystem | NOT APPLICABLE (Android SAF where needed later) |
| windowMinimize, windowClose, windowToggleMaximize, windowIsMaximized, setZoomFactor | window chrome | NOT APPLICABLE (single-activity) |
| openPipWindow, closePipWindow, getPipWebContentsId, popout-window-*, get-pip-webcontents-id, open-pip-window, close-pip-window | PiP/popout | NOT APPLICABLE (desktop windows) |
| quitApp, onConfirmClose, offConfirmClose, respondClose, close-response | app quit flow | back-button / predictive-back (Stage 6B #26) |
| showNotification | notifications | NotificationManager + permission flow (Stage 6B #15) |
| detectUpdateFormat, fetchReleaseImage, cancelUpdate, downloadAndInstallUpdate, onUpdateProgress, on/offUpdateProgress, on/offBlockedUpdate, on/offBlockedUpdate | updates | read-only GitHub Releases check, show notes, open download page — never silent install (Stage 6B #23) |
| getDownloads, getDownloadsSize, runDownload, deleteDownload, deleteAllDownloads, on/offDownloadProgress, checkDownloader | downloads | OUT OF SCOPE — UI hidden |
| getSubtitleUrl, searchSubtitles, downloadSubtitlesForFile, deleteSubtitleFile, pruneSubtitlePaths, wyzieValidateKey, wyzieOpenRedeem, on/offSubtitleFound | subtitles | Stage 6: pass subs to external players where supported; wyzie key flow kept; file-based desktop search N/A |
| on/offM3u8Found | stream capture | Stage 3: hidden WebView capture → proxy URL |
| playerStopped, queryVideoProgress, getVideoDuration | player progress | Stage 3/6: intent result round-trip where player supports it, else manual "mark watched" |
| cleanUserAgent | UA policy | WebView/proxy UA handling (Stage 3) |
| getBlockStats, on/offBlockedUpdate, get-block-stats, player-stopped | ad-block stats | Stage 4: in-app counter (JSON stats file via bridge) |
| discordRpcSetEnabled, discordRpcUpdateActivity | Discord RPC | DROPPED (desktop-only) — settings toggle removed |
| on/offScheduledBackupRequested, getScheduledBackupSettings, setScheduledBackupSettings, performScheduledBackup | scheduled backups | N/A (desktop); manual export/import remains (Stage 6B #14) |
| resetApp, clearAppCache, clearWatchData, getCacheSize | maintenance | Stage 6B #19/#22 settings actions |
| getInstallPath | paths | N/A |
| getVideoDuration | media probe | N/A (players own playback) |
| get-clean-user-agent (ipcMain) | UA | Stage 3 proxy |
| get-block-stats (ipcMain) | ad stats | Stage 4 |
| window event names: on/offPipOpened, on/offPipClosed, on/offWebviewEnterFullscreen, on/offWebviewLeaveFullscreen, on/offWindowMaximize, onHiAnimeProgress, onBlockedUpdate | events | PiP/window events N/A; fullscreen → WebView immersive (Stage 5); HiAnime progress → removed (anime out) |

## 5. Where the ad blocker lives

- `index.js:51` — `const BLOCKED_HOSTS = [ … ]` (host patterns).
- Consumers: `index.js:402` (trailerSession `webRequest.onBeforeRequest`),
  `index.js:414` (player session: `[…BLOCKED_HOSTS, …MEDIA_URLS]`),
  `index.js:426` (blocked-match logic), plus header hooks at 392/461/524.
- Stage 1 inventory step: extract to `assets/adblock/hosts.json`
  (+ per-source rules) for the Android layers (Stage 4).

## 6. Where the anime code lives (to disable)

- `src/ipc/hianime.js` — resolver (native on Android: not ported).
- `src/components/HiAnimeLoader.jsx` — loader component.
- `src/utils/api.js:726` — `ANIME_DEFAULT_SOURCE = "hianime"`.
- Touch points: `src/pages/MoviePage.jsx`, `src/pages/TVPage.jsx`,
  `src/utils/backup.js`, `src/utils/storage.js` (legacy allmanga key),
  7 locale files (`en,de,es,fr,it,zh,…` translation keys).
- Plan (Stage 2): hide anime-only UI, override default source, treat
  anime titles as ordinary TMDB titles; no resolver shipped.

## 7. Desktop-only / dropped on Android (summary)

Discord RPC · PiP & popout windows · window chrome/zoom · scheduled
folder backups · filesystem browse/open-file flows · desktop downloads
manager · in-app quit dialog · file-based subtitle search on disk.
