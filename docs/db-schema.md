# Local Database Models (Room)

GrabIt uses **Room Database** to persist download history locally.

## Table: `downloads`

**Entity Class:** `DownloadItem`

| Column Name | Type | Constraints | Description |
| :--- | :--- | :--- | :--- |
| `id` | `Long` | Primary Key, Auto-Increment | Unique identifier for the download record. |
| `url` | `String` | Not Null | The original source URL of the video/audio. |
| `title` | `String` | Not Null | The title of the downloaded media. |
| `thumbnail` | `String` | Not Null | The URL to the thumbnail image (used by Coil for caching). |
| `duration` | `String` | Not Null | Formatted duration string (e.g., "03:45"). |
| `uploader` | `String` | Not Null | Channel name or artist name. |
| `format` | `String` | Not Null | Format string requested (e.g., `bestaudio` or `1080p`). |
| `isAudioOnly` | `Boolean` | Not Null | Flag identifying if the item belongs in the Music or Video tab. |
| `status` | `Enum (String)` | Not Null | DOWNLOADING, COMPLETED, FAILED. |
| `progress` | `Float` | Not Null (Default: 0f) | Last recorded download progress (0-100). |
| `speed` | `String` | Not Null (Default: "") | Last recorded download speed (e.g., "1.2 MiB/s"). |
| `eta` | `String` | Not Null (Default: "") | Last recorded Estimated Time of Arrival. |
| `filePath` | `String` | Not Null (Default: "") | The absolute path on device storage (used for playback). |
| `timestamp` | `Long` | Not Null (Default: current time) | UNIX epoch time of when the record was created. |

## DataStore: Preferences
While not a relational database, user preferences are stored locally via `androidx.datastore.preferences.core`.

**Keys:**
- `app_theme` (String): Stores the ENUM string of `AppTheme` ("PURPLEIZED", "MINIMALISM", "SYSTEM").
