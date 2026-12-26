# GalxPlay v__APP_VERSION__ — Isolated Manga Reader, Top Switcher & Search History

**Permanent Release-Signed APK** (`arm64-v8a`, R8 Optimized, Size: `__APK_SIZE__`) · Build `__COMMIT_SHORT__`

### What's New & Fixed in v__APP_VERSION__
- **Isolated Manga Reader ImageLoader:** Manga Reader now runs on its own dedicated `OkHttpClient` (`18s` strict call timeout, `4` concurrent requests per host) and immediately cancels all pending page requests on exit—permanently preventing slow manga galleries (like Hentaiser) from stalling for 1 minute or blanking out Home/Saved posters.
- **Genre-Based `More Like This` Fallback:** When AniList has no match (such as 18+ or niche doujinshi), `More Like This` automatically fetches clickable similar titles from the active manga provider using the title's genre/tags.
- **Manga Verse Top-Bar Provider Switcher:** Replaced the horizontal source chips row with a sleek top-bar dropdown switcher (`● SOURCE ⌄`) matching the Video Home screen.
- **Manga Search History:** Added persistent `Recent Searches` with one-tap search, individual remove (`×`), and `Clear All`.

### Upgrade Note
Install `GalxPlay-v__APP_VERSION__-arm64.apk` directly over your current GalxPlay app without uninstalling.

**Official Website:** https://galxplay.vercel.app/
