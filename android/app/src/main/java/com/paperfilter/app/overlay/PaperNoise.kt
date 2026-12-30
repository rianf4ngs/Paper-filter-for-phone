package com.paperfilter.app.overlay

import android.graphics.Bitmap
import android.graphics.Color
import java.util.Random

/**
 * Procedural paper grain. A small grey-noise bitmap is tiled across the screen
 * with a repeating shader, which reads as the fine "tooth" of paper (and of a
 * matte screen protector) without needing any bundled image assets.
 */
object PaperNoise {

    fun makeFine(size: Int = 160, seed: Int = 7): Bitmap = make(size, seed, 48)

    fun makeCoarse(size: Int = 384, seed: Int = 1234): Bitmap = make(size, seed, 36)

    private fun make(size: Int, seed: Int, spread: Int): Bitmap {
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val random = Random(seed.toLong())
        val pixels = IntArray(size * size)
        for (i in pixels.indices) {
            val v = 128 + random.nextInt(spread * 2) - spread
            pixels[i] = Color.rgb(v, v, v)
        }
        bitmap.setPixels(pixels, 0, size, 0, 0, size, size)
        return bitmap
    }
}
