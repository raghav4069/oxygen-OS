package com.oxygen.experience.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DarkScheme = darkColorScheme(
    primary = GlassTokens.AccentDefault,
    background = androidx.compose.ui.graphics.Color.Black,
    surface = androidx.compose.ui.graphics.Color(0xFF101014),
    onBackground = GlassTokens.TextPrimaryDark,
    onSurface = GlassTokens.TextPrimaryDark,
)

private val LightScheme = lightColorScheme(
    primary = GlassTokens.AccentDefault,
    background = androidx.compose.ui.graphics.Color(0xFFF2F2F5),
    surface = androidx.compose.ui.graphics.Color.White,
    onBackground = GlassTokens.TextPrimaryLight,
    onSurface = GlassTokens.TextPrimaryLight,
)

@Composable
fun OxygenExperienceTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkScheme else LightScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            window.statusBarColor = android.graphics.Color.TRANSPARENT
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }
    MaterialTheme(
        colorScheme = colorScheme,
        typography = OxygenTypography,
        content = content
    )
}
