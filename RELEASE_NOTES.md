# GalxPlay v__APP_VERSION__ — Official Release

**Permanent Release-Signed APK** (`arm64-v8a`, R8 Optimized, Size: `__APK_SIZE__`) · Build `__COMMIT_SHORT__`

### What's Fixed in v__APP_VERSION__
- **HLS & Cross-CDN Download Fix (MissAV & All Providers):** Upgraded `GalxDownloadEngine` from `DefaultHttpDataSource` to a per-download **OkHttpDataSource** pipeline so `Referer`, `Origin`, `User-Agent`, and `Accept-Encoding: identity` headers stay attached across every CDN subdomain, redirect, and HLS segment.
- **Working Retry on Failed Downloads:** Fixed a Media3 bug where tapping Resume/Retry on a failed offline download did not re-queue the task.
- **Clear Download Failure Reasons:** Offline cards now display the exact error cause (such as `HTTP 403`, `Stream expired`, or `Connection timed out`) if a server blocks or drops a download.

### Highlighted Feature from v2.4.0
- **In-App APK Downloader & Cosmic Rocket Progress:** Updating from `v2.4.0` to `v__APP_VERSION__` happens completely inside GalxPlay with the animated Cosmic Rocket progress bar and 1-tap Android installer!

### Upgrade Note
Install `GalxPlay-v__APP_VERSION__-arm64.apk` directly over your existing `v2.0.0+` installation without losing your saved list, watch history, providers, or settings.

**Official Website:** https://galxplay.vercel.app/
