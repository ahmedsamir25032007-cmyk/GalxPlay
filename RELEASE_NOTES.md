# GalxPlay v__APP_VERSION__ — Milestone 4: Download Auto-Refresh, Full Backup, Deprecated Badges & Provider KV Store

**Permanent Release-Signed APK** (`arm64-v8a`, R8 Optimized, Size: `__APK_SIZE__`) · Build `__COMMIT_SHORT__`

### What's New in v__APP_VERSION__
- **Download Link Auto-Refresh (`403`/`410` Recovery):** Automatically fetches a fresh stream URL from the provider and resumes interrupted downloads when temporary tokens expire mid-transfer.
- **Complete Backup & Restore (`v2`):** Backup JSON now includes your saved provider repositories (`savedRepos`), custom domain overrides, and active provider alongside Saved items, Watch History, Shelf, Scene Pins, Tickets, and Player Settings.
- **Deprecated Provider Badges:** Providers marked `"disabled": true` in a repository now display a clear **DEPRECATED** badge in Providers Hub with 1-tap uninstall and are hidden from new installs.
- **Per-Provider `kvStore`:** Sandboxed persistent key-value storage (`kvStore.get/set/delete/keys/clear`) for `.js` provider scripts to cache session tokens/settings cleanly, with automatic cleanup on uninstall.

### Upgrade Note
Install `GalxPlay-v__APP_VERSION__-arm64.apk` directly over your current GalxPlay app without uninstalling.

**Official Website:** https://galxplay.vercel.app/
