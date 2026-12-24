package com.example.util

import android.content.Context
import android.database.Cursor
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.CancellationSignal
import android.os.DeadObjectException
import android.os.ParcelFileDescriptor
import java.io.File
import java.io.FileInputStream
import java.io.FileNotFoundException
import java.io.IOException
import java.nio.ByteBuffer
import java.nio.channels.FileChannel

/**
 * Opens song files without tying Neo's life to the storage provider.
 *
 * ContentResolver.openFileDescriptor() keeps a "stable" link to the provider for as long as the
 * file is open. The player keeps the current song open even while paused, and when Android restarts
 * the storage provider it kills every app with such a link ("DEPENDENCY DIED" in the exit history,
 * about once a day on the user's phone). Opening through an *unstable* client gives a plain file
 * descriptor that stays valid when the provider goes away.
 */
object SongFiles {

    /** @throws FileNotFoundException if the song is gone, SecurityException if access was lost. */
    @Throws(IOException::class)
    fun open(context: Context, uri: Uri): ParcelFileDescriptor {
        if (uri.scheme != "content") {
            val path = uri.path ?: throw FileNotFoundException("No path in $uri")
            return ParcelFileDescriptor.open(File(path), ParcelFileDescriptor.MODE_READ_ONLY)
        }
        return try {
            openUnstable(context, uri)
        } catch (e: DeadObjectException) {
            // The provider died during this very call. It restarts on demand, so ask once more.
            try {
                openUnstable(context, uri)
            } catch (again: DeadObjectException) {
                throw IOException("Storage provider unavailable for $uri", again)
            }
        } catch (e: IllegalArgumentException) {
            // ExternalStorageProvider reports a missing file this way ("Failed to determine if ... is child of ...").
            throw FileNotFoundException(e.message ?: uri.toString()).apply { initCause(e) }
        }
    }

    /** Runs a provider query without a stable link to the provider; null if it returned nothing. */
    fun <T> query(context: Context, uri: Uri, projection: Array<String>, read: (Cursor) -> T): T? {
        val client = context.contentResolver.acquireUnstableContentProviderClient(uri) ?: return null
        return client.use { it.query(uri, projection, null, null, null)?.use(read) }
    }

    private fun openUnstable(context: Context, uri: Uri): ParcelFileDescriptor {
        val client = context.contentResolver.acquireUnstableContentProviderClient(uri)
            ?: throw FileNotFoundException("No provider for $uri")
        return client.use {
            it.openFile(uri, "r", null as CancellationSignal?) ?: throw FileNotFoundException("Nothing returned for $uri")
        }
    }

    /**
     * Some downloaders save an MP4 (AAC) file as ".mp3" and put an ID3 tag in front of it. Nothing on
     * Android recognises that. Returns where the real MP4 data starts, or 0 for any normal file.
     */
    fun mp4OffsetBehindId3(channel: FileChannel): Long {
        val head = readAt(channel, 0, 10) ?: return 0
        if (head[0] != 'I'.code.toByte() || head[1] != 'D'.code.toByte() || head[2] != '3'.code.toByte()) return 0
        // The tag size is stored as four 7-bit bytes and leaves out the 10-byte header.
        val size = (6..9).fold(0L) { acc, i -> (acc shl 7) or (head[i].toLong() and 0x7F) }
        val start = 10 + size
        val box = readAt(channel, start, 8) ?: return 0
        return if (String(box, 4, 4, Charsets.ISO_8859_1) == "ftyp") start else 0
    }

    private fun readAt(channel: FileChannel, position: Long, count: Int): ByteArray? {
        val buffer = ByteBuffer.allocate(count)
        while (buffer.hasRemaining()) {
            if (channel.read(buffer, position + buffer.position()) < 0) return null
        }
        return buffer.array()
    }

    /** Points a retriever at a song, using [open] and skipping a misplaced ID3 tag. */
    @Throws(IOException::class)
    fun bind(retriever: MediaMetadataRetriever, context: Context, uri: Uri) {
        open(context, uri).use { pfd ->
            // Not closed here: the descriptor belongs to pfd. The retriever keeps its own duplicate.
            val channel = FileInputStream(pfd.fileDescriptor).channel
            val offset = mp4OffsetBehindId3(channel)
            if (offset > 0) {
                retriever.setDataSource(pfd.fileDescriptor, offset, channel.size() - offset)
            } else {
                retriever.setDataSource(pfd.fileDescriptor)
            }
        }
    }
}
