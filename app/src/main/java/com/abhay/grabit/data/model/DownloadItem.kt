package com.abhay.grabit.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "downloads")
data class DownloadItem(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val url: String,
    val title: String = "",
    val thumbnail: String = "",
    val duration: String = "",
    val uploader: String = "",
    val filePath: String = "",
    val fileSize: Long = 0,
    val format: String = "best",
    val status: DownloadStatus = DownloadStatus.PENDING,
    val progress: Float = 0f,
    val speed: String = "",
    val eta: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val isAudioOnly: Boolean = false
)

enum class DownloadStatus {
    PENDING,
    FETCHING_INFO,
    DOWNLOADING,
    COMPLETED,
    FAILED,
    CANCELLED
}
