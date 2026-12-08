package com.tyshko.domain.usecase.event

import com.tyshko.domain.common.AppResult
import com.tyshko.domain.model.event.CalendarEntry
import com.tyshko.domain.model.event.EventDetails
import com.tyshko.domain.repository.CalendarRepository
import java.util.Locale

class AddEventToCalendarUseCase(private val calendarRepository: CalendarRepository) {
    suspend operator fun invoke(event: EventDetails): AppResult<Unit> {
        val location = event.address
            ?: String.format(Locale.US, "%.6f, %.6f", event.location.latitude, event.location.longitude)

        return calendarRepository.addToCalendar(
            CalendarEntry(
                title = event.title,
                description = event.description,
                location = location,
                startTime = event.startTime,
                endTime = event.endTime
            )
        )
    }
}
