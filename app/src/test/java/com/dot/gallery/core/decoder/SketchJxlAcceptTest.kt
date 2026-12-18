package com.dot.gallery.core.decoder

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SketchJxlAcceptTest {
    private val codestream = byteArrayOf(0xFF.toByte(), 0x0A, 0, 0)
    private val container = byteArrayOf(0, 0, 0, 0x0C, 0x4A, 0x58, 0x4C, 0x20, 0x0D, 0x0A, 0x87.toByte(), 0x0A)

    @Test
    fun jpegPreviewDoesNotUseNativeJxlDecoder() {
        val jpeg = byteArrayOf(0xFF.toByte(), 0xD8.toByte(), 0xFF.toByte(), 0)
        assertFalse(SketchJxlDecoder.Factory.accepts("image/jxl", jpeg))
    }

    @Test
    fun genuineJxlCodestreamAndContainerUseJxlDecoder() {
        assertTrue(SketchJxlDecoder.Factory.accepts("image/jxl", codestream))
        assertTrue(SketchJxlDecoder.Factory.accepts("image/jxl", container))
    }

    @Test
    fun missingMimeAndIncompleteHeadersDoNotClaimTheRequest() {
        assertFalse(SketchJxlDecoder.Factory.accepts(null, codestream))
        assertFalse(SketchJxlDecoder.Factory.accepts("image/jpeg", codestream))
        assertFalse(SketchJxlDecoder.Factory.accepts("image/jxl", byteArrayOf()))
        assertFalse(SketchJxlDecoder.Factory.accepts("image/jxl", container.copyOf(11)))
    }
}
