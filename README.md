<div align="center">

<img src="Assets/logo.svg" width="240" alt="DeadHat — red hat and play button on grey-black">

# DeadHat

### YouTube + YouTube Music. No ads. No tracking. No account needed.

**Recommendations that learn from you — and never leave your phone.**

[![License: GPL-3.0](https://img.shields.io/badge/license-GPL--3.0-c4121e?style=for-the-badge)](License)
[![Android 8.0+](https://img.shields.io/badge/Android-8.0%2B-3ddc84?style=for-the-badge&logo=android&logoColor=white)](#-requirements)
[![Kotlin](https://img.shields.io/badge/Kotlin-Jetpack%20Compose-7f52ff?style=for-the-badge&logo=kotlin&logoColor=white)](#-tech-stack)
[![Build](https://img.shields.io/github/actions/workflow/status/Flow-Xev/DeadHat/build.yml?branch=main&style=for-the-badge&label=build)](https://github.com/Flow-Xev/DeadHat/actions/workflows/build.yml)
[![Release](https://img.shields.io/github/v/release/Flow-Xev/DeadHat?style=for-the-badge&color=c4121e)](https://github.com/Flow-Xev/DeadHat/releases)


**[Download](https://github.com/Flow-Xev/DeadHat/releases/latest)** &nbsp;|&nbsp; **[Features](#features)** &nbsp;|&nbsp; **[Screenshots](#screenshots)** &nbsp;|&nbsp; **[Build](#build-from-source)** &nbsp;|&nbsp; **[Report a bug](https://github.com/Flow-Xev/DeadHat/issues/new/choose)**

</div>

## Why DeadHat?

Most open-source YouTube clients play videos but can’t help you find new ones. DeadHat does both: its Neuro Engine learns what you like **on your device**, shows you what it knows, and lets you edit or wipe it.

| No ads or analytics | No Google account needed | Yours to inspect |
| :---: | :---: | :---: |
| Nothing to sell, nothing to track | Sign-in is optional | Export or delete everything |


## ✨ Highlights

| 🎬 Video | 🎵 Music | 🧠 Neuro Engine | 🔒 Private by design |
|---|---|---|---|
| SponsorBlock, DeArrow, PiP, background play, casting, downloads | Queue, lyrics, visualizer, persistent mini-player | On-device learning, boredom detection, anti-filter-bubble, full transparency dashboard | No ads, no analytics, no account, export/delete everything |

> **DeadHat in one line:** a full YouTube + Music client whose recommendation brain lives on your device, shows its work, and can be wiped in one tap.

## Screenshots

<div align="center">
<img src="Assets/Home.jpeg" width="19%" alt="Home">
<img src="Assets/VideoPlayer.jpeg" width="19%" alt="VideoPlayer">
<img src="Assets/Shorts.jpeg" width="19%" alt="Shorts">
<img src="Assets/Music.jpeg" width="19%" alt="Music">
<img src="Assets/MusicPlayer.jpeg" width="19%" alt="MusicPlayer">
<img src="Assets/Library.jpeg" width="19%" alt="Library">
<img src="Assets/Subscriptions.jpeg" width="19%" alt="Subscriptions">
<img src="Assets/Channel.jpeg" width="19%" alt="Channel">
<img src="Assets/Artist.jpeg" width="19%" alt="Artist">
<img src="Assets/Personality.jpeg" width="19%" alt="Personality">
</div>

## Features

<details>
<summary><b>Video</b></summary>

- High-quality playback via ExoPlayer (Media3) with resolution switching (1080p, 720p, 480p, 360p)
- SponsorBlock — automatically skips sponsors, intros, outros, and filler
- DeArrow — replaces clickbait thumbnails and titles with community-sourced alternatives
- Return Youtube Dislike (RYD)
- Background playback — listen to audio with the screen off
- Picture-in-Picture — keep watching while using other apps
- Casting to smart TVs and streaming devices
- Playback speed control (0.25x to 2x)
- Video chapters with seek jumping
- Gesture controls for brightness, volume, and seeking
- Subtitles with customizable font size, color, and background
- Downloads with VP9, AV1, and standard format support
- Resume playback from where you left off

</details>

<details>
<summary><b>Music</b></summary>

- Dedicated music player with album art and audio visualizations
- Queue management with add, remove, and reorder
- Shuffle and repeat (single/all)
- Persistent mini player across the app
- Synchronized lyrics display
- Fetches tracks from YouTube Music
- Playback speed control for music playback

</details>

<details>
<summary><b>Recommendations (DeadHat Neuro Engine)</b></summary>

- Runs 100% on-device — no server, no telemetry, no account needed
- Learns from what you watch, skip, like, dislike, search for, and how long you watch
- Distinguishes weekday and weekend patterns, morning and night preferences
- Detects when you're getting bored of a topic and mixes in new content
- Prevents your feed from collapsing into the same 2-3 topics
- Surfaces related videos from your recent watches to create natural topic transitions
- Uses engagement signals (like-to-view ratios) to filter out low-quality content
- Full transparency dashboard — see what the algorithm knows and why it recommended something
- Export/import your entire recommendation profile as a file

</details>

<details>
<summary><b>Library</b></summary>

- Local watch history
- Favorites and custom playlists
- Shorts feed with bookmarking
- Continue watching shelf
- Subscription management with cached feeds

</details>

<details>
<summary><b>Privacy</b></summary>

- No Google account required
- No ads, analytics, or tracking
- All data stored locally on your device
- Import subscriptions and history from NewPipe
- Export or delete everything at any time

</details>

<details>
<summary><b>Appearance</b></summary>

- 11 themes: Light, Dark, OLED Black, Ocean Blue, Forest Green, Sunset Orange, Purple Nebula, Midnight Black, Rose Gold, Arctic Ice, Crimson Red
- Built entirely with Jetpack Compose and Material 3

---

</details>

## Download

Grab the latest APK from **[GitHub Releases](https://github.com/Flow-Xev/DeadHat/releases)**.

| Your device | GitHub build | FOSS build |
| :--- | :--- | :--- |
| Most phones and tablets (64-bit, `arm64-v8a`) | `deadhat-arm64-v8a.apk` | `deadhat-foss-arm64-v8a.apk` |
| Older 32-bit phones (`armeabi-v7a`) | `deadhat-armeabi-v7a.apk` | `deadhat-foss-armeabi-v7a.apk` |
| Any device (universal, larger download) | `deadhat.apk` | `deadhat-foss.apk` |

- **Not sure?** `deadhat-arm64-v8a.apk` works on almost every modern phone; `deadhat.apk` works on all of them.
- **GitHub build:** updates itself from inside the app and supports Discord Rich Presence.
- **FOSS build:** the same app without the built-in updater and the Discord integration.
- `checksums.txt` in each release lists the SHA-256 of every APK.

**Nightly:** every commit to `main` produces **DeadHat Nightly**, which installs next to the stable app with its own data. Nightlies are unstable — use at your own risk.

### 📋 Requirements

Android 8.0 (API 26) or newer.

## Build from source

```bash
git clone https://github.com/Flow-Xev/DeadHat.git
cd DeadHat
./gradlew assembleGithubDebug     # GitHub flavour (in-app updater)
./gradlew assembleFossDebug       # FOSS flavour (no updater, no Discord)
```

- JDK 17 and the Android SDK are required; open the project in a recent Android Studio for the easiest setup.
- Always use flavour-prefixed tasks (`assembleGithubRelease`, `testFossDebugUnitTest`, …) — bare `assembleDebug` is not configured.
- Release signing reads a keystore from environment variables in CI (see `.github/workflows/build.yml`); local release builds fall back to unsigned outputs.


## 🔐 Release signing

Release APKs are signed with DeadHat's release key. Verify any download against the signer fingerprint published with the release and `checksums.txt` (SHA-256 of every APK).

Maintainers: signing secrets live **only** in GitHub Actions secrets — never in this repo:

| Secret | Value |
|---|---|
| `RELEASE_KEYSTORE_BASE64` | base64 of `release.keystore` |
| `STORE_PASSWORD` | keystore password |
| `KEY_ALIAS` | release key alias |
| `KEY_PASSWORD` | same as store password (PKCS#12) |

CI decodes the keystore at build time, signs, then verifies the APK certificate fingerprint before publishing. Losing this key means existing installs can no longer update — back it up offline in two places.

## Tech stack

| Area | Libraries |
| :--- | :--- |
| Language & UI | Kotlin, Jetpack Compose, Material 3 (Expressive) |
| Architecture | MVVM, Kotlin Coroutines & Flow, Hilt dependency injection |
| Playback | AndroidX Media3 / ExoPlayer, MediaSession, Cast |
| Data | Room, DataStore, WorkManager, Paging |
| Networking | OkHttp, native InnerTube client, NewPipe Extractor fallback |
| Widgets & startup | Glance app widgets, AndroidX SplashScreen, Baseline Profiles |

## Architecture

```
app/src/main/java/app/deadhat/
├── data/        repositories, Room database, downloads, recommendation engine, sync
├── innertube/   native YouTube InnerTube client and response parsers
├── player/      Media3 player managers, queue, casting, diagnostics
├── service/     foreground playback & download services
├── ui/          Compose screens, navigation, theme, shared components, TV UI
├── widget/      Glance home-screen widgets
└── DeadHatApplication.kt
```

Two product flavours share one codebase: **github** (updater + Discord Rich Presence) and **foss** (neither). The `benchmark` module generates the baseline and startup profiles shipped with release builds.

## Privacy

- No accounts required, no ads, no analytics, no tracking.
- Watch history, subscriptions and the recommendation profile are stored **only on your device** (and on devices you pair with device-to-device sync).
- Optional YouTube sign-in is used only to talk to YouTube on your behalf.
- Full details: [privacy.md](privacy.md) · Security reports: [SECURITY.md](SECURITY.md)

## Contributing

Contributions are welcome — please read [CONTRIBUTING.md](CONTRIBUTING.md) and the [Code of Conduct](CODE_OF_CONDUCT.md) first. Bug reports and feature requests go to [GitHub Issues](https://github.com/Flow-Xev/DeadHat/issues). Development notes live in [docs/CHANGELOG.md](docs/CHANGELOG.md).

## Support

DeadHat takes no money. [Star the repo](https://github.com/Flow-Xev/DeadHat), report bugs, or share it with a friend.

## Credits

DeadHat stands on the shoulders of giants and is distributed under the same licence as the code it builds on:

- **Flow Android Client** by **A-EDev** — DeadHat is a fork of this GPLv3 project. The on-device recommendation engine (Neuro Engine) is derived from its algorithm; its licence requires that derivative works explicitly credit "Flow Android Client" and link back to the original repository: <https://github.com/A-EDev/Flow>.
- **[NewPipe Extractor](https://github.com/TeamNewPipe/NewPipeExtractor)** — fallback stream extraction (GPLv3).
- **[PipePipe](https://codeberg.org/NullPointerException/PipePipe)** — its SABR and InnerTube playback implementation guided the streaming pipeline.
- **[SponsorBlock](https://sponsor.ajay.app/)** and **[DeArrow](https://dearrow.ajay.app/)** — community segment and title/thumbnail data.
- **[AndroidX Media3](https://developer.android.com/media/media3)**, **[Jetpack Compose](https://developer.android.com/jetpack/compose)** and **[Material Design 3](https://m3.material.io/)**.

## License

DeadHat is Free Software: you can use, study, share and improve it at will. It is distributed under the **[GNU General Public License v3.0](License)**.

Copyright © 2025-2026 A-EDev (original Flow Android Client) and DeadHat contributors.

> Any project that uses DeadHat's source code — including the Neuro Engine recommendation algorithm — must also be released as open source under the GPLv3. It may not be used in proprietary or closed-source applications.
