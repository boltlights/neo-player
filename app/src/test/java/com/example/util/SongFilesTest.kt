package com.example.util

import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.File
import java.io.FileInputStream

class SongFilesTest {

    private fun offsetOf(content: ByteArray): Long {
        val file = File.createTempFile("song", ".mp3")
        try {
            file.writeBytes(content)
            return FileInputStream(file).use { SongFiles.mp4OffsetBehindId3(it.channel) }
        } finally {
            file.delete()
        }
    }

    // As in the real files: ID3v2.3, tag size 2048.
    private val id3 = byteArrayOf(0x49, 0x44, 0x33, 3, 0, 0, 0, 0, 0x10, 0) + ByteArray(2048)
    private val ftyp = byteArrayOf(0, 0, 0, 0x1c) + "ftypisom".toByteArray()

    @Test fun mp4BehindId3IsFound() = assertEquals(2058L, offsetOf(id3 + ftyp))
    @Test fun realMp3IsLeftAlone() = assertEquals(0L, offsetOf(id3 + byteArrayOf(-1, -5, -112, 0) + ByteArray(20)))
    @Test fun plainMp4IsLeftAlone() = assertEquals(0L, offsetOf(ftyp))
    @Test fun shortFilesAreLeftAlone() {
        assertEquals(0L, offsetOf(ByteArray(0)))
        assertEquals(0L, offsetOf(id3))
    }
}
