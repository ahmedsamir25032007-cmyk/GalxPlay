# GalxPlay v__APP_VERSION__ — Official Release

**Permanent Release-Signed APK** (`arm64-v8a`, R8 Optimized, Size: `__APK_SIZE__`) · Build `__COMMIT_SHORT__`

### What's New in v__APP_VERSION__
- **1DM-Grade Direct FileChannel + Work-Stealing Engine:** Rebuilt MP4/MKV offline downloads to write directly to storage across 8 independent parallel connections with dynamic work-stealing — completely eliminating Media3 cache stalls and unlocking full Wi-Fi / 5G speeds with exact pause/resume and direct local playback.
- **Instant Live Speed Meter:** Fixed `Calculating speed...` stalls for both direct MP4/MKV and HLS downloads with a real-time rolling speed tracker that updates within 1 second.
- **Smart 1× Fastest Queue + Slot Selector:** Defaults to 1 active download at a time for peak speed, with an optional `1× / 2× / 3×` slot switcher on the Offline screen and a clean dismissible speed tip when switching to multi-slot mode.
- **Download-Optimized Server Ranking (`isDownload`):** Passes `isDownload: true` to providers when fetching download links, sorts fast direct CDN servers first, and highlights them with a subtle **Fastest** badge alongside file size.

### Upgrade Note
Install `GalxPlay-v__APP_VERSION__-arm64.apk` directly inside GalxPlay using the Cosmic Rocket updater without losing your saved list, offline downloads, watch history, or providers.

**Official Website:** https://galxplay.vercel.app/
