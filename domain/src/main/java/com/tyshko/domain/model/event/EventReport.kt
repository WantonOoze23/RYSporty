package com.tyshko.domain.model.event

import com.tyshko.domain.model.enums.ReportReason

data class EventReport(
    val reason: ReportReason,
    val details: String? = null
)
