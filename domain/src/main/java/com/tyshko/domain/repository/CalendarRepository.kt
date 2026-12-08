package com.tyshko.domain.repository

import com.tyshko.domain.common.AppResult
import com.tyshko.domain.model.event.CalendarEntry

/** Implemented with CalendarContract or Intent.ACTION_INSERT. */
interface CalendarRepository {
    suspend fun addToCalendar(entry: CalendarEntry): AppResult<Unit>
}
