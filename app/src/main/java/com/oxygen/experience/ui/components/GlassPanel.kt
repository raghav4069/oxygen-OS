package com.oxygen.experience.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.Dp
import com.oxygen.experience.ui.theme.GlassTokens

/**
 * Reusable frosted glass surface. Every glass dialog/menu/panel in the app
 * (section 6 of the spec) should wrap its content in this, so the visual
 * language stays identical everywhere.
 *
 * Blur itself is applied by the caller (see BlurUtils) by passing a blurred
 * bitmap as a background image behind this composable — GlassPanel just
 * renders the translucent surface, border and highlight on top of it.
 */
@Composable
fun GlassPanel(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = GlassTokens.PanelCornerRadius,
    content: @Composable () -> Unit
) {
    val dark = isSystemInDarkTheme()
    val surfaceColor = if (dark) GlassTokens.DarkGlassSurface else GlassTokens.LightGlassSurface
    val borderColor = if (dark) GlassTokens.DarkGlassBorder else GlassTokens.LightGlassBorder
    val highlight = if (dark) GlassTokens.DarkGlassHighlight else GlassTokens.LightGlassHighlight
    val shape = RoundedCornerShape(cornerRadius)

    Box(
        modifier = modifier
            .clip(shape)
            .background(surfaceColor)
            .background(
                Brush.verticalGradient(listOf(highlight, androidx.compose.ui.graphics.Color.Transparent))
            )
            .border(GlassTokens.BorderWidth, borderColor, shape)
    ) {
        content()
    }
}
