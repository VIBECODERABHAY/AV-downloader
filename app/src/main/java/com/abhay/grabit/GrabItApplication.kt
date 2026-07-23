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
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.io.File
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.memory.MemoryCache
import coil.disk.DiskCache

class GrabItApplication : Application(), ImageLoaderFactory {

    val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private var isYoutubeDlInitialized = false

    private val initMutex = Mutex()

    override fun onCreate() {
        super.onCreate()
        instance = this
        // YoutubeDL initialization is deferred to save memory at startup
    }

    suspend fun ensureYoutubeDlInitialized() {
        if (isYoutubeDlInitialized) return
        
        initMutex.withLock {
            if (isYoutubeDlInitialized) return
            try {
                YoutubeDL.getInstance().init(this@GrabItApplication)
                FFmpeg.getInstance().init(this@GrabItApplication)
                isYoutubeDlInitialized = true
                Log.d(TAG, "YoutubeDL initialized successfully (Lazy)")
                
                // Update yt-dlp in background
                applicationScope.launch {
                    try {
                        YoutubeDL.getInstance().updateYoutubeDL(this@GrabItApplication, YoutubeDL.UpdateChannel._STABLE)
                        Log.d(TAG, "YoutubeDL updated successfully")
                    } catch (e: Exception) {
                        Log.e(TAG, "Failed to update YoutubeDL", e)
                    }
                }
            } catch (e: YoutubeDLException) {
                Log.e(TAG, "Failed to initialize YoutubeDL", e)
                throw e
            }
        }
    }

    suspend fun forceResetYoutubeDl() {
        initMutex.withLock {
            try {
                Log.w(TAG, "Performing hard reset of YoutubeDL files...")
                val ytDlDir = File(noBackupFilesDir, "youtubedl-android")
                if (ytDlDir.exists()) {
                    ytDlDir.deleteRecursively()
                }
                isYoutubeDlInitialized = false
                
                YoutubeDL.getInstance().init(this@GrabItApplication)
                FFmpeg.getInstance().init(this@GrabItApplication)
                isYoutubeDlInitialized = true
                Log.d(TAG, "YoutubeDL hard reset completed successfully")
            } catch (e: Exception) {
                Log.e(TAG, "Hard reset failed", e)
                throw e
            }
        }
    }



    override fun newImageLoader(): ImageLoader {
        return ImageLoader.Builder(this)
            .memoryCache {
                MemoryCache.Builder(this)
                    .maxSizePercent(0.10) // 10% of device RAM (down from default 25%)
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(cacheDir.resolve("image_cache"))
                    .maxSizeBytes(50L * 1024 * 1024) // 50MB disk cache
                    .build()
            }
            // Enable crossfade for smoother image loading
            .crossfade(true)
            .build()
    }

    companion object {
        private const val TAG = "GrabItApp"
        lateinit var instance: GrabItApplication
            private set
    }
}
