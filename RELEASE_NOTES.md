# GalxPlay v__APP_VERSION__ — Official Release

**Permanent Release-Signed APK** (`arm64-v8a`, R8 Optimized, Size: `__APK_SIZE__`) · Build `__COMMIT_SHORT__`

### What's New in v__APP_VERSION__
- **Built-in Private DNS (DNS-over-HTTPS):** Enabled Cloudflare `1.1.1.1` DoH by default across Provider Fetcher, Coil Posters, Media3 Player, and Offline Downloads so ISP-blocked domains work smoothly on mobile data. Switch anytime between **Cloudflare**, **Google**, **AdGuard**, or **System DNS** in **Me → Preferences**.
- **Instant Provider Switching on Slow Networks:** Replaced blocking OkHttp calls and the single-thread QuickJS mutex with cancellable async requests and a 3-permit runtime pool — switching providers now cancels stuck requests immediately instead of hanging.
- **150-Provider Repository Sync Fix:** Raised `MAX_REPO_PROVIDERS` from `25` to `150` with cache-busted manifest syncing so newly added providers (`Atsumaru`, `MangaFreak`, and future additions) sync automatically without silent truncation.
- **Home Memory Cache & Shimmer Skeleton Loader:** Added a 5-minute in-memory Home cache for both Video and Manga Verse (instant back-and-forth switching), fixed Manga cancellation handling, and replaced the home spinner with an animated Liquid Glass shimmer skeleton.

### Upgrade Note
Install `GalxPlay-v__APP_VERSION__-arm64.apk` directly over your current GalxPlay app without uninstalling — then tap **Sync** once inside **MANGA VERSE → Sources** to pull `Atsumaru` and `MangaFreak` (`v1.0.1` HD covers) automatically.

**Official Website:** https://galxplay.vercel.app/
