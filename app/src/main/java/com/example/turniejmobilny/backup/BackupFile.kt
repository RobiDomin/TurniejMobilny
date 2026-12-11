package com.example.turniejmobilny.backup

import java.io.ByteArrayOutputStream
import java.io.IOException
import java.io.InputStream
import java.nio.ByteBuffer

object BackupFile {
    const val MAX_BYTES = 16 * 1024 * 1024
    const val SIZE_ERROR = "Plik kopii zapasowej przekracza limit 16 MiB."

    class TooLarge : IOException(SIZE_ERROR)

    fun read(input: InputStream, maxBytes: Int = MAX_BYTES): String {
        val bytes = ByteArrayOutputStream()
        val buffer = ByteArray(8192)
        while (true) {
            val count = input.read(buffer)
            if (count < 0) break
            if (count > maxBytes - bytes.size()) throw TooLarge()
            bytes.write(buffer, 0, count)
        }
        return Charsets.UTF_8.newDecoder().decode(ByteBuffer.wrap(bytes.toByteArray())).toString()
    }

    fun encode(json: String): ByteArray = json.toByteArray(Charsets.UTF_8).also {
        if (it.size > MAX_BYTES) throw TooLarge()
    }
}
