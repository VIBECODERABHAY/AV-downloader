# State Management & ViewModels

State management is handled exclusively via **Kotlin StateFlow** within ViewModels. Jetpack Compose observes these flows via `collectAsStateWithLifecycle` to ensure lifecycle-aware UI updates.

## 1. HomeViewModel
Manages the entire fetching and downloading flow.

### State: `HomeUiState`
- `url`: Current text in the URL input.
- `videoInfo`: Parsed metadata (`VideoInfo` object) ready for download.
- `clipboardUrl`: Automatically detected URL from clipboard.
- `selectedFormatId`: Chosen format by the user.
- `isDownloading`: Boolean flag to show progress bars.
- `downloadProgress`, `downloadSpeed`, `downloadEta`: Live metrics from yt-dlp.
- `error`: To display snackbars/banners on failure.

### Actions
- `fetchVideoInfo()`: Dispatches IO coroutine, updates `isLoading`, calls repository, and emits results.
- `startDownload()`: Inserts a new `DownloadItem` to Room, initiates the repository download, and streams progress updates back into `HomeUiState` and Room.

## 2. MusicPlayerViewModel
Acts as the bridge between the UI and the background `MusicPlayerService` (ExoPlayer).

### State: `PlayerState`
- `isPlaying`: True if media is actively playing.
- `currentSong`: The `DownloadItem` currently loaded.
- `currentPosition`: Tracked position in milliseconds.
- `duration`: Total length in milliseconds.
- `isMiniPlayerVisible`: Boolean flag. If true, the global NavGraph displays the Mini Player overlay.

### Actions
- `initializeController()`: Binds asynchronously to `MusicPlayerService` via `MediaController.Builder`.
- `startProgressUpdate()`: A while loop checking `isActive` that updates `currentPosition` every 500ms when playing.
- `playSong(song)`: Converts `filePath` to URI, creates a `MediaItem`, sets metadata, and pushes to ExoPlayer.

## Error Handling
- Exceptions during IO operations (fetching/downloading) are caught in the `DownloadRepository`.
- `Result.failure(e)` is returned to the ViewModel.
- The ViewModel catches this and updates the `error` string in the UI state.
- Compose reacts by displaying an Error Card or Snackbar depending on the screen.
