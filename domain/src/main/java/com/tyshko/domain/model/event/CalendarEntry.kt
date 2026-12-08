package com.tyshko.domain.model.event

import java.time.Instant

data class CalendarEntry(
    val title: String,
    val description: String,
    val location: String,
    val startTime: Instant,
    val endTime: Instant
)
