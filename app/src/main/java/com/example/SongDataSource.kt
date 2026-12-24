package com.example

import android.content.Context
import android.net.Uri
import android.os.ParcelFileDescriptor
import androidx.media3.common.C
import androidx.media3.common.PlaybackException
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.BaseDataSource
import androidx.media3.datasource.DataSource
import androidx.media3.datasource.DataSourceException
import androidx.media3.datasource.DataSpec
import com.example.util.SongFiles
import java.io.FileInputStream
import java.io.FileNotFoundException
import java.io.IOException

/** Feeds the player from [SongFiles]: see there for why Media3's own ContentDataSource isn't used. */
@UnstableApi
class SongDataSource(private val context: Context) : BaseDataSource(/* isNetwork= */ false) {

    class Factory(private val context: Context) : DataSource.Factory {
        override fun createDataSource(): DataSource = SongDataSource(context)
    }

    private var uri: Uri? = null
    private var descriptor: ParcelFileDescriptor? = null
    private var stream: FileInputStream? = null
    private var remaining = 0L
    private var opened = false

    override fun open(dataSpec: DataSpec): Long {
        uri = dataSpec.uri
        transferInitializing(dataSpec)
        try {
            val pfd = SongFiles.open(context, dataSpec.uri)
            descriptor = pfd
            val input = FileInputStream(pfd.fileDescriptor)
            stream = input
            val channel = input.channel
            val start = SongFiles.mp4OffsetBehindId3(channel)
            val available = channel.size() - start - dataSpec.position
            if (available < 0) {
                throw DataSourceException(PlaybackException.ERROR_CODE_IO_READ_POSITION_OUT_OF_RANGE)
            }
            channel.position(start + dataSpec.position)
            remaining = if (dataSpec.length == C.LENGTH_UNSET.toLong()) available else minOf(available, dataSpec.length)
        } catch (e: DataSourceException) {
            throw e
        } catch (e: FileNotFoundException) {
            throw DataSourceException(e, PlaybackException.ERROR_CODE_IO_FILE_NOT_FOUND)
        } catch (e: SecurityException) {
            throw DataSourceException(e, PlaybackException.ERROR_CODE_IO_NO_PERMISSION)
        } catch (e: IOException) {
            throw DataSourceException(e, PlaybackException.ERROR_CODE_IO_UNSPECIFIED)
        }
        opened = true
        transferStarted(dataSpec)
        return remaining
    }

    override fun read(buffer: ByteArray, offset: Int, length: Int): Int {
        if (length == 0) return 0
        if (remaining == 0L) return C.RESULT_END_OF_INPUT
        val count = try {
            stream!!.read(buffer, offset, minOf(remaining, length.toLong()).toInt())
        } catch (e: IOException) {
            throw DataSourceException(e, PlaybackException.ERROR_CODE_IO_UNSPECIFIED)
        }
        if (count < 0) return C.RESULT_END_OF_INPUT
        remaining -= count
        bytesTransferred(count)
        return count
    }

    override fun getUri(): Uri? = uri

    override fun close() {
        uri = null
        try {
            stream?.close()
            descriptor?.close()
        } catch (e: IOException) {
            throw DataSourceException(e, PlaybackException.ERROR_CODE_IO_UNSPECIFIED)
        } finally {
            stream = null
            descriptor = null
            if (opened) {
                opened = false
                transferEnded()
            }
        }
    }
}
