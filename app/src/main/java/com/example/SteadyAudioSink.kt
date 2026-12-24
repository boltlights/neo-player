package com.example

import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.audio.AudioSink
import androidx.media3.exoplayer.audio.ForwardingAudioSink
import java.nio.ByteBuffer
import java.nio.ByteOrder

/**
 * Keeps playback going when Media3's audio renderer drops a half-written buffer.
 *
 * DefaultAudioSink insists on getting the same buffer again until it is used up, and otherwise throws
 * a bare IllegalArgumentException that stops the player ("Unexpected runtime error"). On the user's
 * phone the renderer breaks that rule every few days. This sink hands DefaultAudioSink its own
 * copy, so when a different buffer turns up it can finish the old one first and nothing is lost.
 *
 * Only used on the playback thread.
 */
@UnstableApi
class SteadyAudioSink(sink: AudioSink) : ForwardingAudioSink(sink) {

    /** The renderer's buffer that [copy] was made from; null when the sink isn't in the middle of one. */
    private var source: ByteBuffer? = null
    private var copy: ByteBuffer = newBuffer(0)
    private var copyTimeUs = 0L
    private var copyUnitCount = 0
    private var reconfigured = false

    override fun handleBuffer(buffer: ByteBuffer, presentationTimeUs: Long, encodedAccessUnitCount: Int): Boolean {
        val pending = source
        if (pending != null && pending !== buffer) {
            if (reconfigured) {
                // The rest is in the previous song's format, which the sink no longer expects.
                timber.log.Timber.tag(TAG).w("Audio buffer replaced after a format change; dropping the rest")
                flush()
            } else {
                if (!super.handleBuffer(copy, copyTimeUs, copyUnitCount)) return false
                source = null
                timber.log.Timber.tag(TAG).w("Audio buffer replaced mid-write; finished the old one first")
            }
        }
        if (source == null) {
            val size = buffer.remaining()
            if (copy.capacity() < size) copy = newBuffer(size)
            copy.clear()
            copy.put(buffer.duplicate())
            copy.flip()
            copyTimeUs = presentationTimeUs
            copyUnitCount = encodedAccessUnitCount
            reconfigured = false
            source = buffer
        }
        val done = super.handleBuffer(copy, copyTimeUs, copyUnitCount)
        if (done) source = null
        return done
    }

    override fun configure(audioSinkConfig: AudioSink.AudioSinkConfig) {
        reconfigured = true
        super.configure(audioSinkConfig)
    }

    override fun flush() {
        source = null
        super.flush()
    }

    override fun reset() {
        source = null
        super.reset()
    }

    private fun newBuffer(size: Int): ByteBuffer = ByteBuffer.allocateDirect(size).order(ByteOrder.LITTLE_ENDIAN)

    private companion object {
        const val TAG = "SteadyAudioSink"
    }
}
