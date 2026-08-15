# 🐐 GoatPlayerPRO — Ultimate "GOAT" Feature Wishlist

A curated, architectural roadmap of next-generation features, enhancements, and innovations designed to elevate **GoatPlayerPRO** into the undisputed **Greatest Of All Time (GOAT)** streaming and HTPC/Smart TV application.

---

## 🎯 Executive Summary & Priority Matrix

| Tier | Focus Area | High-Level Impact |
| :--- | :--- | :--- |
| **P1 — Must-Have GOAT Tier** | Subtitles, Auto-Next, Multi-Debrid Failover, Trakt.tv Sync | Core streaming essentials that match or beat Netflix/Stremio |
| **P2 — Superior Experience Tier** | AI Recommendations, OpenSubtitles v3, Theme Engine, Ambient Glow | Visual prestige and intuitive ease of use |
| **P3 — Legendary Innovation Tier** | Multi-View PiP, Live Sports Hub, Gamepad Engine, Android TV Channels | Cutting-edge TV ecosystem dominance |

---

## 🚀 1. Playback, Video & Audio Engine Superpowers

### 1.1 🌐 OpenSubtitles v3 REST & SubDL Auto-Downloader
- **Feature**: Integrate OpenSubtitles REST API v3 and SubDL into the video player OSD.
- **Why It's GOAT**: Automatically detect media IMDb ID and query multi-language subtitle tracks (`.vtt` / `.srt`).
- **Capabilities**:
  - Auto-fetch top-rated matching subtitles.
  - Manual Subtitle Search modal directly from the TV remote.
  - Subtitle Timing Offset Sync (`+` / `-` 50ms buttons on OSD) to fix out-of-sync audio.
  - Subtitle Customization: Adjust font size (Small/Medium/Large/Extra), outline glow, text color (White/Yellow/Cyan), and semi-transparent background box.

### 1.2 ⏭️ Binge-Watcher Auto-Next Episode & Skip Intro
- **Feature**: Automatic TV episode progression with countdown overlay.
- **Why It's GOAT**: When an episode reaches 95% completion or end credits:
  - Display a sleek countdown card in the bottom-right: *"Next Episode: S01E03 in 5s... Press Enter to Play Now"*.
  - Automatically queries the multi-indexer scraper for the next episode in the background for zero-buffer transitions.
  - Optional "Skip Intro / Recap" (configurable +85s skip button on remote).

### 1.3 🎚️ Multi-Track Audio Selector & Night Dialogue Booster
- **Feature**: In-player audio track selector with dynamic range compression.
- **Why It's GOAT**:
  - Web browsers often suffer from quiet dialogue and deafening action scenes.
  - **Dialogue Booster / Night Mode**: Web Audio API compressor filter boosting vocal frequencies (`1kHz - 4kHz`) and leveling explosions.
  - Switch between multi-language audio tracks when streaming direct HLS/MP4 feeds.

### 1.4 ⚡ Playback Speed Control & Quick-Seek Matrix
- **Feature**: Variable playback rates (`0.75x`, `1.0x`, `1.25x`, `1.5x`, `2.0x`) with pitch correction.
- **Feature**: Configurable D-Pad seek jumps (e.g. Left/Right = 10s, Up/Down = 60s or Chapter markers).

---

## 🛡️ 2. Debrid Ecosystem & Scraper Innovations

### 2.1 🔄 Multi-Debrid Auto-Failover & Parallel Resolver
- **Feature**: Seamless fallback between multiple Debrid providers.
- **Why It's GOAT**:
  - If a user has both Real-Debrid and All-Debrid connected, the app checks both in parallel.
  - If a torrent is un-cached on Real-Debrid but cached on All-Debrid (or vice versa), the app automatically routes through the cached provider with zero manual intervention.

### 2.2 ☁️ Support Additional Debrid Providers
- **TorBox.app API**: Unmetered Usenet + Torrent debrid support with streaming endpoints.
- **Premiumize.me API**: High-capacity cloud debrid and cloud torrent cache.
- **Debrid-Link.fr**: Affordable European debrid provider integration.

### 2.3 📂 Debrid Cloud Torrent Manager & Magnet Sideload Modal
- **Feature**: Dedicated "My Cloud Torrents" dashboard.
- **Why It's GOAT**:
  - Browse all active torrents currently downloading or completed on your Real-Debrid / All-Debrid accounts.
  - "Paste Magnet Link" modal: Paste any custom magnet or `.torrent` file and stream it immediately without needing it to exist on TMDB.
  - Shows cloud quota, transfer speeds, and downloaded percentage.

### 2.4 🎯 Smart Stream Filtering & Custom Regex Rules
- **Feature**: User-configurable stream blacklist and priority rules in Settings.
- **Capabilities**:
  - Toggle: *"Exclude CAM / TeleSync / HD-TS releases"*.
  - Toggle: *"Prioritize HDR10+ / Dolby Vision (DV)"*.
  - Filter: *"Blacklist audio dub languages"* (e.g. filter out non-English / dubbed release groups).
  - "Instant Play / Auto-Play Best": Click a movie poster, and the app instantly plays the highest-rated 4K/1080p stream without opening the stream picker.

---

## 🤖 3. AI & Smart Discovery Engine

### 3.1 🧠 AI Semantic "Vibe & Mood" Movie Finder
- **Feature**: Natural language cinematic search powered by AI.
- **Why It's GOAT**:
  - Instead of standard title search, users can search:
    - *"Dark cyberpunk thrillers with synthwave soundtracks like Blade Runner"*
    - *"Mind-bending 90s psychological thrillers with a plot twist"*
    - *"Cozy feel-good Sunday afternoon animations"*
  - Returns curated TMDB collections and ranked recommendation carousels.

### 3.2 🎰 "Surprise Me" Cinema Roulette Wheel
- **Feature**: Interactive random picker button on the Home banner and sidebar.
- **Why It's GOAT**:
  - Resolves "What should we watch tonight?" fatigue.
  - Filters by genre / rating (e.g. *"Pick a Sci-Fi movie > 7.5 on IMDb"*) and spins an animated visual reel with sound effects before opening the winner.

### 3.3 🌈 Dynamic Ambient TV Screen Glow (Ambilight Mode)
- **Feature**: Real-time ambient reactive backdrop lighting.
- **Why It's GOAT**:
  - Canvas-based edge color extraction that projects dynamic, glowing blurred halos around the TV screen edges matching the predominant color of the playing video.

---

## 🎮 4. TV Remote, Gamepad & HTPC Ergonomics

### 4.1 🕹️ Gamepad & Controller Engine
- **Feature**: Full Gamepad API integration (`navigator.getGamepads`).
- **Why It's GOAT**:
  - Plug-and-play support for Xbox, PlayStation (DualSense), 8BitDo, and Android TV game controllers.
  - Left stick / D-pad for spatial navigation, `A`/`X` for Select, `B`/`Circle` for Back, `LB`/`RB` for fast seek, `RT`/`LT` for volume.

### 4.2 ⌨️ Built-in Virtual TV Keyboard
- **Feature**: TV-friendly on-screen QWERTY / Alphabetical keyboard grid for remote controls.
- **Why It's GOAT**:
  - Eliminates awkward browser virtual keyboard popups on Android TV / Fire TV.
  - Features predictive search suggestions, voice input button, and backspace shortcut.

### 4.3 🎨 Customizable Theme Engine & OLED True Black
- **Themes**:
  - **Cosmic Violet** (Default signature style)
  - **OLED Pitch Black** (Zero-glow true `#000000` canvas for LG/Sony OLED TVs)
  - **Cyberpunk Cyan** (Electric blue and neon pink accents)
  - **Emerald Matrix** (Deep green and obsidian)
  - **Crimson Cinema** (Classic Netflix/Cinema red and dark charcoal)

### 4.4 🗂️ Customizable Home Screen Shelves
- **Feature**: Reorderable & customizable home layout.
- **Capabilities**:
  - Users can enable/disable/reorder shelves: Continue Watching, Trending Today, Top Sci-Fi, Stremio Box Sets, All-Debrid Cloud, IPTV Favorite Channels, Anime Trending.

---

## 📊 5. Tracking, Metadata & Social Integrations

### 5.1 🔄 Trakt.tv Two-Way Scrobbling & Watchlist Sync
- **Feature**: Trakt.tv OAuth integration.
- **Why It's GOAT**:
  - **Live Scrobbling**: Automatically reports playback progress to Trakt.tv when watching.
  - **Two-Way Watchlist Sync**: Imports and exports watchlists between Trakt, Letterboxd, and GoatPlayerPRO.
  - **Episode Checkmarks**: Displays green watched checkmarks on TV season episode lists.

### 5.2 🏆 Critic Ratings Matrix (IMDb, Rotten Tomatoes, Metacritic, Letterboxd)
- **Feature**: Live multi-source rating badges on all media cards and details pages.
- **Why It's GOAT**:
  - Aggregates IMDb score (`8.6/10`), Rotten Tomatoes Tomatometer (`94%`), Audience Score (`91%`), and Metacritic (`88/100`) via OMDb / RapidAPI.

### 5.3 🎬 Official YouTube Trailer Overlay Player
- **Feature**: "Watch Trailer" button inside Media Details.
- **Why It's GOAT**:
  - Uses TMDB `/videos` endpoint to fetch 4K/1080p official trailers and plays them in a glassmorphic modal with zero ads before deciding to stream.

### 5.4 ⛩️ Dedicated Anime Engine (AniList & Kitsu metadata + SubsPlease scrapers)
- **Feature**: Anime category with Japanese romanji/kanji titles, episode fillers tagger, and dedicated anime release group scrapers.

---

## 📡 6. Live TV, Sports Hub & Multi-View Matrix

### 6.1 ⚽ Live Sports Calendar & Event Hub
- **Feature**: Dedicated Sports page aggregating live upcoming sporting matches (Football, Basketball, UFC, F1, Tennis, Boxing).
- **Why It's GOAT**:
  - Displays match countdowns, team logos, tournament badges, and maps direct live stream feeds to the fixtures.

### 6.2 🖼️ Picture-in-Picture (PiP) & Dual Multi-View
- **Feature**: Watch a live news/sports channel in a floating bottom-right window while browsing movies or checking EPG schedules.

### 6.3 📻 Global Live Radio Matrix (30,000+ Stations)
- **Feature**: Powered by `radio-browser.info` API.
- **Why It's GOAT**:
  - Listen to worldwide Lo-Fi, Jazz, Synthwave, Rock, and FM stations with an animated audio frequency visualizer on the TV screen.

---

## 📱 7. Android TV Native Bridge & Ecosystem Integration

### 7.1 📺 Android TV Home Screen "Watch Next" / Channels Integration
- **Feature**: Exposes GoatPlayerPRO continue watching items to the Android TV launcher row so users can resume playback directly from the TV home screen.

### 7.2 🎙️ Google Assistant Voice Search Bridge
- **Feature**: Pressing the microphone button on the Android TV remote feeds search queries directly into GoatPlayerPRO's search input.

### 7.3 ⚡ Hardware Bitstreaming (Dolby Atmos & Dolby Vision via Native Intent)
- **Feature**: Enhanced intent flags (`android.intent.extra.START_PLAYBACK`) ensuring 100% loss-free TrueHD Atmos and DTS:X passthrough to AV receivers via VLC/JustPlayer.

---

## 📋 Summary Table of Recommended Implementation Phases

```
Phase 1: Subtitles & Binge-Watching
├── OpenSubtitles v3 / SubDL integration
├── Subtitle offset (+/- 50ms)
└── Auto-Next episode countdown overlay

Phase 2: Advanced Debrid & Multi-Source
├── Multi-Debrid auto-failover (RD <-> AD)
├── TorBox & Premiumize integration
└── Magnet sideload & cloud manager

Phase 3: Trakt.tv & Rating Aggregators
├── Trakt.tv live scrobbling & watchlist sync
├── OMDb / Rotten Tomatoes / IMDb scores
└── Embedded YouTube trailer player

Phase 4: HTPC & UI Polish
├── Gamepad controller support
├── OLED True Black & Cyberpunk themes
└── Live Sports schedule hub & Picture-in-Picture
```
