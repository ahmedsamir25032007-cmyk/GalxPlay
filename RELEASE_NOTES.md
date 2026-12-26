# GalxPlay v__APP_VERSION__ — Stability & Polish Release

**Permanent Release-Signed APK** (`arm64-v8a`, R8 Optimized, Size: `__APK_SIZE__`) · Build `__COMMIT_SHORT__`

### What's Fixed in v__APP_VERSION__
- **Cold-Start Empty Home Fixed:** Restored serialized QuickJS execution (`Mutex`) alongside cancellable OkHttp requests and removed duplicate startup DNS initialization so the home feed loads cleanly on first launch without needing a manual reload.
- **Protected Offline Downloads & Ghost File Detection:** Moved offline video storage into private internal app storage (`filesDir/galx_downloads`) so system cache cleaners cannot wipe downloads, and added disk verification so deleted/wiped items never show fake `READY` status or mismatched storage size.
- **Manga Reader Webtoon Fix:** Bypassed external image proxy for Referer-protected manga sources (including Atsumaru), expanded Coil's per-host HTTP dispatcher (`12` concurrent requests), and preserved real page aspect ratios so Webtoon pages never crop into thin strips.
- **Provider Logos, Quick Filter Chips & Clean Badges:** Added automatic domain logo loading with smart monogram fallback across Home Switcher, Providers Hub & Manga Sources, moved `All / India / Anime / Global` chips into the main filter bar, tagged HDPlay4u/PvrPlay as `India`, and compacted `Official` repo badges to prevent text truncation.

### Upgrade Note
Install `GalxPlay-v__APP_VERSION__-arm64.apk` directly over your current GalxPlay app without uninstalling.

**Official Website:** https://galxplay.vercel.app/
