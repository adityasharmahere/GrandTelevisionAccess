# GTA V — Grand Television Access 5 (Android TV)

> A dark-mode, remote-first Android TV streaming showcase built with Jetpack Compose for TV, Media3 ExoPlayer, Room, Hilt, TMDB v3 API, and a custom iOS/tvOS-inspired **Liquid Glass** UI engine (`Haze` real-time backdrop blur + AGSL specular shaders).

---

## Table of Contents
- [Project Overview & Key Features](#project-overview--key-features)
- [Application Screenshots](#application-screenshots)
- [Technology Stack & Dependencies](#technology-stack--dependencies)
- [Prerequisites & Setup Instructions](#prerequisites--setup-instructions)
- [TMDB API Key Configuration](#tmdb-api-key-configuration)
- [Build & Installation Instructions](#build--installation-instructions)
- [TV Remote (D-Pad) Navigation](#tv-remote-d-pad-navigation)
- [Known Limitations & Unverified Features](#known-limitations--unverified-features)

---

## Project Overview & Key Features

**GTA V (Grand Television Access 5)** is an Android TV (`LEANBACK_LAUNCHER`) application designed for 1080p/4K living-room displays, combining native TV D-Pad ergonomics with frosted glassmorphism and spring-physics animations.

### Branding & Visual Identity
- **Animated Custom Splash Screen:** Fullscreen animated artwork (`splash_rexomi_gtav.jpg`) with smooth fade-in and subtle Ken Burns zoom on every launch (tap or press `OK` / `Enter` to skip).
- **Android TV Launcher Banner & App Icons:** Dedicated 16:9 `android:banner` (`tv_banner.jpg`) for the Android TV Home / Apps launcher and adaptive square/round launcher icons.
- **Strict Dark Mode:** Enforces an OLED Obsidian dark theme (`#04060A`) across every screen with zero light theme.
- **Liquid Glass UI System:** Real-time `Haze` backdrop blur, dual-layer specular rim highlights, and AGSL curved-dome lens refraction on API 33+.

### Local Profiles (No Account Required)
- **Profile Selector on Every Launch:** Displays gamified circular profile medallions (`Michael`, `Franklin`, `Trevor` seeded automatically on first launch) plus a `Recruit Player` flow to create or delete local profiles.
- **Per-Profile Isolation:** Each profile maintains its own **My List** watchlist and **Continue Watching** playback progress inside a local Room SQLite database.

### Live TMDB Integration & Discovery
- **Home Feed Rows:** Auto-cycling 5-title Hero Spotlight carousel, **Continue Watching**, **Curated Genres**, **My List**, **Trending Today**, **Trending This Week**, **Latest Movies (Now Playing)**, **Popular Movies**, **Popular TV Shows (Acclaimed Series)**, **Ongoing TV Series**, **Airing Today**, **Upcoming Movies**, **Top Rated**, and **Personalized Recommendations**.
- **Search & Multi-Filter Discovery:** Real-time TMDB multi-search and `/discover` filtering by **Media Type** (`All`, `Movies`, `Series`), **Minimum Rating** (`7.5+`), **Sort Order** (`Popularity`, `Top Rated`, `Newest`), and **Genre**, plus 1-click trending search chips for effortless TV remote testing.
- **Rich Title Details:** Full backdrop art, synopsis, TMDB star rating, release date, runtime/season count, genre capsules, **Top Billed Cast**, **Seasons & Episodes** selector, **Watchlist** toggle, **Resume / Start Over** controls, and **More Like This** recommendations.
- **Resilient Error Handling:** Built-in `FallbackCatalog` ensures browsing, details, seasons, episodes, and search remain functional even if network connectivity is unavailable.

### Native Video Playback (No WebView)
- **Native Media3 ExoPlayer:** Streams the reference MP4 directly (`https://samplelib.com/mp4/sample-30s.mp4`) using `androidx.media3.exoplayer.ExoPlayer` and `PlayerView` (`surface_type="texture_view"`), enabling live video to blur behind the floating Liquid Glass transport HUD.
- **Transport & Controls:** Auto-hiding HUD (6s timeout, wakes on any D-Pad key), Play/Pause, `-5s` / `+5s` seek, Restart, Playback Speed (`1.0x`, `1.25x`, `1.5x`, `2.0x`), Fullscreen `Fit` / `Fill` aspect toggle, Audio Track inspection & selection modal (`TrackSelectionOverride`), and continuous 1-second progress saving to Room for per-profile **Resume**.

---

## Application Screenshots

| Animated Splash Screen | Gamified Profile Selection |
| :---: | :---: |
| ![Splash Screen](docs/screenshots/01_splash.png) | ![Profile Selection](docs/screenshots/02_profiles.png) |

| Home Hero & Floating Glass Dock | Home Content Rows (D-Pad Scrolled) |
| :---: | :---: |
| ![Home Hero](docs/screenshots/03_home.png) | ![Home Rows](docs/screenshots/03b_home_rows.png) |

| Spotlight Search & Filters | Title Details, Cast & Actions |
| :---: | :---: |
| ![Search & Filters](docs/screenshots/04_search.png) | ![Details Screen](docs/screenshots/05_details.png) |

| Native Media3 Player (Live Blurred HUD) | Profile Watchlist (My List) |
| :---: | :---: |
| ![Native Video Player](docs/screenshots/06_player.png) | ![My List](docs/screenshots/07_mylist.png) |

---

## Technology Stack & Dependencies

- **Language & Build:** Kotlin `2.0.21`, Android Gradle Plugin `8.13.2`, KSP `2.0.21-1.0.27`, JVM Target `17`
- **SDK Targets:** `minSdk = 24`, `compileSdk = 36`, `targetSdk = 36`
- **UI & TV Framework:**
  - Jetpack Compose BOM `2024.09.02` (`ui`, `ui-graphics`, `ui-tooling-preview`, `material-icons-extended`)
  - AndroidX TV Material `1.0.0` (`androidx.tv:tv-material`) & TV Foundation `1.0.0-alpha11`
  - Navigation Compose `2.8.2`
  - Haze `1.6.10` (`dev.chrisbanes.haze:haze`, `dev.chrisbanes.haze:haze-materials`) for real-time backdrop blur
- **Architecture & DI:** Hilt `2.52` (`hilt-android`, `hilt-navigation-compose`), AndroidX Lifecycle Runtime `2.8.6`
- **Networking:** Retrofit `2.11.0` + `converter-gson` (TMDB v3 REST API)
- **Local Persistence:** Room `2.6.1` (`room-runtime`, `room-ktx`, `room-compiler`)
- **Images & Video:** Coil Compose `2.7.0`, AndroidX Media3 `1.4.1` (`media3-exoplayer`, `media3-ui`)

---

## Prerequisites & Setup Instructions

1. **Android Studio:** Ladybug / Meerkat or newer (supporting AGP `8.13.2` and Android SDK 36).
2. **Java Development Kit:** JDK 17 (bundled with Android Studio's JBR).
3. **Android SDK & TV Emulator:**
   - Android SDK Platform 36 (`compileSdk = 36`).
   - An Android TV AVD (e.g., `Television (1080p)` running Android TV API 34–36) or a physical Android TV / Google TV device with USB/Wi-Fi debugging enabled.
4. **Clone the Repository:**
   ```bash
   git clone https://github.com/adityasharmahere/GrandTelevisionAccess.git
   cd GrandTelevisionAccess
   ```
5. Open the project folder in Android Studio and allow Gradle Sync to finish.

---

## TMDB API Key Configuration

The application ships with a pre-configured TMDB v3 API key so reviewers can run the app **immediately out of the box** without entering credentials.

For developers wishing to use their own key:
1. Create or log into an account at [https://www.themoviedb.org/](https://www.themoviedb.org/).
2. Navigate to **Settings → API** and generate a **TMDB API Key (v3 auth)**.
3. Open [`TmdbApi.kt`](app/src/main/java/com/project/grandtelevionaccess5/data/remote/TmdbApi.kt) and update `TmdbApi.API_KEY`:
   ```kotlin
   companion object {
       const val BASE_URL = "https://api.themoviedb.org/3/"
       const val API_KEY = "YOUR_TMDB_V3_API_KEY"
   }
   ```

---

## Build & Installation Instructions

### Using Gradle CLI
Build the debug APK:
```bash
# Windows (PowerShell / CMD)
.\gradlew.bat assembleDebug

# macOS / Linux
./gradlew assembleDebug
```

Install directly onto a connected Android TV emulator or device:
```bash
.\gradlew.bat installDebug
# Or via adb:
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Launch the app from the Android TV launcher or via `adb`:
```bash
adb shell am start -n com.project.grandtelevionaccess5/.MainActivity
```

---

## TV Remote (D-Pad) Navigation

| Screen / Area | Remote Control Action | Behavior |
| :--- | :--- | :--- |
| **Splash Screen** | `OK` / `Enter` | Skips directly to Profile Selection |
| **Profile Selection** | `Left` / `Right` + `OK` | Cycles circular medallions and loads the selected profile |
| **Top Glass Dock** | `Left` / `Right` | Automatically switches between **Home**, **Search & Filters**, and **My List** on focus |
| **Top Glass Dock** | `Down` | Enters the active screen's primary controls/content |
| **Home / Search / My List** | `Up` / `Down` / `Left` / `Right` | Navigates carousels, genre chips, filter pills, and grids (`Up` from top row returns to the Glass Dock) |
| **Video Player** | `Left` / `Right` (HUD hidden) | Seeks `-5s` / `+5s` and wakes the Liquid Glass HUD |
| **Video Player** | `OK` / `Back` | Triggers focused control; `Back` closes Audio modal first or exits to Details and saves resume position |

---

## Known Limitations & Unverified Features

1. **Multi-Track Audio Switching on the Default Media Source:**
   - `PlayerScreen` inspects `exoPlayer.currentTracks.groups` for `C.TRACK_TYPE_AUDIO` and applies `TrackSelectionOverride` via the Audio modal. However, the required reference asset (`https://samplelib.com/mp4/sample-30s.mp4`) contains only **1 audio track**, so switching between multiple audio streams could not be exercised on this stream.
2. **Physical Android TV Hardware:**
   - All builds, D-Pad remote navigation, live TMDB fetching, Room persistence, and Media3 playback were verified on the `Television_1080p` (Android 36 / API 36) emulator. Testing on a physical Android TV / Google TV set-top box was not performed in this environment.
3. **Shader & Backdrop Blur Compatibility Across Older API Levels:**
   - `AGSL RuntimeShader` lens optics require **Android 13+ (API 33+)** and `Haze` `RenderEffect` backdrop blur requires **Android 12+ (API 31+)**. On older Android TV devices (`minSdk 24`–`30`), the UI automatically falls back to standard translucent glass gradients without crashing.
4. **Reference Video Playback Scope:**
   - Because TMDB supplies metadata and artwork rather than full-length licensed media streams, selecting **Play Now** or **Resume** on any movie or episode plays the configured reference MP4 (`https://samplelib.com/mp4/sample-30s.mp4`).
