package com.dot.gallery.core.metadata

import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.File
import java.io.OutputStream
import java.util.zip.CRC32

/**
 * Removes known optional metadata from ordinary JPEG/PNG files without decoding their pixels.
 * Unknown extensions, invalid checksums and appended payloads fail closed rather than producing a
 * copy claimed to be clean. Color profiles and rendering/animation data are deliberately retained.
 */
internal object StrictPhotoMetadata {
    private val pngMagic = byteArrayOf(0x89.toByte(), 80, 78, 71, 13, 10, 26, 10)
    private val pngRetained = setOf(
        "IHDR", "PLTE", "IDAT", "IEND", "tRNS",
        "cHRM", "gAMA", "iCCP", "sBIT", "sRGB", "cICP", "mDCV", "cLLI",
        "bKGD", "pHYs", "acTL", "fcTL", "fdAT"
    )
    private val pngOptional = setOf("tEXt", "zTXt", "iTXt", "tIME", "caBX", "hIST", "sPLT")
    private val jpegTables = setOf(0xC0, 0xC1, 0xC2, 0xC4, 0xDB, 0xDD, 0xDA)

    fun rewrite(source: File, destination: File, format: MediaContainerFormat, orientation: Int) {
        destination.outputStream().buffered().use { checkFile(source, format, DataOutputStream(it), orientation) }
    }

    fun verify(file: File, format: MediaContainerFormat): Boolean =
        runCatching { checkFile(file, format, null, 1) }.isSuccess

    private fun checkFile(
        source: File,
        format: MediaContainerFormat,
        output: DataOutputStream?,
        orientation: Int
    ) = source.inputStream().buffered().use {
        val input = DataInputStream(it)
        when (format) {
            MediaContainerFormat.JPEG -> jpeg(input, output, orientation)
            MediaContainerFormat.PNG -> png(input, output, orientation)
            else -> error("Unsupported lossless photo format")
        }
        require(input.read() == -1) { "Unexpected appended data" }
    }

    private fun jpeg(input: DataInputStream, output: DataOutputStream?, orientation: Int) {
        require(input.readUnsignedShort() == 0xFFD8)
        output?.writeShort(0xFFD8)
        var inScan = false
        var sawScan = false
        var sawFrame = false
        var sawExif = false
        while (true) {
            var fill = 0
            if (inScan) {
                while (true) {
                    val b = input.readUnsignedByte()
                    if (b == 0xFF) break
                    output?.write(b)
                }
            } else {
                require(input.readUnsignedByte() == 0xFF)
            }
            var marker = input.readUnsignedByte()
            while (marker == 0xFF) {
                fill++
                marker = input.readUnsignedByte()
            }
            if (inScan && (marker == 0 || marker in 0xD0..0xD7)) {
                output?.marker(marker, fill)
                continue
            }
            inScan = false
            if (marker == 0xD9) {
                require(sawFrame && sawScan)
                output?.marker(marker, fill)
                return
            }
            val size = input.readUnsignedShort()
            require(size >= 2)
            val data = ByteArray(size - 2).also(input::readFully)
            if (marker in jpegTables) {
                if (marker in 0xC0..0xC2) {
                    require(!sawFrame)
                    sawFrame = true
                }
                if (marker == 0xDA) {
                    require(sawFrame)
                    if (!sawScan) require(sawExif || orientation == 1)
                    sawScan = true
                    inScan = true
                }
                output?.jpegSegment(marker, fill, data)
                continue
            }
            // Keep everything after the first SOS byte-for-byte for the essence fingerprint.
            require(!sawScan)
            when {
                marker == 0xE0 && data.starts("JFIF\u0000") -> {
                    require(data.size >= 14)
                    val width = data[12].toInt() and 255
                    val height = data[13].toInt() and 255
                    require(data.size == 14 + 3 * width * height)
                    // JFIF thumbnails change the legacy essence digest; don't claim success.
                    require(width == 0 && height == 0)
                    output?.jpegSegment(marker, fill, data)
                }
                marker == 0xE2 && data.starts("ICC_PROFILE\u0000") -> {
                    require(data.size > 14)
                    output?.jpegSegment(marker, fill, data)
                }
                marker == 0xEE && data.starts("Adobe") -> {
                    require(data.size == 12)
                    output?.jpegSegment(marker, fill, data)
                }
                marker == 0xE1 && data.starts("Exif\u0000\u0000") -> {
                    require(!sawExif)
                    sawExif = true
                    if (output != null && orientation != 1) {
                        output.jpegSegment(marker, 0, jpegExif + tiffOrientation(orientation))
                    } else if (output == null) {
                        require(isCanonicalOrientation(data, jpegExif))
                    }
                }
                marker == 0xE1 && data.starts("http://ns.adobe.com/xap/1.0/\u0000") ||
                    marker == 0xE1 && data.starts("http://ns.adobe.com/xmp/extension/\u0000") ||
                    marker == 0xFE -> require(output != null)
                else -> error("Unknown or unsupported JPEG extension")
            }
        }
    }

    private fun png(input: DataInputStream, output: DataOutputStream?, orientation: Int) {
        require(ByteArray(8).also(input::readFully).contentEquals(pngMagic))
        output?.write(pngMagic)
        var first = true
        var sawImageData = false
        var sawExif = false
        val bytes = ByteArray(8192)
        while (true) {
            val length = input.readInt()
            require(length >= 0)
            val type = ByteArray(4).also(input::readFully)
            val name = type.toString(Charsets.US_ASCII)
            if (first) require(name == "IHDR" && length == 13) else require(name != "IHDR")
            first = false
            val retain = name in pngRetained
            require(retain || name in pngOptional || name == "eXIf")
            require(output != null || retain || name == "eXIf")
            if (retain) {
                output?.writeInt(length)
                output?.write(type)
            }
            if (name == "IDAT") sawImageData = true
            if (name == "eXIf") {
                require(!sawExif)
                sawExif = true
            }
            val crc = CRC32().also { it.update(type) }
            val canonicalExif = if (name == "eXIf" && output == null) {
                require(length == 26)
                ByteArray(length)
            } else null
            var remaining = length
            while (remaining > 0) {
                val count = minOf(bytes.size, remaining)
                input.readFully(bytes, 0, count)
                crc.update(bytes, 0, count)
                if (retain) output?.write(bytes, 0, count)
                canonicalExif?.let { bytes.copyInto(it, length - remaining, 0, count) }
                remaining -= count
            }
            val expectedCrc = input.readInt()
            require(expectedCrc == crc.value.toInt())
            if (retain) output?.writeInt(expectedCrc)
            if (name == "eXIf") {
                if (canonicalExif != null) require(isCanonicalOrientation(canonicalExif, byteArrayOf()))
                if (output != null && orientation != 1) output.pngChunk(type, tiffOrientation(orientation))
            }
            if (name == "IEND") {
                require(length == 0 && sawImageData && (sawExif || orientation == 1))
                return
            }
        }
    }

    private val jpegExif = "Exif\u0000\u0000".toByteArray(Charsets.US_ASCII)

    private fun isCanonicalOrientation(bytes: ByteArray, prefix: ByteArray): Boolean =
        (2..8).any { bytes.contentEquals(prefix + tiffOrientation(it)) }

    private fun tiffOrientation(orientation: Int): ByteArray {
        require(orientation in 2..8)
        return byteArrayOf(
            0x4D, 0x4D, 0, 42, 0, 0, 0, 8, // big-endian TIFF; IFD0 at offset 8
            0, 1, 1, 0x12, 0, 3, 0, 0, 0, 1, // one SHORT: Orientation
            0, orientation.toByte(), 0, 0, 0, 0, 0, 0 // no next IFD or thumbnail
        )
    }

    private fun DataOutputStream.pngChunk(type: ByteArray, data: ByteArray) {
        writeInt(data.size)
        write(type)
        write(data)
        writeInt(CRC32().also { it.update(type); it.update(data) }.value.toInt())
    }

    private fun OutputStream.marker(marker: Int, fill: Int) {
        repeat(fill + 1) { write(255) }
        write(marker)
    }

    private fun DataOutputStream.jpegSegment(marker: Int, fill: Int, data: ByteArray) {
        marker(marker, fill)
        writeShort(data.size + 2)
        write(data)
    }

    private fun ByteArray.starts(value: String): Boolean =
        value.toByteArray(Charsets.US_ASCII).let { prefix ->
            size >= prefix.size && prefix.indices.all { this[it] == prefix[it] }
        }
}
