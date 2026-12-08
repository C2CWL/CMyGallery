package com.dot.gallery.core.backup

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

class BackupProtectionTest {
    @Test
    fun backupDefaultsToEncryptionAndRejectsMissingOrMismatchedPasswords() {
        assertNull(BackupExportProtection.prepare(includesVaults = false, password = "", confirmation = ""))
        assertNull(BackupExportProtection.prepare(includesVaults = false, password = "秘密", confirmation = "不匹配"))
        assertEquals(
            "rfbk",
            BackupExportProtection.prepare(includesVaults = false, password = "秘密", confirmation = "秘密")?.extension
        )
    }

    @Test
    fun explicitPlaintextOptOutNeverAllowsVaults() {
        assertEquals(
            BackupExportProtection.ExplicitPlaintext,
            BackupExportProtection.prepare(false, false, "", "")
        )
        assertNull(BackupExportProtection.prepare(false, true, "", ""))
        assertTrue(BackupExportProtection.prepare(false, true, "秘密", "秘密") is BackupExportProtection.Encrypted)
    }

    @Test
    fun encryptsZipDirectlyAndPreservesPayloadAcrossChunks() = runBlocking {
        val payload = java.util.Random(12L).let { random ->
            ByteArray(2_200_000).also(random::nextBytes)
        }
        val output = ByteArrayOutputStream()
        BackupCrypto.writeEncrypted(output, "strong portable password") { encrypted ->
            ZipOutputStream(encrypted).use { zip ->
                zip.putNextEntry(ZipEntry("manifest.json"))
                zip.write("private manifest".toByteArray())
                zip.closeEntry()
                zip.putNextEntry(ZipEntry("encrypted payload"))
                zip.write(payload)
                zip.closeEntry()
            }
        }
        val ciphertext = output.toByteArray()
        assertTrue(BackupCrypto.isEncrypted(ciphertext))
        assertFalse(ciphertext.toString(Charsets.ISO_8859_1).contains("private manifest"))
        val decrypted = ByteArrayOutputStream()
        BackupCrypto.decrypt(ciphertext.inputStream(), decrypted, "strong portable password")
        ZipInputStream(decrypted.toByteArray().inputStream()).use { zip ->
            assertEquals("manifest.json", zip.nextEntry.name)
            assertEquals("private manifest", zip.readBytes().toString(Charsets.UTF_8))
            assertEquals("encrypted payload", zip.nextEntry.name)
            assertArrayEquals(payload, zip.readBytes())
        }
    }

    @Test
    fun failedWriterDoesNotPublishItsFinalBufferedChunk() = runBlocking {
        val output = ByteArrayOutputStream()
        val failure = runCatching {
            BackupCrypto.writeEncrypted(output, "password") { encrypted ->
                encrypted.write("confidential".toByteArray())
                encrypted.close()
                throw IOException("archive failed")
            }
        }
        assertTrue(failure.exceptionOrNull() is IOException)
        assertEquals(38, output.size()) // RFBKP1 header, no partial payload
    }

    @Test
    fun rejectsIncompleteLengthWithoutAllocatingUntrustedChunk() {
        val output = ByteArrayOutputStream()
        BackupCrypto.encrypt("test payload".byteInputStream(), output, "password")
        val corrupted = output.toByteArray().copyOf(39)
        assertTrue(
            runCatching { BackupCrypto.decrypt(corrupted.inputStream(), ByteArrayOutputStream(), "password") }.isFailure
        )
    }
}
