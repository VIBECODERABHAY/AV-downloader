# API & Network Requests

GrabIt does **not** rely on a custom backend server. Instead, it interacts directly with external media providers (like YouTube) using the **yt-dlp** wrapper library (`youtubedl-android`).

## Downloader Engine (yt-dlp)

### 1. Fetching Video Metadata
- **Tool:** `YoutubeDL.getInstance().execute(request)`
- **Request Flags:** 
  - `--dump-json`: Returns data as a JSON string.
  - `--no-download`: Prevents downloading the actual file.
  - `-f best`: Grabs the best format info.
  - `--extractor-args "youtube:player_client=android"`: Bypasses YouTube HTTP 429 and PO Token blocks.
- **Response Structure:** A highly nested JSON object containing:
  - `title`
  - `thumbnail`
  - `duration`
  - `uploader`/`channel`
  - `formats` array (contains format IDs, resolutions, sizes, etc.)

### 2. Downloading Media
- **Tool:** `YoutubeDL.getInstance().execute(request)`
- **Request Flags:**
  - `-o`: Specifies the output directory (e.g., `Downloads/GrabIt/Music/%(title)s.%(ext)s`).
  - `-x` & `--audio-format mp3`: (If Audio Only is selected) Extracts audio directly.
  - `-N 8`: Enables 8 concurrent fragment downloads for max speed.
  - `--embed-thumbnail`: Embeds cover art directly into the MP3/MP4 file.
  - `--extractor-args "youtube:player_client=android"`: Anti-bot bypass.
- **Tracking:** 
  - Progress, ETA, and Speed are scraped dynamically via the `execute` callback which reads the CLI stdout stream.
