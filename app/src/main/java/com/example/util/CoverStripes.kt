package com.example.util

import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

/** Picks the four stripe colours of the retro cassette label from a cover's own colours. */
object CoverStripes {
    const val COUNT = 4

    /** Used when a song has no cover. */
    val DEFAULT: List<Int> = listOf(0xFFE59A3F, 0xFFC0441F, 0xFF3DBCC6, 0xFF21393F).map { it.toInt() }

    private const val MIN_DISTANCE = 60.0
    private val FILL_LIGHTNESS = floatArrayOf(0.15f, 0.3f, 0.45f, 0.6f, 0.75f)

    /** One colour found in the cover and how many pixels have it. */
    data class Swatch(val rgb: Int, val population: Int)

    /**
     * The strongest colour comes first, the others follow from light to dark. Colours are used as
     * they are. A cover with too few different colours gets lighter and darker shades of its main one.
     */
    fun pick(swatches: List<Swatch>): List<Int> {
        val usable = swatches.filter { it.population > 0 }
        if (usable.isEmpty()) return DEFAULT
        // Near-white stripes would vanish on the paper label.
        val candidates = usable.filter { hsl(it.rgb)[2] < 0.9f }.ifEmpty { usable }
        val total = candidates.sumOf { it.population.toDouble() }
        val ranked = candidates.sortedByDescending { swatch ->
            val (_, s, l) = hsl(swatch.rgb)
            val chroma = s * (1f - abs(2f * l - 1f))
            sqrt(swatch.population / total) * (0.25 + chroma)
        }

        val chosen = mutableListOf<Int>()
        for (swatch in ranked) {
            if (chosen.size == COUNT) break
            val rgb = swatch.rgb or (0xFF shl 24)
            if (chosen.all { distance(it, rgb) >= MIN_DISTANCE }) chosen += rgb
        }
        val (hue, saturation, _) = hsl(chosen.first())
        while (chosen.size < COUNT) {
            chosen += FILL_LIGHTNESS.map { rgbOf(hue, saturation, it) }
                .maxByOrNull { shade -> chosen.minOf { distance(it, shade) } }!!
        }
        return listOf(chosen.first()) + chosen.drop(1).sortedByDescending { hsl(it)[2] }
    }

    private fun distance(a: Int, b: Int): Double {
        val r = ((a shr 16) and 0xFF) - ((b shr 16) and 0xFF)
        val g = ((a shr 8) and 0xFF) - ((b shr 8) and 0xFF)
        val bl = (a and 0xFF) - (b and 0xFF)
        return sqrt((r * r + g * g + bl * bl).toDouble())
    }

    /** Hue 0..360, saturation 0..1, lightness 0..1. */
    internal fun hsl(rgb: Int): FloatArray {
        val r = ((rgb shr 16) and 0xFF) / 255f
        val g = ((rgb shr 8) and 0xFF) / 255f
        val b = (rgb and 0xFF) / 255f
        val hi = max(r, max(g, b))
        val lo = min(r, min(g, b))
        val l = (hi + lo) / 2f
        val d = hi - lo
        if (d == 0f) return floatArrayOf(0f, 0f, l)
        val s = d / (1f - abs(2f * l - 1f))
        val h = when (hi) {
            r -> ((g - b) / d + 6f) % 6f
            g -> (b - r) / d + 2f
            else -> (r - g) / d + 4f
        } * 60f
        return floatArrayOf(h, s, l)
    }

    private fun rgbOf(h: Float, s: Float, l: Float): Int {
        val c = (1f - abs(2f * l - 1f)) * s
        val x = c * (1f - abs((h / 60f) % 2f - 1f))
        val m = l - c / 2f
        val (r, g, b) = when ((h / 60f).toInt() % 6) {
            0 -> Triple(c, x, 0f)
            1 -> Triple(x, c, 0f)
            2 -> Triple(0f, c, x)
            3 -> Triple(0f, x, c)
            4 -> Triple(x, 0f, c)
            else -> Triple(c, 0f, x)
        }
        fun channel(v: Float) = ((v + m) * 255f + 0.5f).toInt().coerceIn(0, 255)
        return (0xFF shl 24) or (channel(r) shl 16) or (channel(g) shl 8) or channel(b)
    }
}
