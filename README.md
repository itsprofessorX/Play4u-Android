# Play4u — Native Android App (play4u.org)

Native Kotlin + Jetpack Compose Android wrapper for **[play4u.org](https://play4u.org/)** featuring a `#000000` AMOLED dark interface, live catalog sync, fullscreen HTML5 video playback with auto-landscape rotation, Picture-in-Picture (PiP), pull-to-refresh, deep-link support, and download management.

## What Was Fixed
The previous build was empty because it relied on an unconfigured external TMDB API key rather than connecting directly to your live **play4u.org** catalog (466+ Movies & Series across Hollywood, Bollywood, Kollywood, Tollywood, Korean, Anime, and all languages/genres). This version connects straight to `https://play4u.org/` out of the box with zero API keys needed.

## Features
- **Live `play4u.org` Catalog:** Loads all Movies, Series, Industries, Languages, Genres, Search, and embedded HD Players directly from `https://play4u.org/`
- **AMOLED `#000000` Native Chrome:** Edge-to-edge pure black top bar, bottom navigation (`Home`, `Latest`, `Search`, `Movies`, `Series`), progress bar, back navigation, and share button
- **Fullscreen Video + Auto-Landscape + PiP:** Fullscreen HTML5 video player automatically rotates to landscape, hides system bars, and supports Android Picture-in-Picture when pressing Home during playback
- **App Links (`play4u.org`):** Opening `https://play4u.org/...` links on Android can launch directly inside the Play4u app
- **Offline Retry & Pull-to-Refresh:** Native swipe-to-refresh and clean offline error screen

## Build Debug APK
```bash
./gradlew :app:assembleDebug
```
Output APK: `app/build/outputs/apk/debug/app-debug.apk`
