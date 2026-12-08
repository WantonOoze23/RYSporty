package com.tyshko.rysporty.ui.util

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.tyshko.rysporty.R
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private val ukrainian: Locale = Locale.forLanguageTag("uk")

private val eventDateFormatter = DateTimeFormatter.ofPattern("EEE, d MMM, HH:mm", ukrainian)
private val dateFormatter = DateTimeFormatter.ofPattern("d MMMM yyyy", ukrainian)
private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm", ukrainian)
private val shortDateTimeFormatter = DateTimeFormatter.ofPattern("d MMM, HH:mm", ukrainian)

fun Instant.formatEventDate(): String = eventDateFormatter.format(atZone(ZoneId.systemDefault()))

fun Instant.formatShortDateTime(): String = shortDateTimeFormatter.format(atZone(ZoneId.systemDefault()))

fun java.time.LocalDate.formatDate(): String = dateFormatter.format(this)

fun java.time.LocalTime.formatTime(): String = timeFormatter.format(this)

@Composable
fun formatDuration(minutes: Int): String {
    val hours = minutes / 60
    val rest = minutes % 60
    return when {
        hours > 0 && rest > 0 -> stringResource(R.string.duration_hours_minutes, hours, rest)
        hours > 0 -> stringResource(R.string.duration_hours, hours)
        else -> stringResource(R.string.duration_minutes, rest)
    }
}

fun Double.formatKm(): String = String.format(Locale.US, "%.1f", this)
