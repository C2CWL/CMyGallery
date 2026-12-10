package com.dot.gallery.feature_node.presentation.util

import java.text.SimpleDateFormat
import java.time.LocalDate
import java.util.Calendar
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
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
    @Test
    fun recentHeadingsKeepTheirLabelAndShowTheFullCalendarDate() {
        val today = LocalDate.of(2026, 1, 2)
        val formatter = timelineFullDateFormatter(zh)
        listOf(
            Triple(0L, "今天", "2026年1月2日"),
            Triple(1L, "昨天", "2026年1月1日"),
            Triple(2L, "周三", "2025年12月31日"),
        ).forEachIndexed { index, (offset, label, expected) ->
            val day = today.minusDays(offset)
            assertEquals(
                listOf(TimelineDayBucket.TODAY, TimelineDayBucket.YESTERDAY, TimelineDayBucket.WEEKDAY)[index],
                timelineDayBucket(day, today),
            )
            assertEquals(expected, timelineSecondaryDate(label, day.format(formatter)))
        }
    }

    @Test
    fun absoluteHeadingsDoNotRepeatAnExistingFullDate() {
        assertNull(timelineSecondaryDate("2025年12月3日 · 周三", "2025年12月3日"))
        assertEquals("2026年12月3日", timelineSecondaryDate("12月3日 · 周四", "2026年12月3日"))
        val englishDate = LocalDate.of(2026, 12, 3).format(timelineFullDateFormatter(Locale.US))
        assertTrue(englishDate.contains("2026"))
    }
}
