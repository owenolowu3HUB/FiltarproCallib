package com.flatcam.app

import kotlin.math.abs
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Framing geometry shared by the photo and video paths, so a saved file matches the frame drawn on screen.
 *
 * Camera2 builds every output stream as a centred crop of the sensor, each with its own shape. The preview,
 * the JPEG and the video stream can therefore see slightly different areas. All aspects here are
 * width / height and must use the same orientation (all as shown on screen, or all as the sensor delivers).
 */
object FrameMath {
    /** Differences smaller than this are pixel rounding, not a different frame. */
    private const val TOLERANCE = 0.004f

    /** Centred crop, as fractions (0..1] of the saved stream's width and height. */
    data class Crop(val fx: Float, val fy: Float) {
        val isFull get() = fx >= 1f - TOLERANCE && fy >= 1f - TOLERANCE
    }

    private fun fit(aspect: Float, maxW: Float, maxH: Float): Pair<Float, Float> =
        if (aspect > maxW / maxH) maxW to maxW / aspect else maxH * aspect to maxH

    /**
     * @param stream aspect of the file being saved
     * @param preview aspect of the picture on screen
     * @param sensor aspect of the sensor's active area
     * @param frame the selected frame ratio, or 0 for "Full frame"
     */
    fun crop(stream: Float, preview: Float, sensor: Float, frame: Float): Crop {
        if (stream <= 0f || preview <= 0f || sensor <= 0f) return Crop(1f, 1f)
        val s = fit(stream, sensor, 1f)
        val p = fit(preview, sensor, 1f)
        val target = if (frame > 0f) frame else preview
        var v = if (frame > 0f) fit(frame, p.first, p.second) else p
        if (v.first > s.first * (1f + TOLERANCE) || v.second > s.second * (1f + TOLERANCE)) {
            v = fit(target, min(v.first, s.first), min(v.second, s.second))
        }
        return Crop((v.first / s.first).coerceIn(0.01f, 1f), (v.second / s.second).coerceIn(0.01f, 1f))
    }

    /** Pixel size of the cropped area of a w x h stream. */
    fun pixels(w: Int, h: Int, c: Crop): Pair<Int, Int> =
        (w * c.fx).roundToInt().coerceIn(1, w) to (h * c.fy).roundToInt().coerceIn(1, h)

    /**
     * A video size that fits inside the cropped area, is a multiple of the encoder's alignment, and is as close
     * as possible to the exact cropped shape. Gives up at most about 4% of the width to get a closer shape.
     */
    fun encodeSize(w: Int, h: Int, c: Crop, alignW: Int, alignH: Int): Pair<Int, Int> {
        val aw = alignW.coerceAtLeast(2)
        val ah = alignH.coerceAtLeast(2)
        val (cw, ch) = pixels(w, h, c)
        val want = cw.toDouble() / ch
        val maxW = cw / aw * aw
        val maxH = ch / ah * ah
        var best = maxW to maxH
        var bestScore = Double.MAX_VALUE
        var tw = maxW
        while (tw >= aw && tw >= (maxW * 0.96).toInt()) {
            val th = ((tw / want) / ah).roundToInt() * ah
            if (th in ah..maxH) {
                val error = abs(tw.toDouble() / th - want) / want
                val lost = (maxW - tw).toDouble() / maxW
                val score = error + lost * 0.02
                if (score < bestScore) { bestScore = score; best = tw to th }
            }
            tw -= aw
        }
        return best
    }
}
