# Architecture & Tech Stack

## High-Level Architecture
GrabIt follows the **MVVM (Model-View-ViewModel)** architectural pattern. 

- **View:** Built entirely using **Jetpack Compose**. It observes states from ViewModels and triggers events based on user interactions.
- **ViewModel:** Manages UI states using `StateFlow` and handles business logic (e.g., `HomeViewModel`, `MusicPlayerViewModel`).
- **Model / Data Layer:** Responsible for fetching and storing data. It includes the Room Database for local history and `DownloadRepository` for yt-dlp operations.

## Technology Stack
- **Language:** Kotlin
- **UI Framework:** Jetpack Compose (Material 3)
- **Architecture:** MVVM
- **Local Storage:** 
  - **Room Database:** For storing download history (`DownloadItem`).
  - **DataStore:** For storing user preferences (Themes).
- **Media Player:** Google **Media3 (ExoPlayer)** with `MediaSessionService` for background playback.
- **Downloader Engine:** `youtubedl-android` (yt-dlp wrapper) for parsing and downloading media.
- **Asynchrony:** Kotlin Coroutines & Flow.
- **Image Loading:** Coil (Compose).

## Project Structure
```text
com.abhay.grabit
│
├── data/
│   ├── database/       # Room DB setup & DAOs
│   ├── model/          # Data classes (DownloadItem, VideoInfo, etc.)
│   ├── preferences/    # DataStore implementations (ThemePreferences)
│   └── repository/     # DownloadRepository (yt-dlp logic)
│
├── service/
│   ├── DownloadService/    # Background download service (Optional/Future)
│   └── MusicPlayerService/ # Media3 ExoPlayer Foreground Service
│
├── ui/
│   ├── components/     # Reusable Compose widgets (MiniPlayer, FormatSelector, etc.)
│   ├── navigation/     # NavGraph & Screen routing
│   ├── screens/        # Full screens (HomeScreen, HistoryScreen, PlayerScreen, SettingsScreen)
│   └── theme/          # Compose Theming (Purpleized & Minimalism colors, typography)
│
└── viewmodel/          # State holders (HomeViewModel, MusicPlayerViewModel)
```
