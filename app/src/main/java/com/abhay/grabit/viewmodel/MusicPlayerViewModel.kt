package com.abhay.grabit.viewmodel

import android.content.ComponentName
import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.abhay.grabit.data.model.DownloadItem
import com.abhay.grabit.service.MusicPlayerService
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.guava.await
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.File

data class PlayerState(
    val isPlaying: Boolean = false,
    val currentSong: DownloadItem? = null,
    val currentPosition: Long = 0,
    val duration: Long = 0,
    val isMiniPlayerVisible: Boolean = false
)

class MusicPlayerViewModel(private val context: Context) : ViewModel() {
    private var mediaController: MediaController? = null

    private val _uiState = MutableStateFlow(PlayerState())
    val uiState = _uiState.asStateFlow()

    init {
        initializeController()
        startProgressUpdate()
    }

    private fun initializeController() {
        viewModelScope.launch {
            val sessionToken = SessionToken(
                context,
                ComponentName(context, MusicPlayerService::class.java)
            )
            mediaController = MediaController.Builder(context, sessionToken)
                .buildAsync()
                .await()
            
            mediaController?.addListener(object : Player.Listener {
                override fun onIsPlayingChanged(isPlaying: Boolean) {
                    _uiState.update { it.copy(isPlaying = isPlaying) }
                }
                
                override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                    // Update state based on media item if we implement playlists later
                }
            })
        }
    }

    private fun startProgressUpdate() {
        viewModelScope.launch {
            while (isActive) {
                mediaController?.let { controller ->
                    if (controller.isPlaying) {
                        _uiState.update { 
                            it.copy(
                                currentPosition = controller.currentPosition,
                                duration = controller.duration.coerceAtLeast(0)
                            ) 
                        }
                    }
                }
                delay(500)
            }
        }
    }

    fun playSong(song: DownloadItem) {
        val controller = mediaController ?: return
        
        val uri = Uri.fromFile(File(song.filePath))
        val mediaItem = MediaItem.Builder()
            .setUri(uri)
            .setMediaId(song.id.toString())
            .setMediaMetadata(
                MediaMetadata.Builder()
                    .setTitle(song.title)
                    .setArtist(song.uploader)
                    .setArtworkUri(Uri.parse(song.thumbnail))
                    .build()
            )
            .build()
            
        controller.setMediaItem(mediaItem)
        controller.prepare()
        controller.play()
        
        _uiState.update { 
            it.copy(
                currentSong = song,
                isMiniPlayerVisible = true,
                isPlaying = true
            ) 
        }
    }

    fun playPause() {
        val controller = mediaController ?: return
        if (controller.isPlaying) {
            controller.pause()
        } else {
            controller.play()
        }
    }
    
    fun seekTo(position: Long) {
        mediaController?.seekTo(position)
        _uiState.update { it.copy(currentPosition = position) }
    }

    override fun onCleared() {
        super.onCleared()
        mediaController?.release()
    }
}
