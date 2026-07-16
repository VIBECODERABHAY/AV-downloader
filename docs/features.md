# Product Requirements & Core Features

## Core Features
1. **Universal Downloader (yt-dlp):** Download videos and audio from almost any social media/video site supported by yt-dlp.
2. **Quality & Format Selection:** Fetch video info and provide options to download the best video format or specifically "Audio Only (MP3)".
3. **Optimized Multi-Threaded Downloads:** Uses yt-dlp's native concurrent fragment downloading (`-N 8`) for lightning-fast speeds.
4. **Dedicated Offline Storage:** 
   - Audio saves to: `Downloads/GrabIt/Music`
   - Video saves to: `Downloads/GrabIt/Videos`
5. **GenZ Theming Engine:** Custom UI modes that completely transform the app.
   - **Purpleized:** Vibrant, neon-purple dark mode.
   - **Minimalism:** Clean, high-contrast, distraction-free light mode.
6. **Built-in Music Player:** A full-featured Media3 ExoPlayer with a Spotify-like Mini Player and Full-Screen Player, complete with background playback.
7. **Clipboard Integration:** Automatically detects valid URLs in the clipboard upon app resume.

## User Flows

### 1. Downloading a Video/Song
1. User copies a URL from YouTube/Instagram.
2. Opens GrabIt. App detects the clipboard and shows a prompt.
3. User taps "Use" -> URL populates the search bar.
4. Taps "Fetch Video Info" -> App parses thumbnail, title, and formats.
5. User selects format (e.g., Audio Only).
6. Taps "Download" -> Progress bar starts tracking concurrent download.
7. File is saved to `Downloads/GrabIt/...` and logged in the Room Database.

### 2. Playing Music
1. User navigates to the "Library" (Downloads) tab.
2. User selects the "🎵 Music" tab.
3. User taps on a downloaded song.
4. The **Mini Player** slides up globally across the app.
5. Song plays in the background even if the app is minimized.
6. Tapping the Mini Player opens the **Full-Screen Player** to seek, pause, and view album art.

### 3. Changing Themes
1. User navigates to the "Settings" tab.
2. Taps on the "App Theme" dropdown.
3. Selects a theme (Purpleized or Minimalism).
4. The entire app's color palette instantly reacts and changes.
