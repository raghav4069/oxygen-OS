package com.oxygen.experience.ui.theme

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Rect
import androidx.core.graphics.scale
import kotlin.math.max

/**
 * Software blur for Android 10 / low-RAM compatibility.
 *
 * Real-time GPU blur (RenderEffect) only exists from API 31 onward and the
 * spec explicitly calls for downsampled blur on this target device (Galaxy
 * J8, API 29). Instead of blurring every frame, we:
 *   1. Take one snapshot of the wallpaper/background.
 *   2. Downsample it hard (1/6 size by default) — this alone does most of
 *      the visual "blur" work and is nearly free.
 *   3. Run a cheap box blur on the small bitmap.
 *   4. Upscale it back behind the glass panel.
 *
 * The result is recomputed only when the wallpaper or panel bounds change,
 * never per-frame, so it is safe on constrained hardware.
 */
object BlurUtils {

    fun downsampleAndBlur(
        source: Bitmap,
        downsampleFactor: Int = GlassTokens.BLUR_DOWNSAMPLE_FACTOR,
        radius: Int = GlassTokens.BLUR_RADIUS,
    ): Bitmap {
        val w = max(1, source.width / downsampleFactor)
        val h = max(1, source.height / downsampleFactor)
        val small = source.scale(w, h)
        return boxBlur(small, radius)
    }

    /** Simple separable box blur. O(w*h) per pass, cheap at small sizes. */
    private fun boxBlur(bitmap: Bitmap, radius: Int): Bitmap {
        if (radius <= 0) return bitmap
        val w = bitmap.width
        val h = bitmap.height
        val pixels = IntArray(w * h)
        bitmap.getPixels(pixels, 0, w, 0, 0, w, h)

        val horizontal = boxBlurPass(pixels, w, h, radius, horizontal = true)
        val result = boxBlurPass(horizontal, w, h, radius, horizontal = false)

        val out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        out.setPixels(result, 0, w, 0, 0, w, h)
        return out
    }

    private fun boxBlurPass(src: IntArray, w: Int, h: Int, radius: Int, horizontal: Boolean): IntArray {
        val out = IntArray(w * h)
        val lineLen = if (horizontal) w else h
        val lines = if (horizontal) h else w

        for (line in 0 until lines) {
            var sumA = 0; var sumR = 0; var sumG = 0; var sumB = 0
            fun idx(pos: Int) = if (horizontal) line * w + pos else pos * w + line

            for (i in -radius..radius) {
                val pos = i.coerceIn(0, lineLen - 1)
                val p = src[idx(pos)]
                sumA += (p ushr 24) and 0xFF
                sumR += (p ushr 16) and 0xFF
                sumG += (p ushr 8) and 0xFF
                sumB += p and 0xFF
            }
            val windowSize = radius * 2 + 1
            for (pos in 0 until lineLen) {
                out[idx(pos)] = ((sumA / windowSize) shl 24) or
                        ((sumR / windowSize) shl 16) or
                        ((sumG / windowSize) shl 8) or
                        (sumB / windowSize)

                val addPos = (pos + radius + 1).coerceAtMost(lineLen - 1)
                val subPos = (pos - radius).coerceAtLeast(0)
                val addP = src[idx(addPos)]
                val subP = src[idx(subPos)]
                sumA += ((addP ushr 24) and 0xFF) - ((subP ushr 24) and 0xFF)
                sumR += ((addP ushr 16) and 0xFF) - ((subP ushr 16) and 0xFF)
                sumG += ((addP ushr 8) and 0xFF) - ((subP ushr 8) and 0xFF)
                sumB += (addP and 0xFF) - (subP and 0xFF)
            }
        }
        return out
    }

    /** Draws [bitmap] cropped/scaled to exactly fill [targetW] x [targetH]. */
    fun cropToFill(bitmap: Bitmap, targetW: Int, targetH: Int): Bitmap {
        val srcRatio = bitmap.width.toFloat() / bitmap.height
        val targetRatio = targetW.toFloat() / targetH
        val srcRect = if (srcRatio > targetRatio) {
            val newWidth = (bitmap.height * targetRatio).toInt()
            val left = (bitmap.width - newWidth) / 2
            Rect(left, 0, left + newWidth, bitmap.height)
        } else {
            val newHeight = (bitmap.width / targetRatio).toInt()
            val top = (bitmap.height - newHeight) / 2
            Rect(0, top, bitmap.width, top + newHeight)
        }
        val out = Bitmap.createBitmap(targetW, targetH, Bitmap.Config.ARGB_8888)
        Canvas(out).drawBitmap(bitmap, srcRect, Rect(0, 0, targetW, targetH), null)
        return out
    }
}
