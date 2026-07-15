package com.abhay.grabit

import android.app.Application
import android.util.Log
import com.yausername.ffmpeg.FFmpeg
import com.yausername.youtubedl_android.YoutubeDL
import com.yausername.youtubedl_android.YoutubeDLException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class GrabItApplication : Application() {

    val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        instance = this
        initYoutubeDL()
    }

    private fun initYoutubeDL() {
        applicationScope.launch {
            try {
                YoutubeDL.getInstance().init(this@GrabItApplication)
                FFmpeg.getInstance().init(this@GrabItApplication)
                Log.d(TAG, "YoutubeDL initialized successfully")
            } catch (e: YoutubeDLException) {
                Log.e(TAG, "Failed to initialize YoutubeDL", e)
            }

            // Update yt-dlp to latest version
            try {
                YoutubeDL.getInstance().updateYoutubeDL(
                    this@GrabItApplication,
                    YoutubeDL.UpdateChannel._STABLE
                )
                Log.d(TAG, "YoutubeDL updated successfully")
            } catch (e: Exception) {
                Log.e(TAG, "Failed to update YoutubeDL", e)
            }
        }
    }

    companion object {
        private const val TAG = "GrabItApp"
        lateinit var instance: GrabItApplication
            private set
    }
}
