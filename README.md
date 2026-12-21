# GalxPlay

**A Liquid Glass Cosmic Android Cinema & Media Player** built with Kotlin, Jetpack Compose, AndroidX Media3 (ExoPlayer), and an extensible QuickJS provider runtime.

[![Official Website](https://img.shields.io/badge/Official_Website-Download_APK-38BDF8?style=for-the-badge)](https://ahmedsamir25032007-cmyk.github.io/GalxPlay/)
[![Latest Release](https://img.shields.io/github/v/release/ahmedsamir25032007-cmyk/GalxPlay?style=for-the-badge&color=F0D084)](https://github.com/ahmedsamir25032007-cmyk/GalxPlay/releases/latest)
[![Android](https://img.shields.io/badge/Android-10%2B_(arm64--v8a)-34D399?style=for-the-badge)](#installation)

---

## Highlights (v2.0.0)

| Feature | What It Does |
| :--- | :--- |
| **Pro Subtitle Studio** | Live font size, vertical position offset, text colors, clean outline/glass styles, online subtitle search & local `.srt`/`.vtt`/`.ass` import |
| **Cinema Ticket Stubs & My Ticket Box** | Collectible perforated vintage tickets with uncropped 2:3 poster, star rating, review quote, barcode, verified gold seal, and 1-tap **HD PNG Gallery Save & Share** |
| **Pro Media3 Player** | Voice Boost (Dialogue Enhancer), customizable Skip Intro (`+30s`–`+120s`), Scene Pins, optional OLED-safe Smart Ambient Cinema Glow, gestures, PiP & external player support |
| **Adaptive Poster Glow** | Dynamically extracts rich theme accents from each movie/series poster to tint the details page aura |
| **Mood & Time Picker + Cinema DNA** | Curated recommendations based on your mood & available time, plus 100% offline personal watch stats |
| **Galx Shelf** | Tactile antique bookshelf with wax-seal watched stamps, custom shelves, and direct ticket minting |
| **Smart Provider Auto-Fallback** | Automatically checks backup installed `.js` providers when streams fail or return empty |
| **Offline Downloads & Backup** | HLS & MP4 background caching, local phone video playback, and 1-tap JSON Backup & Restore |

---

## Installation

1. Visit the **[Official GalxPlay Website](https://ahmedsamir25032007-cmyk.github.io/GalxPlay/)** or **[GitHub Releases](https://github.com/ahmedsamir25032007-cmyk/GalxPlay/releases/latest)**.
2. Download `GalxPlay-v2.0.0-arm64.apk`.
3. Install on any 64-bit Android device running **Android 10 (API 29) or higher**.

> **Upgrading from v1.x debug/beta builds:** Export your data via **Me → Backup & Restore**, uninstall the old debug build, install the official release-signed `v2.0.0`, and restore your backup. All future updates from `v2.0.0` onwards install directly in place.

---

## Tech Stack

- **Language & UI:** Kotlin, Jetpack Compose (Material 3)
- **Playback & Offline:** AndroidX Media3 `1.5.1` (ExoPlayer, HLS, OkHttpDataSource, FFmpeg audio decoder, SimpleCache)
- **Provider Engine:** QuickJS (`quickjs-kt`), OkHttp, Jsoup, Gson, Coil
- **CI/CD:** GitHub Actions automated unit tests + R8-optimized release-signed APK builds

---

## Disclaimer

GalxPlay is an independent media player and local library organizer. It does not host, upload, or distribute any media content. Users are responsible for any local files or third-party scripts they choose to load.
