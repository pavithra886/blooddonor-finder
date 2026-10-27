package com.example.blooddonorfinder3.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView

private val LightColorScheme = lightColorScheme(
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

private val DarkColorScheme = darkColorScheme(
    primary = BloodRedPrimary,
    onPrimary = Color.White,
    primaryContainer = BloodRedDark,
    onPrimaryContainer = BloodRedLight,
    secondary = NeutralLight,
    onSecondary = Color.Black,
    background = NeutralDark,
    onBackground = Color.White,
    surface = Color(0xFF2C2C2E),
    onSurface = Color.White,
    surfaceVariant = Color(0xFF3A3A3C),
    onSurfaceVariant = NeutralLight,
    outline = Color(0xFF48484A)
)

@Composable
fun Blooddonorfinder3Theme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val view = LocalView.current

    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
