# GalxPlay v__APP_VERSION__ — Search, Offline & Manga Reader Polish

**Permanent Release-Signed APK** (`arm64-v8a`, R8 Optimized, Size: `__APK_SIZE__`) · Build `__COMMIT_SHORT__`

### What's Fixed in v__APP_VERSION__
- **Video Search Source Sheet Upgraded:** Removed manga providers from video Search, added automatic provider logos with smart monogram fallback, and highlighted `18+` providers with a rose `18+` badge.
- **Offline Re-download Fixed:** Tapping `Resume` on missing/wiped offline downloads now cleans up the stale record and starts a real fresh download into protected internal storage, and removed the confusing `Connecting...` prefix on failed cards.
- **3-Tab Manga Details & Smart Sort:** Added `Chapters | Details | More Like This` tabs matching the Movie/Series layout, cleaned raw markdown characters from descriptions, and fixed `Newest / Oldest` chapter sort order.
- **Manga Reader Decoding & Retry Fix:** Forced software decoding with `Size.ORIGINAL` to stop thin-strip page cropping in both Webtoon and RTL modes, and made `Retry Page` bypass Coil's cache for clean redownloads.

### Upgrade Note
Install `GalxPlay-v__APP_VERSION__-arm64.apk` directly over your current GalxPlay app without uninstalling.

**Official Website:** https://galxplay.vercel.app/
