/*
 * SPDX-FileCopyrightText: 2023-2026 IacobIacob01
 * SPDX-License-Identifier: Apache-2.0
 */

package com.dot.gallery.feature_node.presentation.util

import android.content.Context
import android.content.res.Resources
import android.os.Parcelable
import android.text.format.DateFormat
import androidx.core.os.ConfigurationCompat
import kotlinx.parcelize.Parcelize
import java.text.ParseException
import java.text.SimpleDateFormat
import java.time.Instant
import java.time.LocalDate
import java.util.Calendar
import java.util.Locale
import java.util.concurrent.TimeUnit

import androidx.compose.ui.text.intl.Locale as ComposeLocale

fun Long.getDateExt(): DateExt {
    val mediaDate = Calendar.getInstance(ComposeLocale.getCurrentAndroid())
    mediaDate.timeInMillis = this * 1000L
    return DateExt(
        month = mediaDate.getDisplayName(Calendar.MONTH, Calendar.LONG_FORMAT, ComposeLocale.getCurrentAndroid())!!,
        day = mediaDate.get(Calendar.DAY_OF_MONTH),
        year = mediaDate.get(Calendar.YEAR)
    )
}

fun getDateHeader(startDate: DateExt, endDate: DateExt): String {
    return if (startDate.year == endDate.year) {
        if (startDate.month == endDate.month) {
            if (startDate.day == endDate.day) {
                "${startDate.month} ${startDate.day}, ${startDate.year}"
            } else "${startDate.month} ${startDate.day} - ${endDate.day}, ${startDate.year}"
        } else
            "${startDate.month} ${startDate.day} - ${endDate.month} ${endDate.day}, ${startDate.year}"
    } else {
        "${startDate.month} ${startDate.day}, ${startDate.year} - ${endDate.month} ${endDate.day}, ${endDate.year}"
    }
}

fun getMonth(extendedFormat: String, defaultFormat: String, date: String): String {
    return try {
        val dateFormatExtended = SimpleDateFormat(extendedFormat, ComposeLocale.getCurrentAndroid()).parse(date)
        val cal = Calendar.getInstance(ComposeLocale.getCurrentAndroid()).apply { timeInMillis = dateFormatExtended!!.time }
        timelineMonthLabel(cal, includeYear = true, locale = ComposeLocale.getCurrentAndroid())
    } catch (e: ParseException) {
        try {
            val dateFormat = SimpleDateFormat(defaultFormat, ComposeLocale.getCurrentAndroid()).parse(date)
            val cal = Calendar.getInstance(ComposeLocale.getCurrentAndroid()).apply { timeInMillis = dateFormat!!.time }
            timelineMonthLabel(cal, includeYear = false, locale = ComposeLocale.getCurrentAndroid())
        } catch (e: ParseException) {
            ""
        }
    }
}

fun ComposeLocale.Companion.getCurrentAndroid(): Locale {
    return ConfigurationCompat.getLocales(Resources.getSystem().configuration)[0] ?: Locale.getDefault()
}

/**
 * Identifies each user-configurable date/time format field. Used to derive a
 * locale- and clock-aware default pattern from the system when the user has not
 * set a custom value (see [systemDateTimePattern]).
 */
enum class SystemDateFormatField {
    /** Weekday name only (media grid weekly groups). */
    WEEKLY,
    /** Weekday + month + day (media grid classic groups). */
    DEFAULT,
    /** Weekday + month + day + year (media grid, previous years). */
    EXTENDED,
    /** Two lines: "month day" + time (media view header, current year). */
    HEADER,
    /** Two lines: "month day year" + time (media view header, previous years). */
    EXTENDED_HEADER,
    /** "month day, year • time" (EXIF / media info). */
    EXIF,
}

/**
 * Returns the locale-correct time pattern for the current system, honoring the
 * device's 12/24-hour preference. e.g. "h:mm a" or "H:mm".
 */
fun systemTimePattern(context: Context): String {
    val locale = ComposeLocale.getCurrentAndroid()
    val skeleton = if (DateFormat.is24HourFormat(context)) "Hm" else "hm"
    return DateFormat.getBestDateTimePattern(locale, skeleton)
}

/**
 * Returns the locale-correct date pattern for the given [skeleton]
 * (see [android.text.format.DateFormat.getBestDateTimePattern]).
 */
fun systemDatePattern(skeleton: String): String {
    val locale = ComposeLocale.getCurrentAndroid()
    return DateFormat.getBestDateTimePattern(locale, skeleton)
}

/**
 * Derives a system-following pattern for the given [field], combining a
 * locale-correct date portion with the device 12/24-hour time where relevant.
 */
fun systemDateTimePattern(context: Context, field: SystemDateFormatField): String {
    simplifiedChineseTimelinePattern(ComposeLocale.getCurrentAndroid(), field)?.let { return it }
    return when (field) {
        SystemDateFormatField.WEEKLY -> systemDatePattern("EEEE")
        SystemDateFormatField.DEFAULT -> systemDatePattern("MMMMEEEEd")
        SystemDateFormatField.EXTENDED -> systemDatePattern("yMMMEEEd")
        SystemDateFormatField.HEADER ->
            systemDatePattern("MMMMd") + "\n" + systemTimePattern(context)
        SystemDateFormatField.EXTENDED_HEADER ->
            systemDatePattern("yMMMMd") + "\n" + systemTimePattern(context)
        SystemDateFormatField.EXIF ->
            systemDatePattern("yMMMMd") + " • " + systemTimePattern(context)
    }
}

internal fun simplifiedChineseTimelinePattern(locale: Locale, field: SystemDateFormatField): String? {
    if (!locale.isSimplifiedChinese()) return null
    return when (field) {
        SystemDateFormatField.WEEKLY -> "EEE"
        SystemDateFormatField.DEFAULT -> "M'月'd'日 · 'EEE"
        SystemDateFormatField.EXTENDED -> "yyyy'年'M'月'd'日 · 'EEE"
        else -> null
    }
}

internal fun timelineMonthLabel(date: Calendar, includeYear: Boolean, locale: Locale): String {
    val month = date.get(Calendar.MONTH)
    val year = date.get(Calendar.YEAR)
    if (locale.isSimplifiedChinese()) {
        val numericMonth = "${month + 1}月"
        return if (includeYear) "${year}年$numericMonth" else numericMonth
    }
    val name = date.getDisplayName(Calendar.MONTH, Calendar.LONG_FORMAT, locale).orEmpty()
    return if (includeYear) "$name $year" else name
}

/**
 * Resolves a stored date-format preference for non-composable consumers
 * (ViewModels, MediaDistributorImpl flows). A blank stored value means
 * "follow the system" (see #953) and must never reach grouping/formatting
 * code, where it formats every date as "" and collapses all groups into one.
 */
fun resolvedDateFormat(context: Context, raw: String, field: SystemDateFormatField): String =
    if (raw.isBlank()) systemDateTimePattern(context, field) else raw

fun Long.getDate(
    format: CharSequence,
): String {
    val mediaDate = Calendar.getInstance(ComposeLocale.getCurrentAndroid())
    mediaDate.timeInMillis = this * 1000L
    return DateFormat.format(format, mediaDate).toString()
}

fun Long.getMediaAppBarDate(
    format: CharSequence,
    extendedFormat: CharSequence,
): String {
    val locale = ComposeLocale.getCurrentAndroid()
    val mediaDate = Calendar.getInstance(locale)
    mediaDate.timeInMillis = this * 1000L
    return if (mediaDate.get(Calendar.YEAR) != Calendar.getInstance(locale).get(Calendar.YEAR)) {
        DateFormat.format(extendedFormat, mediaDate).toString()
    } else {
        DateFormat.format(format, mediaDate).toString()
    }
}

fun Long.getDate(
    format: String,
    weeklyFormat: String,
    extendedFormat: String,
    stringToday: String,
    stringYesterday: String
): String {
    val locale = ComposeLocale.getCurrentAndroid()
    val currentDate = Calendar.getInstance(locale)
    currentDate.timeInMillis = System.currentTimeMillis()
    val mediaDate = Calendar.getInstance(locale)
    mediaDate.timeInMillis = this * 1000L

    val zone = mediaDate.timeZone.toZoneId()
    val today = Instant.ofEpochMilli(currentDate.timeInMillis).atZone(zone).toLocalDate()
    val mediaDay = Instant.ofEpochMilli(mediaDate.timeInMillis).atZone(zone).toLocalDate()
    return when (timelineDayBucket(mediaDay, today)) {
        TimelineDayBucket.TODAY -> stringToday
        TimelineDayBucket.YESTERDAY -> stringYesterday
        TimelineDayBucket.WEEKDAY -> DateFormat.format(weeklyFormat, mediaDate).toString()
        TimelineDayBucket.DATE -> DateFormat.format(format, mediaDate).toString()
        TimelineDayBucket.EXTENDED_DATE -> DateFormat.format(extendedFormat, mediaDate).toString()
    }
}

fun Long.getMonth(): String {
    val currentDate = Calendar.getInstance(ComposeLocale.getCurrentAndroid()).apply { timeInMillis = System.currentTimeMillis() }
    val mediaDate = Calendar.getInstance(ComposeLocale.getCurrentAndroid()).apply { timeInMillis = this@getMonth * 1000L }
    return timelineMonthLabel(
        mediaDate,
        includeYear = currentDate.get(Calendar.YEAR) != mediaDate.get(Calendar.YEAR),
        locale = ComposeLocale.getCurrentAndroid(),
    )
}

fun Long.getYear(): String {
    val mediaDate = Calendar.getInstance(ComposeLocale.getCurrentAndroid()).apply { timeInMillis = this@getYear * 1000L }
    return mediaDate.get(Calendar.YEAR).toString()
}

fun Long.formatMinSec(): String {
    return if (this == 0L) {
        "00:00"
    } else {
        String.format(
            ComposeLocale.getCurrentAndroid(),
            "%02d:%02d",
            TimeUnit.MILLISECONDS.toMinutes(this),
            TimeUnit.MILLISECONDS.toSeconds(this) -
                    TimeUnit.MINUTES.toSeconds(
                        TimeUnit.MILLISECONDS.toMinutes(this)
                    )
        )
    }
}

fun String?.formatMinSec(): String {
    if (this == null) return ""
    // Try plain numeric millis first
    this.toLongOrNull()?.let { return it.formatMinSec() }
    // Handle HH:MM:SS.mmm or MM:SS.mmm format from cloud providers
    try {
        val parts = this.split(":")
        if (parts.size >= 2) {
            val secParts = parts.last().split(".")
            val seconds = secParts[0].toLong()
            val millis = if (secParts.size > 1) secParts[1].toLong() else 0L
            val minutes = parts[parts.size - 2].toLong()
            val hours = if (parts.size >= 3) parts[parts.size - 3].toLong() else 0L
            val totalMs = (hours * 3600 + minutes * 60 + seconds) * 1000 + millis
            return totalMs.formatMinSec()
        }
    } catch (_: Exception) { }
    return ""
}

private val FILENAME_DATE_REGEX = Regex("""(?<!\d)(\d{4})(\d{2})(\d{2})[_\-](\d{2})(\d{2})(\d{2})(?!\d)""")

/**
 * Attempts to parse a timestamp (epoch millis) from common camera filename patterns
 * such as IMG_20180508_213737.jpg, VID_20180508_213737.mp4, PXL_20180508_213737.jpg, etc.
 * Returns null if the filename does not match a known date pattern.
 */
fun String.parseTimestampFromFilename(): Long? {
    val match = FILENAME_DATE_REGEX.find(this) ?: return null
    val (year, month, day, hour, minute, second) = match.destructured
    return try {
        val y = year.toInt()
        val m = month.toInt()
        val d = day.toInt()
        if (y < 1970 || y > 2100 || m < 1 || m > 12 || d < 1 || d > 31) return null
        val cal = Calendar.getInstance()
        cal.set(y, m - 1, d, hour.toInt(), minute.toInt(), second.toInt())
        cal.set(Calendar.MILLISECOND, 0)
        // A photo cannot be taken in the future. Filename parsing is heuristic and may
        // latch onto numeric IDs (e.g. Facebook exports), so discard future-dated results.
        if (cal.timeInMillis > System.currentTimeMillis()) return null
        cal.timeInMillis
    } catch (_: Exception) {
        null
    }
}

/**
 * Pre-computes date-grouping constants once, then classifies timestamps
 * using a single reusable Calendar for date formatting.
 *
 * Not thread-safe — use from a single coroutine only.
 */
class DateGrouper(
    private val format: String,
    private val weeklyFormat: String,
    private val extendedFormat: String,
    private val stringToday: String,
    private val stringYesterday: String
) {
    private val locale: Locale = ComposeLocale.getCurrentAndroid()
    private val reusableCal: Calendar = Calendar.getInstance(locale)
    private val zone = reusableCal.timeZone.toZoneId()
    private val today = Instant.now().atZone(zone).toLocalDate()

    private val fullDateFormatter = timelineFullDateFormatter(locale)
    private val defaultDayFormat = simplifiedChineseTimelinePattern(locale, SystemDateFormatField.DEFAULT)
    private val fullDayFormat = simplifiedChineseTimelinePattern(locale, SystemDateFormatField.EXTENDED)

    fun localDay(timestampSec: Long): LocalDate =
        Instant.ofEpochSecond(timestampSec).atZone(zone).toLocalDate()

    fun fullDate(day: LocalDate): String = day.format(fullDateFormatter)

    fun classify(day: LocalDate, includeYear: Boolean = false): String {
        reusableCal.timeInMillis = day.atStartOfDay(zone).toInstant().toEpochMilli()
        return when (timelineDayBucket(day, today)) {
            TimelineDayBucket.TODAY -> stringToday
            TimelineDayBucket.YESTERDAY -> stringYesterday
            TimelineDayBucket.WEEKDAY -> DateFormat.format(weeklyFormat, reusableCal).toString()
            TimelineDayBucket.DATE -> DateFormat.format(
                if (includeYear && format == defaultDayFormat) fullDayFormat ?: format else format,
                reusableCal,
            ).toString()
            TimelineDayBucket.EXTENDED_DATE -> DateFormat.format(extendedFormat, reusableCal).toString()
        }
    }
}

@Parcelize
data class DateExt(val month: String, val day: Int, val year: Int): Parcelable
