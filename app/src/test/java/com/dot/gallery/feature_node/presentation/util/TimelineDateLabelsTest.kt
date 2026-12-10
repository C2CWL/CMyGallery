package com.dot.gallery.feature_node.presentation.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TimelineDateLabelsTest {
    private val zh = Locale.SIMPLIFIED_CHINESE
    private val date = Calendar.getInstance(zh).apply {
        clear()
        set(2026, Calendar.DECEMBER, 3, 12, 0, 0)
    }

    @Test
    fun chineseHeadersUseNumericDateAndShortWeekday() {
        fun format(field: SystemDateFormatField): String =
            SimpleDateFormat(requireNotNull(simplifiedChineseTimelinePattern(zh, field)), zh)
                .format(date.time)

        assertEquals("12月", timelineMonthLabel(date, includeYear = false, locale = zh))
        assertEquals("2026年12月", timelineMonthLabel(date, includeYear = true, locale = zh))
        assertEquals("12月3日 · 周四", format(SystemDateFormatField.DEFAULT))
        assertEquals("2026年12月3日 · 周四", format(SystemDateFormatField.EXTENDED))
        assertEquals("周四", format(SystemDateFormatField.WEEKLY))
    }

    @Test
    fun unrelatedFormatsKeepTheirSystemDefault() {
        assertNull(simplifiedChineseTimelinePattern(Locale.US, SystemDateFormatField.DEFAULT))
        assertNull(simplifiedChineseTimelinePattern(Locale.TAIWAN, SystemDateFormatField.DEFAULT))
        assertNull(simplifiedChineseTimelinePattern(zh, SystemDateFormatField.EXIF))
        assertEquals("December 2026", timelineMonthLabel(date, includeYear = true, locale = Locale.US))
    }
}
