package com.oxygen.experience.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * Central design tokens for the Glass UI layer. Every glass surface in the
 * app (long-press menu, App Info, App Lock, dialogs) pulls from here so the
 * look stays consistent and can be re-themed from one place.
 */
object GlassTokens {
    // --- Shape ---
    val PanelCornerRadius = 28.dp
    val ButtonCornerRadius = 20.dp
    val ChipCornerRadius = 14.dp

    // --- Elevation / depth ---
    val PanelElevation = 12.dp
    val BorderWidth = 1.dp

    // --- Blur (software, downsampled — see BlurUtils) ---
    const val BLUR_DOWNSAMPLE_FACTOR = 6     // render blur source at 1/6 resolution
    const val BLUR_RADIUS = 10               // box-blur radius applied to the downsampled bitmap

    // --- Dark glass palette ---
    val DarkGlassSurface = Color(0x59000000)      // ~35% black
    val DarkGlassSurfaceStrong = Color(0x80000000) // ~50% black
    val DarkGlassBorder = Color(0x33FFFFFF)        // ~20% white
    val DarkGlassHighlight = Color(0x1AFFFFFF)     // ~10% white, top sheen

    // --- Light glass palette ---
    val LightGlassSurface = Color(0x59FFFFFF)
    val LightGlassSurfaceStrong = Color(0x80FFFFFF)
    val LightGlassBorder = Color(0x33000000)
    val LightGlassHighlight = Color(0x14FFFFFF)

    // --- Accent (OnePlus-style red, overridable via Personalization) ---
    val AccentDefault = Color(0xFFEB0029)

    // --- Text on glass ---
    val TextPrimaryDark = Color(0xFFF5F5F5)
    val TextSecondaryDark = Color(0xB3F5F5F5)
    val TextPrimaryLight = Color(0xFF121212)
    val TextSecondaryLight = Color(0xB3121212)
}
