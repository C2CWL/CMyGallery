package com.dot.gallery.feature_node.presentation.util

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class BackportedMediaPoliciesTest {
    @Test
    fun futureMediaIsNotTodayAndNextYearKeepsYear() {
        val today = LocalDate.of(2026, 3, 8)
        assertEquals(TimelineDayBucket.TODAY, timelineDayBucket(today, today))
        assertEquals(TimelineDayBucket.YESTERDAY, timelineDayBucket(today.minusDays(1), today))
        assertEquals(TimelineDayBucket.WEEKDAY, timelineDayBucket(today.minusDays(6), today))
        assertEquals(TimelineDayBucket.DATE, timelineDayBucket(today.minusDays(7), today))
        assertEquals(TimelineDayBucket.DATE, timelineDayBucket(today.plusDays(1), today))
        assertEquals(TimelineDayBucket.EXTENDED_DATE, timelineDayBucket(today.plusYears(1), today))
    }

    @Test
    fun androidSharesUseOneValidMimeType() {
        assertEquals("image/jpeg", shareMimeType(listOf("IMAGE/JPEG", "image/jpeg")))
        assertEquals("image/*", shareMimeType(listOf("image/png", "image/jpeg")))
        assertEquals("*/*", shareMimeType(listOf("image/png", "video/mp4")))
        assertEquals("*/*", shareMimeType(listOf("broken")))
        assertEquals("*/*", shareMimeType(emptyList()))
    }
}
