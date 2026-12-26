# GalxPlay v__APP_VERSION__ — AniList Manga Metadata & Image Stability

**Permanent Release-Signed APK** (`arm64-v8a`, R8 Optimized, Size: `__APK_SIZE__`) · Build `__COMMIT_SHORT__`

### What's New & Fixed in v__APP_VERSION__
- **AniList Manga Metadata (Free, No API Key):** Manga Details now automatically fetches AniList ratings (`★`), publication status, volume count, and real **More Like This** recommendations.
- **Fixed App-Wide Poster Freeze & Slow Manga Pages:** Replaced unbounded `Size.ORIGINAL` software decoding with safe `1440x4096` downsampling and balanced Coil concurrency (`maxRequestsPerHost = 6`), eliminating 10–30s poster blank-outs and Hentaiser/Atsumaru stalls.
- **Automatic Page Retry:** Manga Reader now automatically retries transient CDN page drops once after 900ms before showing the manual `Retry Page` button.

### Upgrade Note
Install `GalxPlay-v__APP_VERSION__-arm64.apk` directly over your current GalxPlay app without uninstalling.

**Official Website:** https://galxplay.vercel.app/
