package com.dot.gallery.metadata

import com.dot.gallery.core.metadata.MediaContainerFormat
import com.dot.gallery.core.metadata.MediaEssenceFingerprint
import com.dot.gallery.core.metadata.StrictPhotoMetadata
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.awt.image.BufferedImage
import java.io.ByteArrayOutputStream
import java.io.DataOutputStream
import java.util.zip.CRC32
import javax.imageio.ImageIO

class StrictPhotoMetadataTest {
    @get:Rule val temp = TemporaryFolder()

    @Test fun jpegRemovesCommentAndExifButPreservesDirectionAndPixels() {
        val format = MediaContainerFormat.JPEG
        val base = image("jpeg")
        val inputExif = "Exif\u0000\u0000".toByteArray() + "FakeExifPrivateComment".toByteArray()
        val original = temp.newFile().apply {
            writeBytes(base.copyOfRange(0, 2) + segment(0xE1, inputExif) +
                segment(0xFE, "my private comment".toByteArray()) + base.copyOfRange(2, base.size))
        }
        val clean = temp.newFile()
        StrictPhotoMetadata.rewrite(original, clean, format, orientation = 6)
        assertFalse(StrictPhotoMetadata.verify(original, format))
        assertTrue(StrictPhotoMetadata.verify(clean, format))
        assertFalse(clean.readBytes().toString(Charsets.ISO_8859_1).contains("PrivateComment"))
        assertArrayEquals(byteArrayOf(0, 6), clean.readBytes().copyOfRange(30, 32))
        assertEquals(MediaEssenceFingerprint.calculate(original, format), MediaEssenceFingerprint.calculate(clean, format))
        assertEquals(ImageIO.read(original).getRGB(0, 0), ImageIO.read(clean).getRGB(0, 0))
    }

    @Test fun pngRemovesTextAndPreservesPixels() {
        val format = MediaContainerFormat.PNG
        val base = image("png")
        val original = temp.newFile().apply {
            writeBytes(base.copyOfRange(0, 33) + chunk("tEXt", "Author\u0000private".toByteArray()) +
                base.copyOfRange(33, base.size))
        }
        val clean = temp.newFile()
        StrictPhotoMetadata.rewrite(original, clean, format, orientation = 1)
        assertFalse(StrictPhotoMetadata.verify(original, format))
        assertTrue(StrictPhotoMetadata.verify(clean, format))
        assertArrayEquals(base, clean.readBytes())
    }

    @Test fun rejectsUnknownExtensionsAndTrailingPayloads() {
        for ((name, format) in listOf("jpeg" to MediaContainerFormat.JPEG, "png" to MediaContainerFormat.PNG)) {
            val base = image(name)
            val unknown = if (name == "jpeg") segment(0xE3, "opaque".toByteArray()) else chunk("prIV", byteArrayOf(1))
            val split = if (name == "jpeg") 2 else 33
            for (payload in listOf(base + byteArrayOf(1), base.copyOfRange(0, split) + unknown + base.copyOfRange(split, base.size))) {
                val original = temp.newFile().apply { writeBytes(payload) }
                assertTrue(runCatching {
                    StrictPhotoMetadata.rewrite(original, temp.newFile(), format, orientation = 1)
                }.isFailure)
                assertFalse(StrictPhotoMetadata.verify(original, format))
            }
        }
    }

    private fun image(type: String): ByteArray = ByteArrayOutputStream().use { output ->
        val image = BufferedImage(2, 2, BufferedImage.TYPE_INT_RGB)
        image.setRGB(0, 0, 0x345678)
        assertTrue(ImageIO.write(image, type, output))
        output.toByteArray()
    }

    private fun segment(marker: Int, content: ByteArray): ByteArray = bytes {
        write(255)
        write(marker)
        writeShort(content.size + 2)
        write(content)
    }

    private fun chunk(name: String, content: ByteArray): ByteArray = bytes {
        val type = name.toByteArray()
        writeInt(content.size)
        write(type)
        write(content)
        writeInt(CRC32().also { it.update(type); it.update(content) }.value.toInt())
    }

    private fun bytes(block: DataOutputStream.() -> Unit): ByteArray = ByteArrayOutputStream().use {
        DataOutputStream(it).use(block)
        it.toByteArray()
    }
}
