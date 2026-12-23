# GalxPlay

**A Liquid Glass Cosmic Android Cinema & Media Player** built with Kotlin, Jetpack Compose, AndroidX Media3 (ExoPlayer), and an extensible QuickJS provider runtime.

[![Official Website](https://img.shields.io/badge/Official_Website-Download_APK-38BDF8?style=for-the-badge)](https://galxplay.vercel.app/)
[![Latest Release](https://img.shields.io/github/v/release/ahmedsamir25032007-cmyk/GalxPlay?style=for-the-badge&color=F0D084)](https://github.com/ahmedsamir25032007-cmyk/GalxPlay/releases/latest)
[![Official Providers](https://img.shields.io/badge/Official_Providers-Add_Repo-A78BFA?style=for-the-badge)](https://github.com/ahmedsamir25032007-cmyk/galxplay-providers)
[![Android](https://img.shields.io/badge/Android-10%2B_(arm64--v8a)-34D399?style=for-the-badge)](#installation)

> [!IMPORTANT]
> **Required First Step After Installing GalxPlay:** GalxPlay is a modular player that includes only minimal built-in sources. **Without adding the Official Provider Repository, many movies, series, and streams will not show up.** Follow the 10-second setup below right after installing the APK.

---

## Quick Setup: Unlock Full Providers (Recommended)

### Fastest Way — 1-Tap Setup (v2.2.1+)
1. Open **GalxPlay** -> **Me** -> **Providers & Plugins**.
2. Tap **1-Tap Add Repo** on the highlighted **Unlock Full Catalog** banner at the top.

### Manual Way — Copy & Paste Link
1. Copy the official `repo.json` URL below:

```text
https://raw.githubusercontent.com/ahmedsamir25032007-cmyk/galxplay-providers/main/repo.json
```

2. Open **GalxPlay** -> **Me** -> **Providers & Plugins** -> tap **+ Add Repo**.
3. Paste the link and tap **Add**. GalxPlay automatically syncs new provider updates on launch.

*Included official sources:* **PvrPlay**, **MovieBox**, **MoviesDrive**, **4KHDHub**, and more (see [galxplay-providers](https://github.com/ahmedsamir25032007-cmyk/galxplay-providers)).

---

## Screenshots

<table>
  <tr>
    <td align="center" width="33%"><img src="docs/screenshots/01-home.jpg" alt="Home & Discovery" width="240" /><br /><sub><b>Home & Discovery</b></sub></td>
    <td align="center" width="33%"><img src="docs/screenshots/02-details-glow.jpg" alt="Adaptive Poster Glow" width="240" /><br /><sub><b>Adaptive Poster Glow</b></sub></td>
    <td align="center" width="33%"><img src="docs/screenshots/03-ticket-box.jpg" alt="My Ticket Box" width="240" /><br /><sub><b>My Ticket Box</b></sub></td>
  </tr>
  <tr>
    <td align="center" width="33%"><img src="docs/screenshots/04-galx-shelf.jpg" alt="Galx Shelf" width="240" /><br /><sub><b>Galx Shelf</b></sub></td>
    <td align="center" width="33%"><img src="docs/screenshots/05-mood-picker.jpg" alt="Mood & Time Picker" width="240" /><br /><sub><b>Mood & Time Picker</b></sub></td>
    <td align="center" width="33%"><img src="docs/screenshots/06-cinema-dna.jpg" alt="Cinema DNA Stats" width="240" /><br /><sub><b>Cinema DNA Stats</b></sub></td>
  </tr>
  <tr>
    <td align="center" width="33%"><img src="docs/screenshots/08-downloads.jpg" alt="Offline Downloads" width="240" /><br /><sub><b>Offline Downloads</b></sub></td>
  </tr>
</table>

<p align="center">
  <img src="docs/screenshots/07-player-hud.jpg" alt="Pro Player HUD" width="760" /><br />
  <sub><b>Pro Player HUD</b> — Media3 player with Voice Boost, Skip Intro & Subtitles</sub>
</p>

---

## Highlights

| Feature | What It Does |
| :--- | :--- |
| **Liquid Glass Providers Hub & Auto-Sync** | 1-tap Official Repo setup, saved repository auto-sync on launch, 5-step live provider diagnostics (`Catalog -> Search -> Metadata -> Streams -> Playback`), and domain overrides |
| **Pro Subtitle Studio** | Live font size, vertical position offset, text colors, clean outline/glass styles, online subtitle search & local `.srt`/`.vtt`/`.ass` import |
| **Cinema Ticket Stubs & My Ticket Box** | Collectible perforated vintage tickets with uncropped 2:3 poster, star rating, review quote, barcode, verified gold seal, and 1-tap **HD PNG Gallery Save & Share** |
| **Pro Media3 Player** | Voice Boost (Dialogue Enhancer), customizable Skip Intro (`+30s`-`+120s`), Scene Pins, optional OLED-safe Smart Ambient Cinema Glow, gestures, PiP & external player support |
| **Adaptive Poster Glow** | Dynamically extracts rich theme accents from each movie/series poster to tint the details page aura |
| **Mood & Time Picker + Cinema DNA** | Curated recommendations based on your mood & available time, plus 100% offline personal watch stats |
| **Galx Shelf** | Tactile antique bookshelf with wax-seal watched stamps, custom shelves, and direct ticket minting |
| **Smart Provider Auto-Fallback** | Automatically checks backup installed `.js` providers when streams fail or return empty |
| **Offline Downloads & Backup** | HLS & MP4 background caching, local phone video playback, and 1-tap JSON Backup & Restore |

---

## Installation

1. Visit the **[Official GalxPlay Website](https://galxplay.vercel.app/)** or **[GitHub Releases](https://github.com/ahmedsamir25032007-cmyk/GalxPlay/releases/latest)**.
2. Download the latest `GalxPlay-vX.Y.Z-arm64.apk`.
3. Install on any 64-bit Android device running **Android 10 (API 29) or higher**.
4. Open **Me -> Providers & Plugins** and add the **[Official Providers Repository](#quick-setup-unlock-full-providers-recommended)** to unlock the full catalog.

> **Upgrading from v2.0.0+:** Install newer official releases directly over your existing app without losing saved lists, watch history, providers, or settings.

---

## Tech Stack

- **Language & UI:** Kotlin, Jetpack Compose (Material 3)
- **Playback & Offline:** AndroidX Media3 `1.5.1` (ExoPlayer, HLS, OkHttpDataSource, FFmpeg audio decoder, SimpleCache)
- **Provider Engine:** QuickJS (`quickjs-kt`), OkHttp, Jsoup, Gson, Coil
- **Analytics & CI/CD:** Firebase Analytics + GitHub Actions automated unit tests & R8-optimized release-signed APK builds

---

## Disclaimer

GalxPlay is an independent media player and local library organizer. It does not host, upload, or distribute any media content. Users are responsible for any local files or third-party scripts they choose to load.
