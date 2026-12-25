package com.example.util

import android.content.Context
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.provider.DocumentsContract
import java.io.File
import java.io.IOException
import java.nio.ByteBuffer
import java.nio.charset.CharacterCodingException
import java.nio.charset.Charset

/**
 * Lyrics files: `<song name>.lrc` in the same folder as the song, as Neo for Windows puts them
 * there ("Copy to folder" and "Phone sync") and other players expect them.
 */
object LyricsFile {
    /** Far more than any lyrics; anything bigger isn't a lyrics file. */
    private const val MAX_BYTES = 1024 * 1024

    /** The text of the song's .lrc file, or null if it has none (or Neo may not read it). */
    fun read(context: Context, sourceUri: String?, filePath: String): String? {
        for (uri in candidates(context, sourceUri, filePath)) {
            val bytes = try {
                ParcelFileDescriptor.AutoCloseInputStream(SongFiles.open(context, uri)).use { input ->
                    val out = java.io.ByteArrayOutputStream()
                    val buffer = ByteArray(16 * 1024)
                    while (out.size() <= MAX_BYTES) {
                        val n = input.read(buffer)
                        if (n < 0) break
                        out.write(buffer, 0, n)
                    }
                    out.toByteArray()
                }
            } catch (e: IOException) {
                continue // the usual case: no such file
            } catch (e: SecurityException) {
                continue
            }
            if (bytes.size <= MAX_BYTES) decode(bytes).takeIf { it.isNotBlank() }?.let { return it }
        }
        return null
    }

    /**
     * Android only lets Neo read a file that isn't music through a folder the user picked, so the
     * file is looked up inside those folders; a plain path works on older versions only.
     */
    private fun candidates(context: Context, sourceUri: String?, filePath: String): List<Uri> {
        val source = sourceUri?.takeIf { it.startsWith("content://") } ?: filePath.takeIf { it.startsWith("content://") }
        val out = LinkedHashSet<Uri>()
        if (source != null) {
            val uri = Uri.parse(source)
            try {
                if (DocumentsContract.isTreeUri(uri)) {
                    lrcName(DocumentsContract.getDocumentId(uri))?.let { out += DocumentsContract.buildDocumentUriUsingTree(uri, it) }
                } else if (DocumentsContract.isDocumentUri(context, uri)) {
                    lrcName(DocumentsContract.getDocumentId(uri))?.let { id -> UriGrants.inFolder(context, id)?.let { out += it } }
                }
            } catch (e: IllegalArgumentException) {
                // not a document with a usable id
            }
        }
        if (filePath.startsWith("/")) {
            lrcName(filePath)?.let { path ->
                documentId(path)?.let { id -> UriGrants.inFolder(context, id)?.let { out += it } }
                out += Uri.fromFile(File(path))
            }
        }
        return out.toList()
    }

    /** "…/01 Song.flac" -> "…/01 Song.lrc"; null for a name without an extension. */
    fun lrcName(song: String): String? {
        val dot = song.lastIndexOf('.')
        if (dot <= song.lastIndexOf('/')) return null
        return song.substring(0, dot) + ".lrc"
    }

    /** The storage provider's id for a path: "/storage/emulated/0/Music/a" -> "primary:Music/a". */
    fun documentId(path: String): String? {
        val internal = "/storage/emulated/0/"
        if (path.startsWith(internal)) return "primary:" + path.removePrefix(internal)
        val rest = path.removePrefix("/storage/")
        if (rest == path || !rest.contains('/')) return null
        return rest.substringBefore('/') + ":" + rest.substringAfter('/')
    }

    /** UTF-8, UTF-16 with a byte order mark, else Windows-1252. */
    fun decode(bytes: ByteArray): String {
        fun starts(vararg b: Int) = bytes.size >= b.size && b.indices.all { bytes[it] == b[it].toByte() }
        return when {
            starts(0xEF, 0xBB, 0xBF) -> String(bytes, 3, bytes.size - 3, Charsets.UTF_8)
            starts(0xFF, 0xFE) -> String(bytes, 2, bytes.size - 2, Charsets.UTF_16LE)
            starts(0xFE, 0xFF) -> String(bytes, 2, bytes.size - 2, Charsets.UTF_16BE)
            else -> try {
                Charsets.UTF_8.newDecoder().decode(ByteBuffer.wrap(bytes)).toString()
            } catch (e: CharacterCodingException) {
                String(bytes, Charset.forName("windows-1252"))
            }
        }
    }

    /** Which lyrics to show: synced ones win, then the .lrc file, then the ones in the song's tags. */
    fun best(file: String?, embedded: String?): String? {
        val usable = listOfNotNull(file, embedded).filter { it.isNotBlank() }
        return usable.firstOrNull { LrcParser.parse(it).isSynchronized } ?: usable.firstOrNull()
    }
}
