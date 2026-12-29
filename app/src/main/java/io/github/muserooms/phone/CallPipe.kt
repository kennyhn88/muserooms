package io.github.muserooms.phone

import android.net.LocalSocket
import android.net.LocalSocketAddress
import android.os.Build
import android.os.Process
import android.system.ErrnoException
import android.system.Os
import android.system.OsConstants
import android.system.StructPollfd
import java.io.Closeable
import java.io.File
import java.io.IOException
import java.nio.ByteBuffer
import java.nio.ByteOrder

/** The two ways of a call's sound, 16 kHz: the caller's comes in, ours goes out. */
internal interface CallPipe : Closeable {
    /** The caller's next block, or null when the pipe is closed or silent for too long. */
    fun read(): ShortArray?
    /** Never waits: a block that finds no room is lost. */
    fun write(samples: ShortArray)
}

/**
 * The connection to callaudio, the small system service that holds the sound devices of the
 * Bluetooth chip, which an app may not open. A message is a block of sound.
 */
internal class CallAudioSocket : CallPipe {
    private val socket = LocalSocket(LocalSocket.SOCKET_SEQPACKET)
    private val fd by lazy { socket.fileDescriptor }

    init {
        try {
            socket.connect(LocalSocketAddress(NAME, LocalSocketAddress.Namespace.RESERVED))
            // Our voice goes only to the system's service.
            if (socket.peerCredentials.uid != Process.SYSTEM_UID) throw IOException("not the system's callaudio")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                Os.fcntlInt(fd, OsConstants.F_SETFL, OsConstants.O_NONBLOCK)
            }
        } catch (e: Exception) {
            close()
            throw e as? IOException ?: IOException(e)
        }
    }

    override fun read(): ShortArray? = try {
        val ready = StructPollfd().also { it.fd = fd; it.events = OsConstants.POLLIN.toShort() }
        val bytes = ByteArray(MAX_BLOCK_BYTES)
        val pollResult = Os.poll(arrayOf(ready), READ_WAIT_MS)
        val readable = pollResult > 0 && (ready.revents.toInt() and OsConstants.POLLIN) != 0
        val count = if (readable) Os.read(fd, bytes, 0, bytes.size) else 0
        if (count <= 0) null
        else ShortArray(count / 2).also { ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN).asShortBuffer().get(it) }
    } catch (_: Exception) {
        null
    }

    override fun write(samples: ShortArray) {
        if (samples.isEmpty()) return
        val bytes = ByteBuffer.allocate(samples.size * 2).order(ByteOrder.LITTLE_ENDIAN)
        bytes.asShortBuffer().put(samples)
        val ready = StructPollfd().also { it.fd = fd; it.events = OsConstants.POLLOUT.toShort() }
        if (Os.poll(arrayOf(ready), 0) <= 0 || (ready.revents.toInt() and OsConstants.POLLOUT) == 0) return
        try {
            Os.write(fd, bytes.array(), 0, bytes.capacity())
        } catch (_: ErrnoException) {
            // Full, or closed: then read() tells.
        } catch (_: IOException) {
        }
    }

    override fun close() {
        // Wakes a read() that waits in another thread.
        runCatching { socket.shutdownInput() }
        runCatching { socket.close() }
    }

    companion object {
        private const val NAME = "callaudio"
        private const val MAX_BLOCK_BYTES = 1_280
        private const val READ_WAIT_MS = 1_000

        /** Whether this Echo Show has the service. */
        fun installed() = File("/dev/socket/$NAME").exists()
    }
}
