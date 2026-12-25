package com.example.util

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class LyricsFileTest {

    @get:Rule val folder = TemporaryFolder()

    @Test
    fun names() {
        assertEquals("primary:Music/A/012-01. Song.lrc", LyricsFile.lrcName("primary:Music/A/012-01. Song.flac"))
        assertNull(LyricsFile.lrcName("/Music/Vol. 1/Song"))
        assertEquals("primary:Music/a.lrc", LyricsFile.documentId("/storage/emulated/0/Music/a.lrc"))
        assertEquals("1234-ABCD:Music/a.lrc", LyricsFile.documentId("/storage/1234-ABCD/Music/a.lrc"))
        assertNull(LyricsFile.documentId("/data/a.lrc"))
    }

    @Test
    fun readsTheFileNextToTheSong() {
        val context = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.content.Context>()
        val song = folder.newFile("001-a.flac")
        // Android paths start with "/"; on Windows that means leaving out the drive.
        val path = song.path.replace(File.separatorChar, '/').substringAfter(':')
        assertNull(LyricsFile.read(context, null, path))
        folder.newFile("001-a.lrc").writeText("[00:01.50]Hello\r\n")
        assertEquals("[00:01.50]Hello\r\n", LyricsFile.read(context, null, path))
    }

    @Test
    fun decodesOtherEncodings() {
        assertEquals("café", LyricsFile.decode("café".toByteArray(Charsets.UTF_8)))
        assertEquals("café", LyricsFile.decode("café".toByteArray(charset("windows-1252"))))
        assertEquals("ሰላም", LyricsFile.decode(byteArrayOf(-1, -2) + "ሰላም".toByteArray(Charsets.UTF_16LE)))
    }

    @Test
    fun syncedLyricsWin() {
        val synced = "[00:01.00]a"
        assertEquals(synced, LyricsFile.best("plain", synced))
        assertEquals(synced, LyricsFile.best(synced, "[00:02.00]b"))
        assertEquals("plain", LyricsFile.best("plain", "other"))
        assertEquals("other", LyricsFile.best(null, "other"))
        assertNull(LyricsFile.best(null, ""))
    }
}
