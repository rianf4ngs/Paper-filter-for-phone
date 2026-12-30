package com.paperfilter.app.overlay

import android.content.Context
import android.graphics.BitmapShader
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Shader
import android.view.View
import com.paperfilter.app.data.PaperSettings

/**
 * The actual paper filter, drawn as a non-touchable system overlay window that
 * floats above every other app. Layers, back to front:
 *   1. dimming      – black at low alpha, lowers overall brightness
 *   2. warm tint    – cuts blue light, gives the paper colour
 *   3. matte grain  – fine + coarse noise, softens contrast like a matte film
 */
class PaperOverlayView(context: Context) : View(context) {

    var warmth: Float = 0.55f
    var intensity: Float = 0.40f
    var grain: Float = 0.50f
    var dim: Float = 0.10f

    private val dimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF000000.toInt() }
    private val tintPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val grainPaint = Paint(Paint.ANTI_ALIAS_FLAG)

    private var fineShader: BitmapShader? = null
    private var coarseShader: BitmapShader? = null

    init {
        setWillNotDraw(false)
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        if (fineShader == null) {
            fineShader = BitmapShader(
                PaperNoise.makeFine(), Shader.TileMode.REPEAT, Shader.TileMode.REPEAT
            )
            coarseShader = BitmapShader(
                PaperNoise.makeCoarse(), Shader.TileMode.REPEAT, Shader.TileMode.REPEAT
            )
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val width = width.toFloat()
        val height = height.toFloat()
        if (width <= 0f || height <= 0f) return

        val dimAlpha = PaperFilterMath.dimAlpha(dim)
        if (dimAlpha > 0) {
            dimPaint.alpha = dimAlpha
            canvas.drawRect(0f, 0f, width, height, dimPaint)
        }

        val tintAlpha = PaperFilterMath.tintAlpha(intensity)
        if (tintAlpha > 0) {
            tintPaint.color = PaperFilterMath.tintColor(warmth)
            tintPaint.alpha = tintAlpha
            canvas.drawRect(0f, 0f, width, height, tintPaint)
        }

        val grainAlpha = PaperFilterMath.grainAlpha(grain)
        val fine = fineShader
        if (grainAlpha > 0 && fine != null) {
            grainPaint.shader = fine
            grainPaint.alpha = grainAlpha
            canvas.drawRect(0f, 0f, width, height, grainPaint)

            coarseShader?.let { coarse ->
                grainPaint.shader = coarse
                grainPaint.alpha = (grainAlpha * 0.4f).toInt()
                canvas.drawRect(0f, 0f, width, height, grainPaint)
            }
            grainPaint.shader = null
        }
    }

    fun apply(settings: PaperSettings) {
        warmth = settings.warmth
        intensity = settings.intensity
        grain = settings.grain
        dim = settings.dim
        invalidate()
    }
}
