package com.tyshko.domain.usecase.event

import com.tyshko.domain.common.AppResult
import com.tyshko.domain.model.event.EventReport
import com.tyshko.domain.repository.EventRepository
import com.tyshko.domain.validation.EventValidator
import com.tyshko.domain.validation.ifValid

class ReportEventUseCase(
    private val eventRepository: EventRepository,
    private val validator: EventValidator
) {
    suspend operator fun invoke(eventId: Long, report: EventReport): AppResult<Unit> {
        val normalized = report.copy(details = report.details?.trim()?.takeIf { it.isNotEmpty() })
        return validator.validateReport(normalized).ifValid { eventRepository.reportEvent(eventId, normalized) }
    }
}
