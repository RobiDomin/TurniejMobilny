package com.example.turniejmobilny.backup

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import java.nio.charset.CharacterCodingException

class BackupFileTest {
    @Test
    fun `caps input by bytes and allows a document exactly at the limit`() {
        val text = "Łódź"
        val bytes = text.toByteArray()
        assertEquals(text, BackupFile.read(bytes.inputStream(), maxBytes = bytes.size))
        assertThrows(BackupFile.TooLarge::class.java) {
            BackupFile.read(bytes.inputStream(), maxBytes = bytes.size - 1)
        }
    }

    @Test
    fun `rejects invalid utf8`() {
        assertThrows(CharacterCodingException::class.java) {
            BackupFile.read(byteArrayOf(0xC3.toByte(), 0x28).inputStream())
        }
    }
}
