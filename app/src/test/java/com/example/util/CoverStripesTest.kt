package com.example.util

import com.example.util.CoverStripes.Swatch
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CoverStripesTest {
    private fun c(hex: Long) = (0xFF000000 or hex).toInt()

    @Test
    fun `a colourful cover keeps its own colours untouched`() {
        val cover = listOf(0xBE040AL, 0x3EA1C9L, 0x0584BAL, 0x01253EL).map { c(it) }
        val stripes = CoverStripes.pick(cover.mapIndexed { i, rgb -> Swatch(rgb, 1000 - i) })
        assertEquals(cover.toSet(), stripes.toSet())
        assertEquals("the vivid red leads", c(0xBE040A), stripes.first())
    }

    @Test
    fun `a single colour cover gets four different shades of that colour`() {
        val stripes = CoverStripes.pick(listOf(Swatch(c(0x237A84), 500)))
        assertEquals(4, stripes.toSet().size)
        val hue = CoverStripes.hsl(c(0x237A84))[0]
        stripes.forEach { assertEquals(hue, CoverStripes.hsl(it)[0], 3f) }
    }

    @Test
    fun `a black and white cover gives greys, never a white stripe`() {
        val stripes = CoverStripes.pick(listOf(Swatch(c(0xFFFFFF), 900), Swatch(c(0x000000), 500)))
        assertEquals(4, stripes.toSet().size)
        stripes.forEach {
            val (_, saturation, lightness) = CoverStripes.hsl(it)
            assertEquals(0f, saturation, 0.02f)
            assertTrue(lightness < 0.9f)
        }
    }

    @Test
    fun `an all white cover still works`() {
        assertEquals(4, CoverStripes.pick(listOf(Swatch(c(0xFFFFFF), 10))).toSet().size)
    }

    @Test
    fun `no cover uses the default stripes`() {
        assertEquals(CoverStripes.DEFAULT, CoverStripes.pick(emptyList()))
    }
}
