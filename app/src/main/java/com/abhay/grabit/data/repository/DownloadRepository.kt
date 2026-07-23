package com.abhay.grabit.data.repository

import android.content.Context
import android.os.Environment
import android.util.Log
import com.abhay.grabit.data.db.AppDatabase
import com.abhay.grabit.data.model.DownloadItem
import com.abhay.grabit.data.model.DownloadStatus
import com.abhay.grabit.data.model.VideoFormat
import com.abhay.grabit.data.model.VideoInfo
import com.yausername.youtubedl_android.YoutubeDL
import com.yausername.youtubedl_android.YoutubeDLRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import java.io.File

class DownloadRepository(context: Context) {

    private val dao = AppDatabase.getInstance(context).downloadDao()
    private val downloadDir = File(
        Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS),
        "GrabIt"
    ).also { it.mkdirs() }

    private val _currentProgress = MutableStateFlow(0f)
    val currentProgress = _currentProgress.asStateFlow()

    private val _currentSpeed = MutableStateFlow("")
    val currentSpeed = _currentSpeed.asStateFlow()

    private val _currentEta = MutableStateFlow("")
    val currentEta = _currentEta.asStateFlow()

    // Database operations
    fun getAllDownloads(): Flow<List<DownloadItem>> = dao.getAllDownloads()

    fun getDownloadsByStatus(status: DownloadStatus): Flow<List<DownloadItem>> =
        dao.getDownloadsByStatus(status)

    suspend fun insertDownload(download: DownloadItem): Long = dao.insertDownload(download)

    suspend fun updateDownload(download: DownloadItem) = dao.updateDownload(download)

    suspend fun deleteDownload(download: DownloadItem) = dao.deleteDownload(download)

    suspend fun deleteDownloadById(id: Long) = dao.deleteDownloadById(id)

    // Fetch video info
    suspend fun fetchVideoInfo(url: String): Result<VideoInfo> = withContext(Dispatchers.IO) {
        try {
            var output = ""
            var attempt = 0
            while (attempt < 2) {
                try {
                    com.abhay.grabit.GrabItApplication.instance.ensureYoutubeDlInitialized()
                    val request = YoutubeDLRequest(url)
                    request.addOption("--dump-json")
                    request.addOption("--no-download")
                    request.addOption("-f", "best")
                    
                    // Bypass YouTube 429 Too Many Requests and PO Token errors
                    request.addOption("--extractor-args", "youtube:player_client=android")

                    val response = YoutubeDL.getInstance().execute(request)
                    output = response.out
                    break // Success, exit retry loop
                } catch (e: Exception) {
                    if (attempt == 0 && (e.message?.contains("zipimport") == true || e.message?.contains("bad local file header") == true || e.message?.contains("AsiExtraField") == true)) {
                        Log.w(TAG, "Detected yt-dlp corruption, attempting hard reset...", e)
                        com.abhay.grabit.GrabItApplication.instance.forceResetYoutubeDl()
                        attempt++
                    } else {
                        throw e
                    }
                }
            }

            // Parse basic info from yt-dlp JSON output
            val title = extractJsonField(output, "title") ?: "Unknown"
            val thumbnail = extractJsonField(output, "thumbnail") ?: ""
            val duration = extractJsonField(output, "duration")?.toDoubleOrNull()?.toLong() ?: 0
            val uploader = extractJsonField(output, "uploader") ?: extractJsonField(output, "channel") ?: ""
            val durationStr = formatDuration(duration)

            val videoInfo = VideoInfo(
                url = url,
                title = title,
                thumbnail = thumbnail,
                duration = duration,
                durationString = durationStr,
                uploader = uploader,
                formats = parseFormats(output)
            )

            Result.success(videoInfo)
        } catch (e: Exception) {
            Log.e(TAG, "Error fetching video info", e)
            Result.failure(e)
        }
    }

    // Download video
    suspend fun downloadVideo(
        url: String,
        title: String,
        formatId: String = "best",
        isAudioOnly: Boolean = false,
        onProgress: (Float, String, String) -> Unit
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            var attempt = 0
            var finalPath: String? = null
            
            // Segregate storage folders
            val mediaTypeFolder = if (isAudioOnly) "Music" else "Videos"
            val targetDir = File(downloadDir, mediaTypeFolder).also { it.mkdirs() }
            
            while (attempt < 2) {
                try {
                    com.abhay.grabit.GrabItApplication.instance.ensureYoutubeDlInitialized()
                    val request = YoutubeDLRequest(url)
                    
                    request.addOption("-o", "${targetDir.absolutePath}/%(title)s.%(ext)s")
                    request.addOption("-N", "8")
                    request.addOption("--extractor-args", "youtube:player_client=android")

                    if (isAudioOnly) {
                        request.addOption("-x")
                        request.addOption("--audio-format", "mp3")
                        request.addOption("--audio-quality", "0")
                    } else {
                        if (formatId != "best") {
                            request.addOption("-f", "$formatId+bestaudio/best")
                        } else {
                            request.addOption("-f", "bestvideo[ext=mp4]+bestaudio[ext=m4a]/best[ext=mp4]/best")
                        }
                    }

                    request.addOption("--no-mtime")
                    request.addOption("--embed-thumbnail")
                    
                    if (!isAudioOnly) {
                        request.addOption("--merge-output-format", "mp4")
                    }

                    val processId = "download_${System.currentTimeMillis()}"

                    YoutubeDL.getInstance().execute(
                        request,
                        processId
                    ) { progress, etaInSeconds, line ->
                        val speed = extractSpeed(line ?: "")
                        val eta = if (etaInSeconds > 0) formatEta(etaInSeconds) else ""
                        onProgress(progress, speed, eta)
                    }

                    // Find the downloaded file
                    val downloadedFile = targetDir.listFiles()
                        ?.sortedByDescending { it.lastModified() }
                        ?.firstOrNull()

                    finalPath = downloadedFile?.absolutePath ?: targetDir.absolutePath
                    break // Success, exit retry loop
                } catch (e: Exception) {
                    if (attempt == 0 && (e.message?.contains("zipimport") == true || e.message?.contains("bad local file header") == true || e.message?.contains("AsiExtraField") == true)) {
                        Log.w(TAG, "Detected yt-dlp corruption during download, attempting hard reset...", e)
                        com.abhay.grabit.GrabItApplication.instance.forceResetYoutubeDl()
                        attempt++
                    } else {
                        throw e
                    }
                }
            }
            Result.success(finalPath ?: targetDir.absolutePath)
        } catch (e: Exception) {
            Log.e(TAG, "Error downloading video", e)
            Result.failure(e)
        }
    }

    fun cancelDownload(processId: String) {
        YoutubeDL.getInstance().destroyProcessById(processId)
    }

    // Helpers
    private fun extractJsonField(json: String, field: String): String? {
        val regex = """"$field"\s*:\s*"?([^",}\]]+)"?""".toRegex()
        return regex.find(json)?.groupValues?.get(1)?.trim()
    }

    private fun parseFormats(json: String): List<VideoFormat> {
        val formats = mutableListOf<VideoFormat>()
        // Add common quality options
        formats.add(VideoFormat("best", "Best Quality", "mp4", "Best", 0, "", "", false, false))
        formats.add(VideoFormat("bestvideo[height<=1080]+bestaudio", "1080p", "mp4", "1920x1080", 0, "", "", false, false))
        formats.add(VideoFormat("bestvideo[height<=720]+bestaudio", "720p", "mp4", "1280x720", 0, "", "", false, false))
        formats.add(VideoFormat("bestvideo[height<=480]+bestaudio", "480p", "mp4", "854x480", 0, "", "", false, false))
        formats.add(VideoFormat("bestvideo[height<=360]+bestaudio", "360p", "mp4", "640x360", 0, "", "", false, false))
        formats.add(VideoFormat("bestaudio", "Audio Only (MP3)", "mp3", "Audio", 0, "", "", true, false))
        return formats
    }

    private fun formatDuration(seconds: Long): String {
        val hours = seconds / 3600
        val minutes = (seconds % 3600) / 60
        val secs = seconds % 60
        return if (hours > 0) {
            String.format("%d:%02d:%02d", hours, minutes, secs)
        } else {
            String.format("%d:%02d", minutes, secs)
        }
    }

    private fun formatEta(seconds: Long): String {
        return when {
            seconds < 60 -> "${seconds}s"
            seconds < 3600 -> "${seconds / 60}m ${seconds % 60}s"
            else -> "${seconds / 3600}h ${(seconds % 3600) / 60}m"
        }
    }

    private fun extractSpeed(line: String): String {
        val speedRegex = """(\d+\.?\d*\s*[KMG]?i?B/s)""".toRegex()
        return speedRegex.find(line)?.value ?: ""
    }

    companion object {
        private const val TAG = "DownloadRepository"
    }
}
