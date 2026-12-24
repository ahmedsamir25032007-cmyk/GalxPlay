# GalxPlay v__APP_VERSION__ — Official Release

**Permanent Release-Signed APK** (`arm64-v8a`, R8 Optimized, Size: `__APK_SIZE__`) · Build `__COMMIT_SHORT__`

### What's New in v__APP_VERSION__
- **Turbo Multi-Thread Download Engine (HLS & Direct MP4/MKV):** Upgraded offline downloads with 6-thread parallel HLS segment prefetching and 6-connection multi-part HTTP Range streaming into Media3's offline cache — boosting speeds 3–6x while keeping full pause/resume and offline playback compatibility.
- **3 Simultaneous Downloads + Tuned Connection Pool:** Increased parallel download slots to 3 with a tuned OkHttp keep-alive pool (`maxRequestsPerHost = 24`) and automatic single-thread fallback on rate-limited servers.
- **Clean Batch Episode Download:** Tap **Select** inside the *Download Episodes* sheet for any web series to pick multiple episodes, choose a preferred quality (`Best / 1080p / 720p / 480p`), and queue them all in one tap without cluttering the details screen.
- **Faster Auto-Update Checks:** Reduced the background home update popup check cooldown from 6 hours to 30 minutes.

### Upgrade Note
Install `GalxPlay-v__APP_VERSION__-arm64.apk` directly inside GalxPlay using the Cosmic Rocket updater (from `v2.4.0+`) without losing your saved list, offline downloads, watch history, or providers.

**Official Website:** https://galxplay.vercel.app/
