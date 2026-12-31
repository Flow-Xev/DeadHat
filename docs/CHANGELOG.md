# DeadHat changelog

Development notes collected from the working files that used to live in the repository root.
For user-facing release notes see `release-notes.md` and `fastlane/metadata/android/en-US/changelogs/`.

---

## Branding: stitched DeadHat logo

- Launcher icon (default `IconDeadHatPlayDark`, plus `IconDeadHatRed` / `ic_launcher`) now uses the real
  stitched DeadHat artwork: logo cut out as the adaptive foreground, charcoal radial plate
  (`ic_bg_deadhat_logo`) as the background, new themed-icon monochrome with the play mark knocked out.
- Legacy `ic_launcher` / `ic_launcher_round` PNGs, TV banner, fastlane `icon.png` and `Assets/logo.png` regenerated.
- Platform splash (`splash_icon_deadhat`) shows the actual logo; light-tone splashes use
  `splash_icon_deadhat_badge` (logo on its charcoal plate) so the white play mark stays visible.
- `DeadHatSplashOverlay` rewritten around the bitmap logo, big-app style (~2.8s once the first screen
  is ready): the platform splash shows the hat alone; the hat breathes back with a red glow, the play
  triangle runs in from off-screen along the brim, rolling with a motion trail, overshoots and springs
  into place (punch, hat kick, glow flare), a light sweep glints across the logo, then the logo zooms
  through the screen while the black falls away to reveal the app. No app name on the splash.
  New `deadhat_logo_hat` / `deadhat_logo_hat_mark` (play mark removed, brim rebuilt underneath).
- `DeadHatLogo` and `DeadHatLoader` use the new logo bitmap.
- Removed `drawable-nodpi/logo-stitched-real_0_3u1k.png` (hyphens are illegal in resource names and break aapt).

---

## Ai Screen Control

### Stage 3: AI controls screens + permission prompts

- New AI tools: `open_screen` (home, shorts, music, subscriptions, library, search, explore, history,
  downloads, local_music, saved_shorts, notes, notifications, equalizer), `list_downloads`, `manage_download`
  (pause / resume / delete).
- Deleting a download asks first: Allow / Always allow / Don't allow (same prompt as music library,
  watch history and search history). "Always" is stored and cleared by resetPrivateDataPermissions().
- DeadHatApp navigates to the route the AI opens (tabs use navigateToTab).

#### Stage 4: in-progress playback fix
- Preview no longer needs the download to be actively running or a single-file stream. Any unfinished
  download with >=1% (and 256 KB per part) plays offline, including paused and failed ones.
- Plays only bytes really on disk (PartialDownload): single-file streams use the file length,
  block-parallel parts use blocks done from the start. Video + audio parts play together (no merge).
- Playback ends a little before the downloaded point; reading past it is a clean end, not an error.
- Rows become tappable at 3% for any non-cancelled, non-merging state.

#### Downloads audit
- Video no longer forced onto one connection (it was `sequential = true` for every download): parallel again.
- No-merge path now also used for videos with one unlabelled audio track (before, only labelled dubs matched).
- Download dialogs list one entry per quality again (muxed/video-only variants are separated only for the resolver).
- Partial playback replaces the real stream only when the user taps the row or the device is offline.

---

## Client Updates

### YouTube client auto-update (with reviewer)

Settings > Network > "YouTube client updates": mode Automatic (weekly) / Manual only / Off, auto-add new client
features, Check now, Update log, Reset to built-in versions.

Pipeline for every candidate version: **find -> review -> adopt on probation -> verify or roll back**.

1. Find (ClientUpdater): youtube.com / m. / music. / tv pages (first-party) + optional https manifest (`MANIFEST_URL`).
2. Review (ClientReviewer, nothing skips it):
   - offline rules: shape per client, valid calendar date, same major as built-in, not from the future, not vetoed
     by the manifest (`"blocked"`), not quarantined, and an unconfirmed (manifest-only) version may not jump >120 days.
   - canary probe: one read-only call (signed in: the account's home feed, through InnerTube with the real session;
     signed out: an anonymous search; music: music home) sent with the current version (control) and the candidate. FAIL only if the
     control passed and the candidate did not, so a broken probe never condemns a good version.
   - probe inconclusive: accepted only if YouTube's own page serves that version; a manifest-only claim is deferred.
3. Adopt on probation (ClientHealth): real search traffic is counted. >=3 rejections at >=25% rolls back to the last
   proven version ("stable", else built-in) and quarantines the bad one for 7 days; a clean record (or a quiet week)
   promotes it to stable.
4. Remote kill-switch: a live version the manifest lists under `blocked` is rolled back on the next check.
5. Safety nets: stored versions are re-validated on load; failures never throw into requests; refresh on 4xx runs in
   Automatic mode at most once per 24h; every decision lands in the Update log (last 30).

Only WEB, MWEB, WEB_REMIX, TVHTML5 move; ANDROID / IOS / ANDROID_VR pin version + UA + build together.
Features: `ClientUpdateSettings.isFeatureEnabled(client, name)`; with auto-add off they wait in "pending".

#### v4: never an old version, real factory reset

- **No step back, ever.** `ClientUpdateSettings.update` is now the single choke point: any stored live or stable version
  that is not strictly newer than the compiled-in one is dropped on every write and on load. A rollback therefore ends
  on the last proven version *or the built-in one*, never something older.
- **Race fixed.** A check reviews candidates for several seconds. The write now re-checks each move against the state
  at that moment (`canAdopt`: newer than what is live, not quarantined), so a slow review can no longer overwrite a
  newer version or re-adopt one that was just rolled back.
- **Reviewer rule:** a candidate must be newer than both the version in use and the built-in one.
- **Stable only moves forward** (`promoteStable`).
- **Reset to built-in versions** (Settings > Network > YouTube client updates): asks for confirmation, then
  forgets every learned version, stable marker, probation and learned/pending feature. Quarantine is kept. It runs
  under the updater's lock (an in-flight check cannot undo it) and restarts the check timers (`lastCheck`,
  `lastEmergency`); the weekly worker skips until the interval has really passed. "Check now" still updates on demand.

---

## Download Progressive

### Download pipeline improvements

#### Single-file muxed MP4 path

- Prefer a YouTube muxed MP4 only when its embedded audio track matches the selected audio track.
- Download the combined stream once, sequentially, rather than fetching separate video/audio tracks.
- Copy the completed MP4 directly into the output, skipping the expensive remux pass.
- Preserve the separate-track download and remux path as a fallback when a matching muxed format is unavailable.
- Keep muxed and video-only formats distinct during format de-duplication.

#### Partial playback status

Offline playback of an incomplete download is not enabled by this change. The current download model preallocates files and persists out-of-order byte ranges; exposing those `.part` files to the player would present missing ranges as holes and can produce invalid media reads. A safe implementation needs a contiguous-prefix preview source and player-side waiting/EOF handling, plus container metadata support. This change makes muxed downloads sequential, which is a prerequisite, but does not claim partial playback is complete.

---

## Partial Download Playback

### In-progress download preview

- Video stream transfers now write a contiguous prefix so the player never mistakes preallocated zero-filled bytes for downloaded media.
- The downloader records the expected video-stream length and signals the player as new bytes land.
- Downloads expose their private `.video.part` file for local preview only after at least 10% of the video stream is present.
- Media3 reads that file through a growing-file DataSource: it waits for appended bytes, ends cleanly when the transfer completes, and reports an error if the transfer is paused or fails.
- In-progress rows become tappable after the download reaches the preview threshold; the existing player is used, so no separate preview player is introduced.

The preview is limited to sequential video parts. Audio from a separate audio-only stream is not merged into the preview. MP4s whose required index metadata is located near the end may not begin decoding until that metadata has arrived; the source waits rather than treating the current file length as final EOF.

---

## Partial Playback V2

### In-progress download playback, v2

Why "Failed to load video" happened when tapping an in-progress download:

1. The player screen only looked for a *finished* copy (`findLocalCopy`). The preview of the parts was reachable from the service layer only, so the screen went on to resolve online streams and failed offline.
2. The parts were handed to the player cut at an arbitrary byte. That ends inside a box/cluster, which the extractor reports as an error instead of an end of stream, and the clip point was a byte-fraction guess.

What changed:

- `PlayablePrefix` (new): cuts each part at the last complete `moof`+`mdat` (fragmented MP4) or `Cluster` (WebM), once `moov` / `Tracks` have arrived, and reads the covered duration from `sidx` / cluster timecodes.
- `PartialDownload`: video and audio parts play side by side, each trimmed to end at the same fragment boundary. The source is not clipped, so the player and history keep the full video length (a clip had shrunk them to the downloaded part, e.g. 2:09 instead of 16:00). "Not ready" is only reported when a part has no complete fragment yet.
- `VideoDownloadManager.partialCopyOf` + `PlaybackLoadResolver`: the player screen now plays an unfinished download the user opened (or any one while offline), through the same local-copy path as a finished file. It also works while the final merge is running.
- `MediaLoader`: a partial path that is not ready returns "no source" instead of being opened as a file.
- Tests: `PlayablePrefixTest` (MP4 and WebM cuts), resolver test for the partial path; existing mocks stub `partialCopyOf`.

Past the downloaded part (playing to its end, or seeking beyond it):

- Online: the screen reloads the same video as normal playback from that position (`VideoPlayerViewModel.continueOnline`, `EnhancedPlayerManager.leavePartialPreview`).
- Offline: playback pauses just before the edge and a message says it was the downloaded part (`download_preview_edge_offline`).
- Nothing ends or autoplays at the edge unless it is the real end of the video.

---

## Player Ui

### Player screen UI (HTML design, original button order)

UI only. The video player, gestures, playback and stream code are untouched.

- **Layout from Player_action_row.html**: 20sp title, a meta line (`Channel  65K likes  31K views  4 yr ago`), then avatar +
  your original Subscribe button on the left and a 156dp pill capsule on the right (4 buttons visible, swipe for the rest).
- **Button order is the app's original**: Like, Dislike, Ask AI, Download, Products, Save, Share, Note, Background.
- **No "..." anywhere**: titles (any max-lines setting), the channel name and the meta line fade out at the end instead.
  The "...more" label is gone; tapping the title or meta line still opens the description.
- Subscribe is your original button (`DeadHatSubscribeButton`, Mini size); once subscribed it stays as slim as the Subscribe pill, with no bell (tap it for the notifications / unsubscribe menu).
- New string: `likes_count_short_template` (English only, other languages fall back).

Files: `VideoInfoSection.kt`, `VideoActionRow.kt`, `DeadHatSubscribeButton.kt`, `values/strings.xml`.
Base: DeadHat-main-sound-upgrade-v2 + DeadHat-client-updater-overlay-v4.

#### Stage 3 — download finishing feedback

- The MP4 remuxer already reports sample-copy progress; the download pipeline now forwards that
  progress to the active-download state instead of leaving the row at an indeterminate "Merging"
  label until the muxer closes.
- The downloads row shows a localized merge percentage while preserving the existing merge state,
  cancellation behaviour, and progress cadence. No extra polling loop or network work was added.
- Partial playback during transfer is not enabled in this stage: the current downloader writes
  parallel, out-of-order byte ranges for separate audio/video tracks, then creates a finalized MP4.
  Exposing those `.part` files as media would risk corrupt seeking or playback. A real solution needs
  an ordered fragmented-media pipeline (or a supported muxed stream) rather than simply opening a
  partially written file.

---

## Self Healing

### Self-healing network + true incognito

Root cause of "Expected JsonObject but was SourceByteReadChannel ... ContentType: null":
YouTube answered 200 with no Content-Type; Ktor skips JSON parsing without one. The data-saver
cache could then replay that typeless answer on a repeated search.

- network/ContentTypeNormalizerInterceptor.kt  relabels typeless/text-plain JSON (outermost, all clients)
- network/InnerTubeSaverInterceptor.kt         never stores/replays a typeless body; off in incognito; clear()
- network/SelfHealingManager.kt                classify -> remedy -> retry -> learned backups -> last-good copy
- innertube/YouTube.kt                         videoSearch/searchShorts run through the manager (WEB -> MWEB -> TV)
- Incognito: no search history, no neuro learning, no recap count, anonymous web search and suggestions,
  saver cache off + cleared, last-good store off + wiped.

#### Search shows more results (SearchPagingSource)
- A page with fewer than 20 videos/Shorts now chains the next page in the same load (max 4 requests), so
  suggestion shelves no longer replace results. An empty page with a next key can no longer stall paging.
- Suggestion shelves ("People also watch" etc.) are kept, but never count as real results when deciding to fetch more.
  with "Latest from", and community posts stay.
- Reel shelves that arrive as carousels are now classified as Shorts, not as a plain videos shelf.

#### Endless search
When YouTube has no more pages, SearchPagingSource continues with results of related searches (typeahead
suggestions of the query, then of those; up to 60 queries). Items already shown are never repeated.

#### Inline previews while scrolling
- Preview no longer waits for the grid to stop: the most visible card plays after 400 ms (was 1200 ms, still-only).
- Fast flings still do not start previews (the leader changes too often for the dwell to finish).

#### Search keeps loading Shorts and videos
- Shelf ids were only unique per response, so later pages lost their Shorts shelves to the de-duplicator.
  They are now tagged per page.
- The Shorts tab only drew single videos; Shorts that arrived inside a shelf never showed. They are now
  flattened into grid cells, so every Short loads as you scroll.

#### When YouTube's results end: "people also watch" first
Order after the last YouTube page: watch-next recommendations of the top results (one seed video after
another, with their own paging), then related searches. Only for unfiltered All searches; filtered and
Shorts searches go straight to related searches.

#### Cool end of search
When the whole endless chain is spent, the footer shows one of three playful lines instead of "End of results" (default-language strings: search_end_cool_1..3).

---

## Sound Upgrade

### Sound page parser, InnerTube versions, collaborators sheet

Not compiled or run in the authoring sandbox (no Android SDK, no route to youtube.com). Every new parser
branch has a unit test in `SoundResilienceTest`; please run `./gradlew :app:testGithubDebugUnitTest` and
`:app:spotlessCheck`, then try a few sounds on a device.

#### Sound page parser
Checked against YouTube.js's `PivotButton`, `ShortsLockupView`, `ReelPlayerOverlay` node definitions and the
live-captured fixtures already in `app/src/test/resources`.

- `soundAnchor`: reads *every* pivot button (was: the first one only) and prefers the one that links to
  `FEsfv_audio_pivot`; falls back to an audio-pivot link found anywhere in the response.
- Sound title: `soundAttributionTitle` is now read as plain text, runs or view-model `content` (was: `content` only).
- Reel lockups: id also from `entityId` (`shorts-shelf-item-<id>`) and the inline preview command when the tap
  command carries no video id; thumbnail falls back to the legacy `thumbnail.sources`.
- `soundReels()`: a thin page (< 8 strict lockups) is topped up with `reelWatchEndpoint` reels the strict parser
  skipped (was: only when the strict parse found nothing, so a page showing 1 Short stayed at 1). `/shorts/` text
  links are used only when nothing else was found. Full pages are never mixed with loose finds.
- Paging: the next-page token is found inside `commandExecutorCommand` wrappers as well as directly.
- `YouTube.soundFeed`: if every route fails, the last copy of that sound (any age) is shown instead of an error;
  the first-screen fill target is 6 Shorts (was 2) and a repeated continuation token ends the fill loop.

#### InnerTube versions (from yt-dlp `master`, `youtube/_base.py`)
MWEB 2.20260708.05.00, WEB_REMIX 1.20260707.12.00, WEB_CREATOR 1.20260708.06.00, TVHTML5 7.20260707.07.00.
Left alone on purpose: WEB (already newer, read live), and ANDROID / IOS / ANDROID_VR / VISIONOS, whose values are
tuned together with their user agents and attestation rules (the VISIONOS note in `YouTubeClient.kt` explains why
that is version-sensitive). yt-dlp reports `android_vr` 1.65.10 returning 403 for all formats since 2026-08-17.

#### Collaborators sheet
Cause: on the AMOLED theme the sheet fill is #050505 on a #000000 page and its rows are #141414, so the sheet
looked see-through. `QuickActionsSheet` now lifts the fill one step and draws the existing neutral AMOLED
hairline (`amoledCardOutline`) on AMOLED only. Light and Dark are unchanged. This fixes every quick-actions menu.

---

## Tv Login

### YouTube TV (code) sign-in: reliability pass

#### Sign-in screen
- QR code that opens google.com/device with the code already filled in, plus the code, Copy and Open buttons.
- Live "expires in m:ss" countdown. An expired code is replaced on its own; no "try again" for a timeout.
- Coming back from the browser checks at once instead of waiting out the poll interval.
- The sign-in lives in `AccountSignInViewModel`, so rotating the phone or going to the browser keeps the same code.
- Network trouble while waiting shows "still trying" and keeps polling instead of failing the whole sign-in.

#### OAuth layer (`account/tv/TvOAuth.kt`)
- Every call retries 429/5xx/IO errors with back-off.
- OAuth client is read from the TV page with several patterns, cached in the encrypted store, and re-read once on `invalid_client`.
- `refresh()` now says *why* it failed: `Revoked` (needs a new code) vs `Unavailable` (offline; nobody is signed out).

#### Session handling (`AccountManager`, `InnerTube`)
- A 401 on any TV call (browse, like/subscribe/playlist/history calls, watch-time pings) drops the cached token, refreshes, and repeats the call once.
- A revoked grant flags the account (`tvReauthNeeded`); Settings > Account shows a "Sign in again" card that opens the TV code page, and the new tokens replace the dead entry in place (no duplicate "YouTube TV" account, history kept).
- A token that has not lapsed is still used when the refresh endpoint cannot be reached.

#### Everything else through the TV client (second pass)
- **Shorts**: for a TV account the reel sequence (first page, continuations, "more like this") is requested from the TV client with the bearer token; the Shorts feed is the account's feed whenever it answers, with the old anonymous route only as a fallback so the tab is never empty.
- **Search**: sent as the TV account first (so it lands in the account's search history/recommendations). Its answer is used only if it contains the web renderers the parser reads; otherwise the previous route serves and TV search is switched off for the session. Incognito still searches anonymously.
- **Comments**: posting, replying, editing and deleting now work for a TV account (the comment box token is read from the TV `/next` answer, or from the comments page it points to). The comment/reply/bell calls default to the account's own client.
- **Notification bell**: mirrored to the account for TV accounts too (token read from the TV channel page).

None of these four could be run against live YouTube from the authoring sandbox. The TV client is not meant to expose them, so each one fails soft: comments/bell report a plain error, search and Shorts fall back. Please try them on a real TV-signed account and tell me which ones YouTube refuses.

Still web-only: the music library sync.

#### Tests
`TvOAuthTest`, `FormatCountdownTest`. Not compiled in the authoring sandbox (no Android SDK); `TvOAuth.kt` was compiled and its parsing logic run standalone.

#### Audit pass
- Signing out of (or removing) a TV account now revokes the grant at Google in the background, so the phone also disappears from the account's approved TV devices. Sign out all does the same for every TV account.
- Checked and found already correct: bearer token on all TV account calls (likes, subscribe, playlists, history controls, feedback, stats pings), 401 retry, backup/restore of TV accounts, profile lookup, Shorts/comment/bell gates.
- Known remaining gaps: live-chat sending and the members-only playback retry still use the web cookie; no TV import of Watch Later / playlist list (needs live browse ids to verify).

---

## Progressive Download Notes

### Progressive download groundwork

- Muxed single-file streams are fetched with one worker in byte order.
- Sequential part files are no longer pre-sized to the final content length. Their on-disk length now represents bytes actually received, rather than a sparse file containing unwritten zeroes.
- Resume-state validation for sequential streams now accepts only an exact contiguous prefix and rejects sparse/full-length placeholders.
- Added a regression test covering valid prefix resume and rejecting a sparse file.

This is the storage/transfer foundation, not the complete user-facing progressive player. MP4 playback before completion still requires the player to wait for file growth and a seekable/available MP4 index (`moov` atom); those player and UI pieces are not claimed as completed here.

---

## Ai Permission And Screen Context Update

### DeadHat AI permission and screen-context update

#### Implemented in this update

- DeadHat AI receives the current navigation destination on every app route change.
- DeadHat AI receives the currently playing video's title and channel when available.
- Screens can provide a bounded, user-visible summary through `updateVisibleScreenContent`; the controller strips common credential-like fields and caps the summary at 1,200 characters.
- Reading local music, watch history, and search history now requires an in-app consent decision: **Allow once**, **Always allow**, or **Don't allow**.
- Local music additionally requires the existing DeadHat AI local-music setting and Android's media permission. The Android permission dialog is still shown when needed.
- **Always allow** is stored separately for each private-data category. It can be revoked in Settings > Integrations > DeadHat AI > Reset AI data permissions.
- Consent prompts fail closed when dismissed, the AI sheet closes, or the request is cancelled.
- Existing limits remain: recent conversation history is bounded, screen summaries are capped, and local music access is read-only.

#### Deliberate platform and privacy limits

- This does not capture screenshots or read arbitrary UI pixels, hidden fields, passwords, or other apps.
- Route context is automatic for all DeadHat navigation destinations, but detailed content context is available only where a screen explicitly supplies a safe summary. It is not truthful to describe this as automatic full-content access to every screen yet.
- Android media permission is independent of DeadHat AI's in-app consent. **Always allow** cannot override a revoked Android permission.
- DeadHat currently exposes no arbitrary shell, file-write, purchase, message-send, or device-control tool to the AI. There is therefore no unsafe generic device-action permission bypass.
- The AI can still use the existing supported video, transcript, search, history, local-music, open-video, and seek tools, subject to their existing app settings and consent checks.

#### Verification

ZIP structure and Kotlin source edits were checked. Gradle compilation was attempted with `:app:compileDebugKotlin`, but the wrapper could not download Gradle because `services.gradle.org` was unreachable. A successful compile and on-device runtime test are still required before release.

---

## Four Stage Completion Status

### Four-stage request: implementation status

#### Stage 1 — Download language selection
- The compact download dialog already exposes audio-track choices.
- Track choices now remain distinct when an InnerTube client omits track IDs; the language tag is used as the fallback identity. This prevents different language variants from being collapsed into one choice.
- The existing selector prefers the original track when available and passes the chosen track into AAC selection.

#### Stage 2 — Progressive local preview
- The downloader writes the video stream sequentially to a growing `.video.part` file.
- Preview eligibility now begins after a 1 MiB probe window instead of waiting for 10% of the full file.
- The growing-file data source waits for later bytes and does not expose preallocated zero-filled regions.
- Limitation: an MP4 whose index (`moov`) is at the end, or a separate video/audio download, may not produce audible playback until enough metadata/audio is available. This change does not guarantee arbitrary-time seeking or full A/V playback at every percentage.

#### Stage 3 — AI token use and screen context
- Shortened the repeated system instructions and capped retained chat context to the latest eight user turns after a completed answer, keeping tool-call exchanges attached to their turn.
- Added an explicit, bounded screen-summary input (`updateScreenContext(route, visibleContent)` / `updateVisibleScreenContent`) with basic redaction for common secret fields. Screens must opt in and supply only visible, non-sensitive text.
- DeadHatApp currently supplies the route label only. This is not yet wired to every screen's visible content, and does not grant unrestricted access to other apps or Android screens.
- The music-library tool already exists, is read-only, and runs only when its persistent setting and Android media permission are both available.

#### Stage 4 — Permissions and safety
- The existing music-library opt-in is off by default and remains read-only; Android media permission is still required.
- Sensitive/destructive actions must not inherit a persistent "always allow" grant. They require separate confirmation.
- Limitation: this ZIP does not add a new per-action Allow once / Always allow / Don't allow dialog. The app currently has a persistent read-only music-library setting, not a general consent broker for future AI actions. No arbitrary device-control tools or accessibility service were added.

#### Verification
- Gradle compilation could not be run in this environment because the Gradle distribution could not be downloaded (network DNS unavailable).
- Test on device before release, especially language selection against multi-dub videos and progressive playback for muxed MP4, video-only MP4, and WebM sources.
