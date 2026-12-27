# GalxPlay v__APP_VERSION__ — Player UX, Enhance & Auto-Skip Accuracy Fixes

**Permanent Release-Signed APK** (`arm64-v8a`, R8 Optimized, Size: `__APK_SIZE__`) · Build `__COMMIT_SHORT__`

### What's Fixed in v__APP_VERSION__
- **Moved Video Enhance to Top-Right Bar:** Frees up the bottom control bar so the **Episodes** button is always completely visible.
- **Fixed In-Player Enhance Switching:** Placed the Video Enhance side panel above the backdrop scrim with instant `TextureView` invalidation and safe surface handoff so presets switch smoothly right inside the player.
- **Fixed Wrong Skip Intro Matches:** Prevented live-action shows from querying anime databases (Kitsu/AniSkip), added strict title matching, automatic Cinemeta `imdbId` resolution for TheIntroDB, and `imdbId` persistence in Watch History.
- **Smart Auto-Skip Opt-In:** Smart Auto-Skip now defaults to **OFF** in Player Settings so users can enable it whenever they want.

### Upgrade Note
Install `GalxPlay-v__APP_VERSION__-arm64.apk` directly over your current GalxPlay app without uninstalling.

**Official Website:** https://galxplay.vercel.app/
