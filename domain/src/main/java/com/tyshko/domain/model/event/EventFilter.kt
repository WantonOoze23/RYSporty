package com.tyshko.domain.model.event

import com.tyshko.domain.model.common.GeoPoint
import com.tyshko.domain.model.enums.DifficultyLevel
import com.tyshko.domain.model.enums.EventEnvironment
import com.tyshko.domain.model.enums.EventSort
import com.tyshko.domain.model.enums.SportType
import java.time.Instant

/** If [location] is null, use cases try to fill in the user's current location. */
data class EventFilter(
    val location: GeoPoint? = null,
    val radiusKm: Double = DEFAULT_RADIUS_KM,
    val sportTypes: Set<SportType> = emptySet(),
    val difficulty: DifficultyLevel? = null,
    val environment: EventEnvironment? = null,
    val dateFrom: Instant? = null,
    val dateTo: Instant? = null,
    val search: String? = null,
    val sort: EventSort = EventSort.TIME
) {
    val hasActiveFilters: Boolean
        get() = sportTypes.isNotEmpty() || difficulty != null || environment != null ||
            dateFrom != null || dateTo != null || !search.isNullOrBlank()

    companion object {
        const val DEFAULT_RADIUS_KM = 10.0
        const val DEFAULT_MAP_RADIUS_KM = 30.0
        const val MAX_RADIUS_KM = 200.0
    }
}
