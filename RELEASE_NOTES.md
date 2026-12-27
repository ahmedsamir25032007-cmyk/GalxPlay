# GalxPlay v__APP_VERSION__ — HTTP/2 103 Early Hints Fix for Cloudflare Popup

**Permanent Release-Signed APK** (`arm64-v8a`, R8 Optimized, Size: `__APK_SIZE__`) · Build `__COMMIT_SHORT__`

### What's Fixed in v__APP_VERSION__
- **Fixed Missing Cloudflare Popup on HTTP/2 103 Hosts:** Works around OkHttp 4.12.0 returning empty `103 Early Hints` responses by automatically retrying over `HTTP/1.1`, so Cloudflare `403` challenges (such as MissAV search) immediately trigger the built-in verification popup.

### Upgrade Note
Install `GalxPlay-v__APP_VERSION__-arm64.apk` directly over your current GalxPlay app without uninstalling.

**Official Website:** https://galxplay.vercel.app/
