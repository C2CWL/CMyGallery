package com.dot.gallery.feature_node.presentation.exif

import org.junit.Assert.assertEquals
import org.junit.Test

class MetadataDisplayLabelsTest {
    @Test
    fun commonLabelsUseSimplifiedChinese() {
        assertEquals("EXIF 拍摄信息", metadataDirectoryDisplayName("Exif SubIFD"))
        assertEquals("原始拍摄时间", metadataTagDisplayName("Date/Time Original"))
        assertEquals("焦距", metadataTagDisplayName("Focal Length"))
        assertEquals("GPS 纬度", metadataTagDisplayName("GPS Latitude"))
    }

    @Test
    fun nonStandardNamesAreNotRewritten() {
        assertEquals("JPEG", metadataDirectoryDisplayName("JPEG"))
        assertEquals("Custom MakerNote", metadataTagDisplayName("Custom MakerNote"))
        assertEquals("图像宽度", metadataTagDisplayName("图像宽度"))
    }
}
