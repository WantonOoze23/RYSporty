package com.tyshko.rysporty.ui.util

import androidx.annotation.StringRes
import com.tyshko.domain.model.enums.DifficultyLevel
import com.tyshko.domain.model.enums.EventEnvironment
import com.tyshko.domain.model.enums.EventStatus
import com.tyshko.domain.model.enums.ReportReason
import com.tyshko.domain.model.enums.SportType
import com.tyshko.rysporty.R

@get:StringRes
val SportType.labelRes: Int
    get() = when (this) {
        SportType.RUNNING -> R.string.sport_running
        SportType.CYCLING -> R.string.sport_cycling
        SportType.SWIMMING -> R.string.sport_swimming
        SportType.OUTDOOR_FITNESS -> R.string.sport_outdoor_fitness
        SportType.GYM_WORKOUT -> R.string.sport_gym_workout
        SportType.FOOTBALL -> R.string.sport_football
        SportType.BASKETBALL -> R.string.sport_basketball
        SportType.VOLLEYBALL -> R.string.sport_volleyball
        SportType.YOGA -> R.string.sport_yoga
        SportType.OTHER -> R.string.sport_other
    }

@get:StringRes
val DifficultyLevel.labelRes: Int
    get() = when (this) {
        DifficultyLevel.BEGINNER -> R.string.difficulty_beginner
        DifficultyLevel.INTERMEDIATE -> R.string.difficulty_intermediate
        DifficultyLevel.ADVANCED -> R.string.difficulty_advanced
    }

@get:StringRes
val EventEnvironment.labelRes: Int
    get() = when (this) {
        EventEnvironment.OUTDOOR -> R.string.environment_outdoor
        EventEnvironment.INDOOR -> R.string.environment_indoor
    }

@get:StringRes
val EventStatus.labelRes: Int
    get() = when (this) {
        EventStatus.ACTIVE -> R.string.status_active
        EventStatus.FULL -> R.string.status_full
        EventStatus.CANCELLED -> R.string.status_cancelled
        EventStatus.COMPLETED -> R.string.status_completed
        EventStatus.UNDER_REVIEW -> R.string.status_under_review
    }

@get:StringRes
val ReportReason.labelRes: Int
    get() = when (this) {
        ReportReason.SPAM -> R.string.report_spam
        ReportReason.UNSAFE_LOCATION -> R.string.report_unsafe_location
        ReportReason.INAPPROPRIATE_CONTENT -> R.string.report_inappropriate
        ReportReason.FAKE_EVENT -> R.string.report_fake
        ReportReason.OTHER -> R.string.report_other
    }
