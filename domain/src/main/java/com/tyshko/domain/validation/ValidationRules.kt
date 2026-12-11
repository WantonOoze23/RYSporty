package com.tyshko.domain.validation

import java.time.LocalDate
import java.time.Period

/** Limits kept in sync with the server-side validation (RYSpotry-server). */
object ValidationRules {
    const val NAME_MAX = 100
    const val NICKNAME_MIN = 3
    const val NICKNAME_MAX = 50
    const val EMAIL_MAX = 255
    const val PHONE_MAX = 30
    const val PASSWORD_MIN = 8
    val USER_AGE = 12..120

    fun ageOn(birthDate: LocalDate, today: LocalDate): Int = Period.between(birthDate, today).years

    const val TITLE_MIN = 3
    const val TITLE_MAX = 200
    const val DESCRIPTION_MAX = 5000
    const val ADDRESS_MAX = 300
    val DURATION_MINUTES = 10..1440
    val EVENT_AGE = 0..120
    val MAX_PARTICIPANTS = 2..1000
    const val MAX_DAYS_AHEAD = 365L
    const val MAX_PHOTOS_PER_EVENT = 10

    const val COMMENT_MAX = 1000
    const val REVIEW_COMMENT_MAX = 1000
    const val REPORT_DETAILS_MAX = 1000
    val RATING = 1..5

    const val IMAGE_MAX_BYTES = 5 * 1024 * 1024
    val IMAGE_MIME_TYPES = setOf("image/jpeg", "image/png", "image/webp")

    const val SEARCH_MIN = 2

    val EMAIL_REGEX = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")
    val PHONE_REGEX = Regex("^\\+?[0-9 ()-]{7,30}$")
}
