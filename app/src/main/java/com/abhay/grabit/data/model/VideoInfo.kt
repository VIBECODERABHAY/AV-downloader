package com.abhay.grabit.data.model

data class VideoInfo(
    val url: String = "",
    val title: String = "",
    val thumbnail: String = "",
    val duration: Long = 0,
    val durationString: String = "",
    val uploader: String = "",
    val description: String = "",
    val formats: List<VideoFormat> = emptyList(),
    val fileSize: Long = 0
)

data class VideoFormat(
    val formatId: String = "",
    val formatNote: String = "",
    val ext: String = "",
    val resolution: String = "",
    val fileSize: Long = 0,
    val vcodec: String = "",
    val acodec: String = "",
    val isAudioOnly: Boolean = false,
    val isVideoOnly: Boolean = false
)
