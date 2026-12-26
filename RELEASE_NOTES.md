# GalxPlay v__APP_VERSION__ — Built-in Cloudflare Verification Popup

**Permanent Release-Signed APK** (`arm64-v8a`, R8 Optimized, Size: `__APK_SIZE__`) · Build `__COMMIT_SHORT__`

### What's New in v__APP_VERSION__
- **Automatic Cloudflare Verification Popup:** Whenever any provider (such as MissAV search) hits a Cloudflare `403 / Just a moment...` challenge, GalxPlay now opens a sleek Liquid Glass WebView verification dialog.
- **Auto-Close & Cookie Caching:** As soon as you complete the check and `cf_clearance` is issued, the popup closes automatically, caches the clearance cookie + User-Agent for 25 minutes per domain, and immediately retries your request.

### Upgrade Note
Install `GalxPlay-v__APP_VERSION__-arm64.apk` directly over your current GalxPlay app without uninstalling.

**Official Website:** https://galxplay.vercel.app/
