# Decisions — Streambert for Android

Source of truth: the owner's prompt pack (LM ARENA PROMPT PACK —
STREAMBERT ANDROID, Stage 0). Do not reopen these.

## Decisions already made

- **Stack:** thin native Kotlin Android shell (single Activity, WebView,
  androidx.webkit WebViewAssetLoader, JS bridge) around the shared
  upstream React/Vite frontend. NOT Expo/React Native, NOT Flutter/
  Compose. No Capacitor unless a written justification is approved by
  the owner.
- **Base:** upstream `truelockmc/streambert` 2.7.0 @ commit
  `7855b6f68b8777ea35b4a33f4d4c8d6dfc49db75`, history preserved.
  NOT the owner's old fork.
- **Repo:** `swathigampa354-ship-it/streambert-android`, PUBLIC,
  GPL-3.0.
- **Reuse ideas** from the old Kotlin code: `AndroidProxyServer.java`
  (127.0.0.1 header proxy) and `ExternalPlayerModule.kt` (player
  detection + ACTION_VIEW intents) — port the design, not the files
  wholesale.
- **ANIME IS OUT OF SCOPE.** No anime source, resolver, scraper or
  AniList code. Disable/hide upstream's `hianime` default and any
  anime-only source so the app never points at a dead site. Anime titles
  are treated as normal TMDB titles. No anime milestone.
- **DOWNLOADS ARE OUT OF SCOPE.** Hide/disable download UI cleanly (no
  broken buttons).
- **Desktop-only features** with no Android meaning (e.g. Discord RPC)
  are dropped and listed.
- **Controller/D-pad:** keep upstream's existing gamepad stack. Add
  `@noriginmedia/norigin-spatial-navigation` (MIT) only for screens
  where D-pad fails; report any conflict.
- **CI:** GitHub Actions does ALL Gradle builds, unit tests, emulator
  smoke tests, the debug APK artifact, and the tagged signed release.
  The sandbox (no /dev/kvm, 1.9 GB RAM) is for editing and quick JVM
  tests only.
- **Keystore:** may generate a new one; stored ONLY as Actions secrets;
  one-time backup copy to the owner via a safe channel; never committed.
- **Ad-block lists** are hosted inside the repo.
- **Known dead (2026-11-28):** videasy and vidking (DNS failures).
  Probe every source live before enabling it. Embed sources change
  often — source rules must be updatable without a new APK.

## Hard rules (from the pack)

1. Never delete any repo, tag, release or branch; no force-push over
   history.
2. Never write a token/key into a file, commit, log, APK, artifact or
   chat message.
3. Honesty: "NOT TESTED" for anything untested; real command output or
   workflow-run links as evidence; device checks = "PENDING OWNER".
4. No item marked DONE without evidence; a reverted fix is not a fix.
5. Every stage ends with the fixed-format report; failed checks → up to
   3 fix attempts → then STOP and report BLOCKED.
6. Passed stages continue automatically unless the stage says STOP.
7. GPL-3.0 headers/notices kept; upstream and MIT deps credited.
8. No work outside the current stage.
9. Privacy: no analytics, no tracking, no accounts, no ads, no
   telemetry; network only to TMDB, chosen sources, repo rules files,
   GitHub release check.
10. Stage order: 0, 1, 2, 3, 4, 5, 6, 6B, 7, 8.

## Token note (Stage 0 honest finding)

The pack asks for a fine-grained token (Contents/Actions/Workflows/
Secrets only, no Administration). The credential provided in chat is the
owner's classic PAT, whose observed scopes include `delete_repo` and
several `admin:*`. It is used only as the owner instructed; no
delete/admin endpoint will ever be called. Replacing it with the
fine-grained token remains an open owner action.
