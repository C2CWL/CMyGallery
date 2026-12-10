/*
 * SPDX-FileCopyrightText: 2023-2026 IacobIacob01
 * SPDX-License-Identifier: Apache-2.0
 */
package com.dot.gallery.feature_node.presentation.util

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale
import java.time.temporal.ChronoUnit

internal enum class TimelineDayBucket { TODAY, YESTERDAY, WEEKDAY, DATE, EXTENDED_DATE }

/** Future dates use an absolute date; count calendar days, not 24-hour intervals. */
internal fun timelineDayBucket(mediaDay: LocalDate, today: LocalDate): TimelineDayBucket =
    when (ChronoUnit.DAYS.between(mediaDay, today)) {
        0L -> TimelineDayBucket.TODAY
        1L -> TimelineDayBucket.YESTERDAY
        in 2L..6L -> TimelineDayBucket.WEEKDAY
        else -> if (mediaDay.year == today.year) TimelineDayBucket.DATE else TimelineDayBucket.EXTENDED_DATE
    }


internal fun timelineFullDateFormatter(locale: Locale): DateTimeFormatter =
    if (locale.isSimplifiedChinese()) {
        DateTimeFormatter.ofPattern("uuuu'年'M'月'd'日'", locale)
    } else {
        DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(locale)
    }

internal fun timelineSecondaryDate(label: String, fullDate: String): String? =
    fullDate.takeUnless { it in label }

internal fun Locale.isSimplifiedChinese(): Boolean =
    language == "zh" && (script == "Hans" ||
        (script.isEmpty() && country !in setOf("TW", "HK", "MO")))
