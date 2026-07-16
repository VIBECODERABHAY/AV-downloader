package com.abhay.grabit.viewmodel

import android.app.Application
import android.content.ClipboardManager
import android.content.Context
import android.util.Patterns
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.abhay.grabit.data.model.DownloadItem
import com.abhay.grabit.data.model.DownloadStatus
import com.abhay.grabit.data.model.VideoInfo
import com.abhay.grabit.data.repository.DownloadRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class HomeUiState(
    val url: String = "",
    val isValidUrl: Boolean = false,
    val isLoading: Boolean = false,
    val videoInfo: VideoInfo? = null,
    val error: String? = null,
    val clipboardUrl: String? = null,
    val showClipboardBanner: Boolean = false,
    val recentDownloads: List<DownloadItem> = emptyList(),
    val selectedFormatId: String = "best",
    val isAudioOnly: Boolean = false,
    val isDownloading: Boolean = false,
    val downloadProgress: Float = 0f,
    val downloadSpeed: String = "",
    val downloadEta: String = "",
    val downloadSuccess: Boolean = false,
    val activeDownloadId: Long? = null
)

class HomeViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = DownloadRepository(application)

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState = _uiState.asStateFlow()

    init {
        // Observe recent downloads
        viewModelScope.launch {
            repository.getAllDownloads().collect { downloads ->
                _uiState.update { it.copy(recentDownloads = downloads.take(10)) }
            }
        }
    }

    fun checkClipboard() {
        val clipboard = getApplication<Application>()
            .getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clipData = clipboard.primaryClip
        if (clipData != null && clipData.itemCount > 0) {
            val text = clipData.getItemAt(0).text?.toString() ?: return
            if (isUrl(text) && text != _uiState.value.url) {
                _uiState.update {
                    it.copy(clipboardUrl = text, showClipboardBanner = true)
                }
            }
        }
    }

    fun useClipboardUrl() {
        _uiState.value.clipboardUrl?.let { url ->
            updateUrl(url)
            _uiState.update { it.copy(showClipboardBanner = false) }
        }
    }

    fun dismissClipboardBanner() {
        _uiState.update { it.copy(showClipboardBanner = false) }
    }

    fun updateUrl(url: String) {
        _uiState.update {
            it.copy(
                url = url,
                isValidUrl = isUrl(url),
                error = null,
                videoInfo = null,
                downloadSuccess = false
            )
        }
    }

    fun fetchVideoInfo() {
        val url = _uiState.value.url
        if (!isUrl(url)) {
            _uiState.update { it.copy(error = "Please enter a valid URL") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null, videoInfo = null) }

            repository.fetchVideoInfo(url).fold(
                onSuccess = { info ->
                    _uiState.update {
                        it.copy(isLoading = false, videoInfo = info, error = null)
                    }
                },
                onFailure = { e ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = e.message ?: "Failed to fetch video info"
                        )
                    }
                }
            )
        }
    }

    fun setFormat(formatId: String) {
        _uiState.update {
            it.copy(
                selectedFormatId = formatId,
                isAudioOnly = formatId == "bestaudio"
            )
        }
    }

    fun startDownload() {
        val state = _uiState.value
        val url = state.url
        val title = state.videoInfo?.title ?: "Unknown"

        viewModelScope.launch {
            // Create download entry
            val downloadItem = DownloadItem(
                url = url,
                title = title,
                thumbnail = state.videoInfo?.thumbnail ?: "",
                duration = state.videoInfo?.durationString ?: "",
                uploader = state.videoInfo?.uploader ?: "",
                format = state.selectedFormatId,
                isAudioOnly = state.isAudioOnly,
                status = DownloadStatus.DOWNLOADING
            )
            val id = repository.insertDownload(downloadItem)

            _uiState.update {
                it.copy(
                    isDownloading = true,
                    downloadProgress = 0f,
                    downloadSuccess = false,
                    activeDownloadId = id
                )
            }

            repository.downloadVideo(
                url = url,
                title = title,
                formatId = state.selectedFormatId,
                isAudioOnly = state.isAudioOnly
            ) { progress, speed, eta ->
                _uiState.update {
                    it.copy(
                        downloadProgress = progress,
                        downloadSpeed = speed,
                        downloadEta = eta
                    )
                }
                // Update DB
                viewModelScope.launch {
                    repository.updateDownload(
                        downloadItem.copy(
                            id = id,
                            progress = progress,
                            speed = speed,
                            eta = eta
                        )
                    )
                }
            }.fold(
                onSuccess = { filePath ->
                    repository.updateDownload(
                        downloadItem.copy(
                            id = id,
                            status = DownloadStatus.COMPLETED,
                            progress = 100f,
                            filePath = filePath
                        )
                    )
                    _uiState.update {
                        it.copy(
                            isDownloading = false,
                            downloadProgress = 100f,
                            downloadSuccess = true
                        )
                    }
                },
                onFailure = { e ->
                    repository.updateDownload(
                        downloadItem.copy(
                            id = id,
                            status = DownloadStatus.FAILED
                        )
                    )
                    _uiState.update {
                        it.copy(
                            isDownloading = false,
                            error = e.message ?: "Download failed"
                        )
                    }
                }
            )
        }
    }

    fun clearState() {
        _uiState.update {
            HomeUiState()
        }
    }

    fun handleShareIntent(sharedUrl: String) {
        if (isUrl(sharedUrl)) {
            updateUrl(sharedUrl)
            fetchVideoInfo()
        }
    }

    fun deleteDownload(download: DownloadItem) {
        viewModelScope.launch {
            repository.deleteDownload(download)
        }
    }

    fun getAllDownloadsFlow(): Flow<List<DownloadItem>> {
        return repository.getAllDownloads()
    }

    private fun isUrl(text: String): Boolean {
        return Patterns.WEB_URL.matcher(text.trim()).matches()
    }
}
