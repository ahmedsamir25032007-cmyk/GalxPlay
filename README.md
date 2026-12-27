<div align="center">

<img src="docs/favicon.svg" alt="GalxPlay Logo" width="96" />

# GalxPlay

**A Liquid Glass Cosmic Android Cinema, Anime & Manga Player**  
*Kotlin · Jetpack Compose · AndroidX Media3 · Modular QuickJS Runtime*

<p>
  <a href="https://galxplay.vercel.app/"><img src="https://img.shields.io/badge/Official_Website-Download_APK-38BDF8?style=for-the-badge" alt="Official Website" /></a>
  <a href="https://github.com/ahmedsamir25032007-cmyk/GalxPlay/releases/latest"><img src="https://img.shields.io/github/v/release/ahmedsamir25032007-cmyk/GalxPlay?style=for-the-badge&color=F0D084" alt="Latest Release" /></a>
  <a href="https://github.com/ahmedsamir25032007-cmyk/galxplay-providers"><img src="https://img.shields.io/badge/Official_Providers-Add_Repo-A78BFA?style=for-the-badge" alt="Official Providers" /></a>
  <img src="https://img.shields.io/badge/Android-10%2B_(arm64--v8a)-34D399?style=for-the-badge" alt="Android 10+" />
</p>

<p>
  <a href="https://github.com/ahmedsamir25032007-cmyk/GalxPlay/releases"><img src="https://img.shields.io/github/downloads/ahmedsamir25032007-cmyk/GalxPlay/total?style=flat-square&color=38BDF8&label=Total%20Downloads" alt="Downloads" /></a>
  <img src="https://img.shields.io/badge/Kotlin-Jetpack_Compose-7F52FF?style=flat-square" alt="Kotlin & Compose" />
  <img src="https://img.shields.io/badge/Media3-ExoPlayer_1.5.1-34D399?style=flat-square" alt="Media3" />
  <img src="https://img.shields.io/badge/Engine-QuickJS_Sandbox-F59E0B?style=flat-square" alt="QuickJS" />
</p>

[Quick Setup](#-quick-setup-unlock-full-providers) · [Screenshots](#-screenshots) · [Features](#-feature-highlights) · [Installation](#-installation) · [Tech Stack](#-tech-stack)

</div>

---

> [!IMPORTANT]
> **Required First Step After Installing GalxPlay:** GalxPlay is a modular player that includes only minimal built-in sources. **Without adding the Official Provider Repository, most movies, series, anime, and manga sources will not appear.** Complete the 10-second setup below right after installing.

---

## ⚡ Quick Setup: Unlock Full Providers

### Option 1 — 1-Tap Setup *(Recommended)*
1. Open **GalxPlay** → **Me** → **Providers & Plugins**.
2. Tap **1-Tap Add Repo** on the highlighted **Unlock Full Catalog** banner at the top.
3. Wait a few seconds while all official SFW sources sync automatically.

### Option 2 — Manual Repository URL
Copy and paste this `repo.json` link into **Me → Providers & Plugins → `+ Add Repo`**:

```text
https://raw.githubusercontent.com/ahmedsamir25032007-cmyk/galxplay-providers/main/repo.json
```

GalxPlay automatically checks and updates installed providers in the background on launch — see the full catalog in **[galxplay-providers](https://github.com/ahmedsamir25032007-cmyk/galxplay-providers)**.

---

## 📸 Screenshots

<div align="center">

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
</table>

<br />

<p align="center">
  <img src="docs/screenshots/07-player-hud.jpg" alt="Pro Player HUD" width="760" /><br />
  <sub><b>Pro Player HUD</b> — Media3 Player with GPU Video Enhance, Voice Boost, Skip Intro & Pro Subtitles</sub>
</p>

<br />

<p align="center">
  <img src="docs/screenshots/08-downloads.jpg" alt="Offline Downloads" width="260" /><br />
  <sub><b>Turbo Offline Downloads</b> — Multi-threaded HLS & MP4 Caching with Auto-Refresh Recovery</sub>
</p>

</div>

---

## ✨ Feature Highlights

<table>
  <tr>
    <td width="50%" valign="top">
      <h3>🎬 Pro Media3 Player</h3>
      <ul>
        <li><b>Lightweight GPU Video Enhance:</b> Instant presets (<code>Original</code>, <code>Cinema</code>, <code>Vivid</code>, <code>Night</code>, <code>Warm</code>) right from the player bar.</li>
        <li><b>Smart Auto-Skip & Manual Skip:</b> Opt-in intro/outro detection (AniSkip &amp; TheIntroDB) alongside customizable <code>+30s</code>–<code>+120s</code> skip.</li>
        <li><b>Voice Boost &amp; Pro Subtitles:</b> Dialogue enhancer, live font sizing, vertical offset, styles, online subtitle search &amp; local <code>.srt</code>/<code>.vtt</code>/<code>.ass</code> import.</li>
        <li><b>Scene Pins, Gestures &amp; PiP:</b> Save favorite timestamps, OLED-safe Smart Ambient Cinema Glow, SW/HW audio toggle &amp; external player launch.</li>
      </ul>
    </td>
    <td width="50%" valign="top">
      <h3>🧩 Modular QuickJS Engine</h3>
      <ul>
        <li><b>Liquid Glass Providers Hub:</b> 1-tap Official Repo setup, auto-sync on launch, region filters &amp; 5-step live diagnostics (<code>Catalog → Search → Metadata → Streams → Playback</code>).</li>
        <li><b>Smart Auto-Fallback:</b> Automatically checks backup installed providers if a stream fails or returns empty.</li>
        <li><b>Custom Domain Overrides &amp; Deprecated Badges:</b> Override mirrors per provider in-app and cleanly uninstall deprecated sources in 1 tap.</li>
        <li><b>Sandboxed <code>kvStore</code>:</b> Isolated per-provider persistent storage for session tokens &amp; settings with automatic cleanup on uninstall.</li>
      </ul>
    </td>
  </tr>
  <tr>
    <td width="50%" valign="top">
      <h3>📚 Manga Verse &amp; Offline Engine</h3>
      <ul>
        <li><b>Dedicated Manga Verse:</b> Smooth vertical/paged manga reader with AniList metadata enrichment and strict 18+ Vault isolation.</li>
        <li><b>Turbo Offline Downloads:</b> Multi-threaded HLS &amp; direct MP4/MKV caching, Wi-Fi-only toggle &amp; local phone video playback.</li>
        <li><b>Download Auto-Refresh:</b> Automatically fetches a fresh stream URL and resumes interrupted downloads if temporary links expire (<code>HTTP 403/410</code>).</li>
        <li><b>Built-In Private DNS (DoH):</b> Fast encrypted DNS routing to bypass ISP blocks smoothly.</li>
      </ul>
    </td>
    <td width="50%" valign="top">
      <h3>🎟️ Cosmic Cinema Experiences</h3>
      <ul>
        <li><b>Cinema Ticket Stubs &amp; Ticket Box:</b> Collectible perforated vintage tickets with 2:3 poster, star rating, review quote, gold seal &amp; 1-tap <b>HD PNG Share</b>.</li>
        <li><b>Galx Shelf:</b> Tactile antique bookshelf with wax-seal watched stamps, custom shelves &amp; direct ticket minting.</li>
        <li><b>Adaptive Glow, Mood Picker &amp; Cinema DNA:</b> Dynamic poster-tinted auras, mood/time recommendations &amp; 100% offline watch analytics.</li>
        <li><b>Complete Backup &amp; Restore (<code>v2</code>):</b> 1-tap JSON export/import covering Saved, History, Shelf, Pins, Tickets, Settings, Saved Repos &amp; Domain Overrides.</li>
      </ul>
    </td>
  </tr>
</table>

---

## 📲 Installation

1. Visit the **[Official GalxPlay Website](https://galxplay.vercel.app/)** or **[GitHub Releases](https://github.com/ahmedsamir25032007-cmyk/GalxPlay/releases/latest)**.
2. Download the latest `GalxPlay-vX.Y.Z-arm64.apk`.
3. Install on any 64-bit Android device running **Android 10 (API 29) or higher**.
4. Open **Me → Providers & Plugins** and add the **[Official Providers Repository](#-quick-setup-unlock-full-providers)** to unlock the full catalog.

> [!TIP]
> **Upgrading from v2.0.0+:** Install newer official releases directly over your existing app without uninstalling — all saved lists, watch history, shelf, tickets, providers, and settings stay intact.

---

## 🛠️ Tech Stack

| Layer | Technologies |
| :--- | :--- |
| **Language & UI** | Kotlin, Jetpack Compose (Material 3), Custom Liquid Glass Cosmic Design System |
| **Playback & Offline** | AndroidX Media3 `1.5.1` (ExoPlayer, HLS, OkHttpDataSource, FFmpeg Audio Decoder, SimpleCache, Multi-threaded Turbo Downloaders) |
| **Provider Runtime** | QuickJS (`quickjs-kt`), OkHttp + Private DoH DNS, Jsoup, Gson, Coil |
| **CI/CD & Quality** | GitHub Actions automated JVM unit test suite + R8-optimized permanent release-signed `arm64-v8a` APK builds |

---

## ⚖️ Disclaimer

GalxPlay is an independent media player and local library organizer. It does not host, upload, or distribute any media content. Users are solely responsible for any local files or third-party scripts they choose to load.

---

<div align="center">

**[Official Website](https://galxplay.vercel.app/)** · **[Latest Release](https://github.com/ahmedsamir25032007-cmyk/GalxPlay/releases/latest)** · **[Official Providers Repo](https://github.com/ahmedsamir25032007-cmyk/galxplay-providers)**

</div>
