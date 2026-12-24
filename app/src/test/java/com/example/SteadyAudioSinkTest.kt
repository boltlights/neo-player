package com.example

import androidx.media3.exoplayer.audio.AudioSink
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.lang.reflect.Proxy
import java.nio.ByteBuffer

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class SteadyAudioSinkTest {

    /** Takes up to [room] bytes per call and, like DefaultAudioSink, refuses a new buffer mid-way. */
    private class Fake {
        val written = mutableListOf<Byte>()
        var room = 2
        var flushes = 0
        private var pending: ByteBuffer? = null

        val sink = Proxy.newProxyInstance(javaClass.classLoader, arrayOf(AudioSink::class.java)) { _, method, args ->
            when (method.name) {
                "handleBuffer" -> {
                    val buffer = args[0] as ByteBuffer
                    require(pending == null || pending === buffer)
                    repeat(minOf(room, buffer.remaining())) { written += buffer.get() }
                    pending = if (buffer.hasRemaining()) buffer else null
                    pending == null
                }
                "flush" -> { flushes++; pending = null; null }
                else -> null
            }
        } as AudioSink
    }

    private fun bytes(vararg b: Int) = ByteBuffer.wrap(ByteArray(b.size) { b[it].toByte() })

    @Test
    fun ordinaryPlaybackPassesEverythingThrough() {
        val fake = Fake()
        val sink = SteadyAudioSink(fake.sink)
        val a = bytes(1, 2, 3)
        assertFalse(sink.handleBuffer(a, 0, 1))
        assertTrue(sink.handleBuffer(a, 0, 1))
        assertTrue(sink.handleBuffer(bytes(4, 5), 10, 1))
        assertEquals(listOf<Byte>(1, 2, 3, 4, 5), fake.written)
    }

    @Test
    fun replacedBufferIsFinishedFirst() {
        val fake = Fake()
        val sink = SteadyAudioSink(fake.sink)
        assertFalse(sink.handleBuffer(bytes(1, 2, 3, 4, 5), 0, 1))
        val b = bytes(6)
        assertFalse(sink.handleBuffer(b, 10, 1)) // still finishing the first one
        assertTrue(sink.handleBuffer(b, 10, 1))
        assertEquals(listOf<Byte>(1, 2, 3, 4, 5, 6), fake.written)
        assertEquals(0, fake.flushes)
    }

    @Test
    fun flushForgetsTheOldBuffer() {
        val fake = Fake()
        val sink = SteadyAudioSink(fake.sink)
        assertFalse(sink.handleBuffer(bytes(1, 2, 3), 0, 1))
        sink.flush()
        assertTrue(sink.handleBuffer(bytes(9), 50, 1))
        assertEquals(listOf<Byte>(1, 2, 9), fake.written)
    }
}
