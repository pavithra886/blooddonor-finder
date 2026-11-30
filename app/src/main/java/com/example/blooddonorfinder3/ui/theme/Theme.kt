package com.example.blooddonorfinder3.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val HealthcareColorScheme = lightColorScheme(
    primary = BloodRedPrimary,
    onPrimary = Color.White,
    primaryContainer = BloodRedLight,
    onPrimaryContainer = BloodRedDark,
    secondary = NeutralMedium,
    onSecondary = Color.White,
    background = SurfaceBackground,
    onBackground = NeutralDark,
    surface = SurfaceCard,
    onSurface = NeutralDark,
    surfaceVariant = SurfaceVariant,
    onSurfaceVariant = NeutralMedium,
    outline = BorderLight
)

@Composable
fun Blooddonorfinder3Theme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    // Medical application enforces a bright, high-contrast theme across all devices
    // to prevent dark-mode inversions and black-screen issues
    val colorScheme = HealthcareColorScheme
    val view = LocalView.current

    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = SurfaceBackground.toArgb()
            window.navigationBarColor = SurfaceBackground.toArgb()

            val insetsController = WindowCompat.getInsetsController(window, view)
            // Ensure status bar icons (time, battery, signal) are always visible and dark
            insetsController.isAppearanceLightStatusBars = true
            insetsController.isAppearanceLightNavigationBars = true
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
