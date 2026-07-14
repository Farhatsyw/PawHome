package com.example.pawhome.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val NeuColorScheme = lightColorScheme(
    primary = AccentRed,
    onPrimary = TextOnRed,
    secondary = AccentRedSoft,
    background = CreamBase,
    surface = PeachSurface,
    onBackground = TextPrimary,
    onSurface = TextPrimary,
    error = AccentRed,
    outline = ShadowDark,
    surfaceVariant = CreamBase,
)

@Composable
fun PawHomeTheme(
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = CreamBase.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = true
        }
    }

    MaterialTheme(
        colorScheme = NeuColorScheme,
        typography = Typography,
        content = content
    )
}
