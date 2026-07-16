package com.abhay.grabit.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import com.abhay.grabit.data.preferences.AppTheme

private val PurpleizedColorScheme = darkColorScheme(
    primary = PurpPrimary,
    onPrimary = PurpText,
    primaryContainer = PurpPrimaryDark,
    onPrimaryContainer = PurpText,
    secondary = PurpAccent,
    onSecondary = PurpText,
    secondaryContainer = PurpAccent.copy(alpha = 0.3f),
    onSecondaryContainer = PurpText,
    background = PurpBackground,
    onBackground = PurpText,
    surface = PurpSurface,
    onSurface = PurpText,
    surfaceVariant = PurpSurfaceVariant,
    onSurfaceVariant = PurpTextSecondary,
    error = ErrorRed,
    outline = PurpPrimary.copy(alpha = 0.5f),
)

private val MinimalismColorScheme = lightColorScheme(
    primary = MinPrimary,
    onPrimary = MinSurface,
    primaryContainer = MinPrimaryLight,
    onPrimaryContainer = MinSurface,
    secondary = MinAccent,
    onSecondary = MinSurface,
    secondaryContainer = MinAccent.copy(alpha = 0.1f),
    onSecondaryContainer = MinPrimary,
    background = MinBackground,
    onBackground = MinText,
    surface = MinSurface,
    onSurface = MinText,
    surfaceVariant = MinSurfaceVariant,
    onSurfaceVariant = MinTextSecondary,
    error = ErrorRed,
    outline = MinPrimary.copy(alpha = 0.2f),
)

@Composable
fun GrabItTheme(
    appTheme: AppTheme = AppTheme.PURPLEIZED,
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Disabled to force our custom themes by default
    content: @Composable () -> Unit
) {
    val colorScheme = when (appTheme) {
        AppTheme.PURPLEIZED -> PurpleizedColorScheme
        AppTheme.MINIMALISM -> MinimalismColorScheme
        AppTheme.SYSTEM -> {
            if (dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val context = LocalContext.current
                if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            } else {
                if (darkTheme) PurpleizedColorScheme else MinimalismColorScheme
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}
