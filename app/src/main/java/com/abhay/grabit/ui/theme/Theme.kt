package com.abhay.grabit.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = Purple60,
    onPrimary = SurfaceDark,
    primaryContainer = Purple30,
    onPrimaryContainer = Purple80,
    secondary = Teal40,
    onSecondary = SurfaceDark,
    secondaryContainer = Teal20,
    onSecondaryContainer = Teal80,
    tertiary = ElectricBlue,
    onTertiary = SurfaceDark,
    background = SurfaceDark,
    onBackground = Purple80,
    surface = SurfaceDarkElevated,
    onSurface = Purple80,
    surfaceVariant = SurfaceDarkVariant,
    onSurfaceVariant = Purple60,
    error = ErrorRed,
    outline = Purple40.copy(alpha = 0.5f),
)

private val LightColorScheme = lightColorScheme(
    primary = Purple40,
    onPrimary = SurfaceLight,
    primaryContainer = Purple80,
    onPrimaryContainer = Purple20,
    secondary = Teal20,
    onSecondary = SurfaceLight,
    secondaryContainer = Teal80,
    onSecondaryContainer = Teal20,
    tertiary = ElectricBlue,
    onTertiary = SurfaceLight,
    background = SurfaceLight,
    onBackground = Purple20,
    surface = SurfaceLightElevated,
    onSurface = Purple20,
    surfaceVariant = SurfaceLightCard,
    onSurfaceVariant = Purple30,
    error = ErrorRed,
    outline = Purple40.copy(alpha = 0.3f),
)

@Composable
fun GrabItTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = GrabItTypography,
        content = content
    )
}
