package com.example.studyplanner.ui

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/**
 * Everything about turning a deadline (a number of milliseconds) into something
 * a student can read, plus the status used to colour it.
 *
 * It is an enum because the set of cases is small, fixed and known in advance
 * (Kotlin classes deck).
 */
enum class DueStatus { NONE, OVERDUE, TODAY, UPCOMING }

/** Midnight at the start of today, on this phone's clock. */
private fun startOfToday(): Long {
    val calendar = Calendar.getInstance()
    calendar.set(Calendar.HOUR_OF_DAY, 0)
    calendar.set(Calendar.MINUTE, 0)
    calendar.set(Calendar.SECOND, 0)
    calendar.set(Calendar.MILLISECOND, 0)
    return calendar.timeInMillis
}

private const val ONE_DAY_IN_MILLIS = 24L * 60L * 60L * 1000L

/** Is this deadline in the past, today, or still ahead? */
fun dueStatusOf(dueDate: Long?): DueStatus {
    if (dueDate == null) return DueStatus.NONE

    val todayStart = startOfToday()
    val tomorrowStart = todayStart + ONE_DAY_IN_MILLIS

    return when {
        dueDate < todayStart -> DueStatus.OVERDUE
        dueDate < tomorrowStart -> DueStatus.TODAY
        else -> DueStatus.UPCOMING
    }
}

/** "Mon 22 Dec", or "No deadline" when the task has none. */
fun formatDueDate(dueDate: Long?): String {
    if (dueDate == null) return "No deadline"
    return SimpleDateFormat("EEE d MMM", Locale.getDefault()).format(Date(dueDate))
}

/** The sentence shown under a task in the list. */
fun dueLabel(dueDate: Long?): String = when (dueStatusOf(dueDate)) {
    DueStatus.NONE -> "No deadline"
    DueStatus.OVERDUE -> "Overdue · " + formatDueDate(dueDate)
    DueStatus.TODAY -> "Due today"
    DueStatus.UPCOMING -> "Due " + formatDueDate(dueDate)
}

/**
 * The Material date picker answers with midnight UTC on the chosen day.
 * We store midnight on the same day on this phone's own clock, so that
 * "is it due today?" compares two values measured the same way.
 */
fun pickedDateToLocalMidnight(utcMillis: Long): Long {
    val utc = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
    utc.timeInMillis = utcMillis

    val local = Calendar.getInstance()
    local.set(
        utc.get(Calendar.YEAR),
        utc.get(Calendar.MONTH),
        utc.get(Calendar.DAY_OF_MONTH),
        0, 0, 0
    )
    local.set(Calendar.MILLISECOND, 0)
    return local.timeInMillis
}

/**
 * The opposite of pickedDateToLocalMidnight.
 *
 * When the Edit screen opens the date picker on a deadline we already saved,
 * the picker expects midnight UTC on that day. We read the day from our
 * local-midnight value and build midnight UTC on the same day, so the picker
 * highlights the right date whatever the phone's time zone is.
 */
fun localMidnightToPickerMillis(localMillis: Long): Long {
    val local = Calendar.getInstance()
    local.timeInMillis = localMillis

    val utc = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
    utc.clear()
    utc.set(
        local.get(Calendar.YEAR),
        local.get(Calendar.MONTH),
        local.get(Calendar.DAY_OF_MONTH),
        0, 0, 0
    )
    return utc.timeInMillis
}
