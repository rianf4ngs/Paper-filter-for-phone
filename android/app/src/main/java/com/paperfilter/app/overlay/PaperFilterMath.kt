package com.paperfilter.app.overlay

import android.graphics.Color

/**
 * Shared colour math for the paper effect. Used by both the real overlay
 * (Android View) and the in-app live preview (Compose), so what you see in the
 * app is exactly what you get over your other apps.
 */
object PaperFilterMath {

    /**
     * Warm tint. As warmth rises the green and especially the blue channel are
     * reduced, which is what removes the cool "blue light" cast from the screen.
     */
    fun tintColor(warmth: Float): Int {
        val w = warmth.coerceIn(0f, 1f)
        val green = (255f * (1f - 0.30f * w)).toInt().coerceIn(0, 255)
        val blue = (255f * (1f - 0.78f * w)).toInt().coerceIn(0, 255)
        return Color.rgb(255, green, blue)
    }

    /** Alpha (0-255) of the warm tint layer. */
    fun tintAlpha(intensity: Float): Int = (intensity.coerceIn(0f, 1f) * 255f).toInt()

    /** Alpha (0-255) of the matte grain layer. */
    fun grainAlpha(grain: Float): Int = (grain.coerceIn(0f, 1f) * 255f * 0.40f).toInt()

    /** Alpha (0-255) of the dimming layer. */
    fun dimAlpha(dim: Float): Int = (dim.coerceIn(0f, 0.75f) * 255f).toInt()
}
