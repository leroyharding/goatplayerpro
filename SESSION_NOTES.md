# 🐐 GoatPlayerPRO — Session Handoff Notes
**Session Date**: 2026-08-15  
**Workspace**: `c:\Users\leroy\Desktop\Antigravity apps\GoatPlayerPRO`  
**Dev Server**: `http://localhost:5173` (Node static server on port 5173)

---

## 📁 Project Files

| File | Description |
| :--- | :--- |
| [`index.html`](file:///c:/Users/leroy/Desktop/Antigravity%20apps/GoatPlayerPRO/index.html) | Single-file standalone Smart TV & HTPC streaming application (~5300 lines) |
| [`GoatPlayerPro.md`](file:///c:/Users/leroy/Desktop/Antigravity%20apps/GoatPlayerPRO/GoatPlayerPro.md) | Full architectural & UI design specification |
| [`wishlist.md`](file:///c:/Users/leroy/Desktop/Antigravity%20apps/GoatPlayerPRO/wishlist.md) | GOAT feature roadmap & future feature wishlist |
| [`GoatPlayerPRO.apk`](file:///c:/Users/leroy/Desktop/Antigravity%20apps/GoatPlayerPRO/GoatPlayerPRO.apk) | Standalone release-signed Android TV & Firestick APK (v2.5) |

> [!IMPORTANT]
> **Single-File Constraint**: ALL HTML, CSS, and JavaScript must remain inside `index.html`. Never create separate JS/CSS files.

---

## ✅ Features Completed This Session

### 1. ➕ "Add More" Infinite Pagination Engine
- `getTrending`, `getDiscover`, and `searchTMDB` upgraded to accept a `page` parameter.
- **Home Page Shelves**: Interactive `.load-more-shelf-card` at the end of **Trending Movies** and **Popular Series** horizontal shelves. Function: `loadMoreToShelf()`.
- **Movies & TV Grid Pages**: Centered **"Add More Movies / TV Shows to List"** buttons at the bottom. Function: `loadMoreGridItems()`.
- **Search Results**: **"Add More Search Results"** button below results. Function: `loadMoreSearchResults()`.

### 2. 🔗 Debrid User Account Details & Status Dashboard
- **Functions**: `fetchRDUserInfo()` → `/rest/1.0/user`; `fetchADUserInfo()` → `/v4/user`.
- **Modal Dashboard** (`openDebridModal()`): Shows Avatar, Username, Email, `✓ PREMIUM ACTIVE` badge, Days Remaining, Expiry Date, Fidelity Points (AD only), Refresh button, Disconnect button.
- **Header Status Pills**: `#pill-rd-status` and `#pill-ad-status` dynamically show connected usernames with glowing dots.
- **Disconnect**: `disconnectDebrid()` clears localStorage tokens and resets pills.

### 3. 🏴‍☠️ Debrid Streaming Architecture Skill Integration (SKILL.md)
Following the blueprint in `C:\Users\leroy\.gemini\config\skills\debrid-streaming-app\SKILL.md`:
- **The Pirate Bay (TPB) Scraper**: `scrapeThePirateBay(query, year)` → `https://apibay.org/q.php?q={query}&cat=200`. Constructs magnet URIs with info_hash + open trackers. Dispatched in parallel with Torrentio, NoTorrent, StreamViX, HdHub.
- **AllDebrid v4.1 Recursive Magnet Engine**: `unlockMagnetWithAllDebrid(magnetUri, apiKey)` uploads, polls status, recursively extracts the largest video file via `findLargestAllDebridFile()`, and unlocks.
- **Real-Debrid Torrent Unrestrictor**: `unlockMagnetWithRealDebrid(magnetUri, rdToken)` adds magnet, selects files, and unblocks direct stream links.
- **Automatic Playback Unlocking**: `executeStreamPlayback(stream)` automatically detects magnet/infoHash streams, unlocks them in real time with live toasts, and streams.

### 4. 🎬 Official YouTube Trailer Overlay Player
- **TMDB Endpoint**: `/${type}/${id}/videos` for official video keys (prioritizes Trailer → Teaser → Clip).
- **Modal** (`#modal-trailer`): Glassmorphic overlay with branded YouTube red badge, dynamic title, 16:9 `youtube-nocookie.com/embed/` iframe player (`modestbranding=1&rel=0`).
- **Entry Points**: Home hero banner **"Trailer"** button + Media Details modal **"Watch Trailer"** button.
- **Quick Handoff**: "Stream Full Title" button inside trailer modal triggers `startScrapeForCurrentMedia()`.
- **Lifecycle**: `closeTrailerModal()` unloads iframe immediately to silence background audio.

### 5. 🎮 Gamepad Controller Engine
- **Web Gamepad API**: `navigator.getGamepads()` poll loop via `requestAnimationFrame`.
- **Button Autorepeat & Deadzone**: 0.35 analog stick deadzone to eliminate drift; 320ms initial delay + 130ms repeat rate for D-pad.
- **Button Mappings**: A/Cross (Confirm), B/Circle (Back), X/Square (Watchlist), Y/Triangle (Trailer/Fullscreen), LB/RB (±10s Seek), LT/RT (Volume).
- **Visual Status**: `#pill-gamepad-status` header pill with pulsing green indicator and connection toasts.

### 6. 📱 Standalone Signed APK & TV Display Normalization
- **Android TV / Firestick Signed APK**: Targets Android 5.0 (minSdk 21) to 14 (targetSdk 34) with `LEANBACK_LAUNCHER` intent, TV banner, and custom metallic icon.
- **TV Display Normalization**: Overrode `densityDpi = DENSITY_MEDIUM (160dpi)` in `MainActivity.java` and set default scale to **`100% — Native`** and overscan to **`0% — Full Screen`**.
- **Remote Back Navigation**: Nav history stack with 10-level back-traversal + custom 🐐 **Exit App confirmation dialog** on Home page.

### 7. 🎬 Cinematic Startup Animation Splash Screen
- **Video Asset**: [`intro_splash.mp4`](file:///c:/Users/leroy/Desktop/Antigravity%20apps/GoatPlayerPRO/intro_splash.mp4) (bundled in root and APK assets `apk_build/assets/intro_splash.mp4`).
- **Smooth Fade-Out Transition**: Plays full-screen on launch and automatically fades out smoothly (`0.65s cubic-bezier`) into the preloaded Home catalog.
- **Instant Skip**: Pressing any key on the remote / keyboard or clicking immediately skips the intro and focuses the home shelf.
- **Settings Toggle**: "Cinematic Startup Animation" toggle in Settings (default: ON).

### 8. 🎛️ Live Stream Resolution Filter Pills & Modern TV Stream Cards
- **Live Resolution Filter Pills**: Real-time count badges for `All (count)`, `4K (count)`, `1080p (count)`, `720p (count)`, and `SD (count)` at the top of the Streams modal matching the requested TV UI.
- **Instant Live Filtering**: Selecting any pill filters the stream results on-the-fly with smooth D-pad / remote navigation.
- **TV Card Presentation**: Modern stream cards featuring dedicated left resolution badge box (`4K` violet glow, `1080p` cyan glow, `720p` green, `SD` slate), release title, size/provider, seeds, HDR/SDR format tags, and language flags (`🇵🇱`, `🇬🇧`, `🇫🇷`, `🇩🇪`, `🇪🇸`, `🇮🇹`).

### 9. 🛠️ Zero-Permission In-App OTA Updater
- **Direct Java Background Downloader**: Downloads APK updates directly into private sandbox (`getExternalFilesDir()`), completely eliminating `WRITE_EXTERNAL_STORAGE` permission errors on Fire OS.
- **Dropbox Redirect Engine**: Resolves `dl=1` HTTP 301/302 redirects.
- **Live Progress**: Real-time percentage indicator on update button (`Downloading 15%... 45%... 100%`).
- **Seamless Install**: `StrictMode.VmPolicy` allows clean handoff to the Fire TV package installer.

### 10. 📱 Dynamic Responsive UI Engine (Mobile Phones & Tablets / Pads)
- **Fluid Viewport & Safe Areas**: `100dvh` dynamic height and `env(safe-area-inset-*)` support for notched phones, iPads, and Android tablets.
- **Mobile Bottom Navigation Bar**: Fixed glassmorphic navigation bar (`#mobile-bottom-nav`) with Home, Movies, Series, Live TV, and More tabs on screens `<= 600px`.
- **Mobile Quick Drawer Sheet**: Slide-up modal (`#modal-mobile-menu`) for Collections, History & Debrid, Watchlist, Settings, System Info, and Debrid status on phones.
- **Responsive Media Grids & Shelves**: Auto-adjusting 2-column grid on phones, 3-4 column grid on pads, and multi-column grid on TV with touch momentum scrolling.
- **Mobile Bottom-Sheet Modals**: Media details and streams modals adapt to bottom-sheet dialogs with touch scrolling and auto-wrapping stream cards.
- **Touch Ergonomics & Gestures**: Tactile `:active` button feedback, tap-to-toggle video OSD, and double-tap left/right (±10s seek) on video player.

### 11. 🚀 Progressive Web App (PWA) Engine
- **Web App Manifest (`manifest.json`)**: Configured for standalone mode with dark theme `#06070a`, responsive orientation, and multi-resolution PNG icons (`icon-192.png`, `icon-512.png`, `apple-touch-icon.png`).
- **Service Worker (`sw.js`)**: Fast local caching for the app shell, fonts, and icons with bypass rules for real-time streaming & scraper APIs.
- **Install App Trigger**: Direct "Install App" card in the mobile quick drawer with iOS Safari "Add to Home Screen" instructions and Android Chrome prompt integration.

### 12. 🎛️ Multi-Source, Debrid & Indexer Filter Engine
- **Two-Tier Coordinated Filter Bar**:
  - **Row 1 (Source / Debrid)**: `All Sources`, `⚡ Any Debrid`, `⚡ Real-Debrid`, `⚡ All-Debrid`, `🚀 HdHub Fast`, `🎬 Torrentio`, `🏴‍☠️ ThePirateBay`, `🧲 Torrent P2P`, `NoTorrent`, `StreamViX` with dynamic stream count badges.
  - **Row 2 (Resolution Quality)**: `All Qualities`, `4K UHD`, `1080p FHD`, `720p HD`, `SD` with dynamic resolution counts.
- **Combined Dual-Axis Filtering**: Simultaneously filter by both Source/Debrid and Resolution quality with instant DOM updates.
### 13. 🚀 Seamless External Video Player Engine (VLC, MX Player Pro, Just Player)
- **Direct Native Intent Integration**: Overloaded `@JavascriptInterface` bridge methods (`playInVLC`, `playInMXPlayer`, `playInJustPlayer`, `playInDefaultPlayer`) with Android `startActivity(intent)` flags (`FLAG_ACTIVITY_NEW_TASK | FLAG_GRANT_READ_URI_PERMISSION`).
- **Android 11+ Package Visibility**: Added `<queries>` block in `AndroidManifest.xml` explicitly declaring `org.videolan.vlc`, `com.mxtech.videoplayer.pro`, `com.mxtech.videoplayer.ad`, and `com.brouken.player` for modern Android TV & Fire OS.
- **Direct VideoPlayerActivity Targeting**: Targeted `org.videolan.vlc.gui.video.VideoPlayerActivity` with automatic fallback to generic system chooser.
- **TV Remote Auto-Focus & Key Navigation**: Normalized D-pad keys, OK/Select buttons (`KEYCODE_DPAD_CENTER`, `13`, `23`, `66`), and auto-focused primary action buttons (`btn-details-play`, first stream card in scraper results) for 100% remote navigation.
- **Verified on BlueStacks Emulator**: Tested and verified live on BlueStacks `127.0.0.1:5556` with full-screen VLC playback.

---

## 🛠️ Key Functions Reference

| Function | Purpose |
| :--- | :--- |
| `renderStreamFilterPills(streams)` | Render multi-source & resolution filter pills with live counts |
| `setStreamSourceFilter(sourceId)` | Filter streams by indexer or debrid provider |
| `setStreamResolutionFilter(resId)` | Filter streams by resolution quality |
| `getFilteredStreams()` | Combined multi-axis stream filter resolver |
| `resetAllStreamFilters()` | Reset all active stream filters |
| `initPWAServiceWorker()` | Auto-registers sw.js service worker |
| `triggerPWAInstall()` | Triggers install prompt on phone/tablet |
| `openMobileMenu()` | Open mobile quick drawer bottom sheet |
| `openMobileMenu()` | Open mobile quick drawer bottom sheet |
| `closeMobileMenu()` | Dismiss mobile quick drawer |
| `setupVideoTouchGestures()` | Touch tap & double-tap seek listener |
| `scrapeThePirateBay(query, year)` | TPB apibay.org magnet scraper |
| `findLargestAllDebridFile(filesArray)` | Recursive v4.1 file extractor |
| `unlockMagnetWithAllDebrid(magnet, key)` | AllDebrid v4.1 full unlock pipeline |
| `unlockMagnetWithRealDebrid(magnet, token)` | Real-Debrid torrent unrestrictor |
| `executeStreamPlayback(stream)` | Async - auto-unlocks magnets via Debrid before player |
| `fetchADUserInfo(token)` | Fetch AllDebrid account details |
| `fetchRDUserInfo(token)` | Fetch Real-Debrid account details |
| `openDebridModal(service)` | Show account dashboard modal |
| `disconnectDebrid(service)` | Unlink & clear Debrid token |
| `loadMoreToShelf(type)` | Paginate home shelf cards |
| `loadMoreGridItems(type)` | Paginate movies/TV grid |
| `loadMoreSearchResults()` | Paginate search results |
| `fetchMediaVideos(type, id)` | TMDB /videos endpoint query |
| `playTrailerForMedia(id, type, title)` | Resolve & open YouTube trailer |
| `playTrailerForCurrentMedia()` | Trailer for currently open media |
| `closeTrailerModal()` | Unload iframe + close modal |
| `renderStreamFilterPills(streams)` | Render resolution count pills (`All`, `4K`, `1080p`, `720p`, `SD`) |
| `setStreamResolutionFilter(filterId)` | Instant resolution filter dispatch |
| `renderStreamCardsList(streams)` | Render modern TV stream cards |
| `triggerAppUpdate()` | In-app OTA APK downloader & installer |
| `startSplashScreen()` | Cinematic startup splash video player & fade transition |
| `handleBackAction()` | Central remote back button & exit confirmation |

---

## 📋 GOAT Wishlist — Next Features to Implement

See full details in [`wishlist.md`](file:///c:/Users/leroy/Desktop/Antigravity%20apps/GoatPlayerPRO/wishlist.md). Top recommended picks for the next session:

### 🥇 Highest Priority (P1 — Must-Have GOAT Tier)
1. **OpenSubtitles v3 REST & SubDL Auto-Downloader** — Multi-language .vtt/.srt subtitles with offset sync controls
2. **Binge-Watcher Auto-Next Episode & Skip Intro** — Countdown overlay at 95% episode completion
3. **Multi-Debrid Auto-Failover** — Parallel check RD + AD, route through whichever has instant cache
4. **Trakt.tv Two-Way Scrobbling** — Live watch progress reporting + watchlist sync

### 🥈 High Value (P2 — Superior Experience Tier)
5. **Critic Ratings Matrix** — OMDb / Rotten Tomatoes Tomatometer badges on all media cards
6. **"Surprise Me" Cinema Roulette Wheel** — Animated random movie picker with filters
7. **Night Dialogue Booster** — Web Audio API dynamic range compression for late-night TV

### 🥉 Innovation (P3 — Legendary)
8. **OLED True Black & Theme Engine** — 5 selectable themes including `#000000` OLED mode
9. **Live Sports Event Calendar** — Fixture hub with countdowns and live stream mappings

---

## 🏗️ Architecture Notes
- **TMDB API**: All catalog calls go through `fetchTMDB(endpoint)` which handles key injection + proxy fallback
- **Debrid Auth Storage**: Real-Debrid token → `localStorage: 'rd_access_token'`; AllDebrid token → `localStorage: 'ad_access_token'`
- **D-Pad Nav**: Spatial navigation engine (`navigateFocus`) uses `getVisibleFocusables()` to enumerate focusable elements in the active modal or main page
- **Toasts**: `showToast(message, icon)` — appears bottom-right, auto-dismisses in 3.5s
- **Modals**: `openModal(id)` / `closeModal(id)` track `activeModal` global state for D-pad scope
- **Dev Server**: `node -e "const http = require('http')..."` static file server on port 5173

---

## ▶️ How to Resume Next Session

1. Open `c:\Users\leroy\Desktop\Antigravity apps\GoatPlayerPRO` in workspace.
2. Start the dev server:
   ```powershell
   node -e "const http = require('http'); const fs = require('fs'); const path = require('path'); http.createServer((req, res) => { let fp = '.' + req.url; if (fp === './') fp = './index.html'; const ext = path.extname(fp).toLowerCase(); const mime = {'.html':'text/html','.js':'text/javascript','.css':'text/css','.json':'application/json','.png':'image/png','.jpg':'image/jpg'}; const ct = mime[ext] || 'application/octet-stream'; fs.readFile(fp, (e, c) => { if (e) { res.writeHead(404); res.end('Not Found'); } else { res.writeHead(200, {'Content-Type': ct, 'Access-Control-Allow-Origin': '*'}); res.end(c, 'utf-8'); }}); }).listen(5173, () => console.log('Server running on http://localhost:5173'));"
   ```
3. Open browser at `http://localhost:5173`
4. Refer to [`wishlist.md`](file:///c:/Users/leroy/Desktop/Antigravity%20apps/GoatPlayerPRO/wishlist.md) to pick the next feature to implement.
