package com.oxygen.experience.ui.components

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable

/**
 * Converts any Drawable (BitmapDrawable, AdaptiveIconDrawable, vector, etc.)
 * into a Bitmap so it can be shown via Compose's Image(bitmap = ...).
 * Shared by the home grid, dock and the Glass App Menu header so every app
 * icon renders identically everywhere in the UI.
 */
fun Drawable.toBitmapForCompose(): Bitmap {
    if (this is BitmapDrawable && bitmap != null) return bitmap

    val width = intrinsicWidth.coerceAtLeast(1)
    val height = intrinsicHeight.coerceAtLeast(1)
    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    setBounds(0, 0, canvas.width, canvas.height)
    draw(canvas)
    return bitmap
}
