package com.abhay.grabit

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.abhay.grabit.data.preferences.AppTheme
import com.abhay.grabit.data.preferences.ThemePreferences
import com.abhay.grabit.ui.navigation.GrabItNavGraph
import com.abhay.grabit.ui.theme.GrabItTheme
import com.abhay.grabit.viewmodel.MusicPlayerViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private lateinit var themePreferences: ThemePreferences

    // Custom ViewModel factory to pass context
    private val musicPlayerViewModel: MusicPlayerViewModel by viewModels {
        object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                @Suppress("UNCHECKED_CAST")
                return MusicPlayerViewModel(applicationContext) as T
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        themePreferences = ThemePreferences(applicationContext)
        val sharedUrl = handleShareIntent(intent)

        // Request POST_NOTIFICATIONS permission for Android 13+ to allow background service notifications
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 101)
            }
        }

        setContent {
            val appTheme by themePreferences.themeFlow.collectAsState(initial = AppTheme.PURPLEIZED)
            val scope = rememberCoroutineScope()

            GrabItTheme(appTheme = appTheme) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    GrabItNavGraph(
                        sharedUrl = sharedUrl,
                        musicPlayerViewModel = musicPlayerViewModel,
                        currentTheme = appTheme,
                        onThemeChange = { newTheme ->
                            scope.launch { themePreferences.saveTheme(newTheme) }
                        }
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        // Handle new share intents
        handleShareIntent(intent)
    }

    private fun handleShareIntent(intent: Intent?): String? {
        if (intent?.action == Intent.ACTION_SEND && intent.type == "text/plain") {
            val sharedText = intent.getStringExtra(Intent.EXTRA_TEXT)
            return sharedText?.let { extractUrl(it) }
        }
        return null
    }

    private fun extractUrl(text: String): String {
        val urlRegex = """https?://[^\s]+""".toRegex()
        return urlRegex.find(text)?.value ?: text
    }
}
