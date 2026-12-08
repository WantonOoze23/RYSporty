package com.tyshko.data.mapper

import com.tyshko.data.remote.ImageUrlResolver
import com.tyshko.data.remote.dto.EventCardDto
import com.tyshko.domain.model.common.GeoPoint
import com.tyshko.domain.model.enums.DifficultyLevel
import com.tyshko.domain.model.enums.EventEnvironment
import com.tyshko.domain.model.enums.EventSort
import com.tyshko.domain.model.enums.EventStatus
import com.tyshko.domain.model.enums.SportType
import com.tyshko.domain.model.event.EventFilter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test
import java.time.Instant

class EventMapperTest {

    private val urls = ImageUrlResolver("http://10.0.2.2:8080")

    private val dto = EventCardDto(
        id = 7,
        title = "Run",
        shortDescription = "5 km",
        sportType = SportType.RUNNING,
        environment = EventEnvironment.OUTDOOR,
        difficulty = DifficultyLevel.BEGINNER,
        startTime = "2026-12-20T08:00:00Z",
        durationMinutes = 60,
        address = null,
        status = EventStatus.ACTIVE,
        participantsCount = 3,
        maxParticipants = 10,
        distanceKm = 0.5,
        coverPhotoUrl = "/uploads/events/7/a.png",
        isJoined = false,
        isBookmarked = true
    )

    @Test
    fun `card dto is mapped with absolute photo url`() {
        val card = dto.toDomain(urls)
        assertEquals(Instant.parse("2026-12-20T08:00:00Z"), card.startTime)
        assertEquals("http://10.0.2.2:8080/uploads/events/7/a.png", card.coverPhotoUrl)
        assertEquals(7, card.freeSpots)
    }

    @Test
    fun `card survives entity round trip`() {
        val card = dto.toDomain(urls)
        assertEquals(card, card.toEntity().toDomain())
    }

    @Test
    fun `filter is converted to query parameters`() {
        val query = EventFilter(
            location = GeoPoint(50.45, 30.52),
            radiusKm = 5.0,
            sportTypes = linkedSetOf(SportType.RUNNING, SportType.CYCLING),
            search = "  ",
            sort = EventSort.DISTANCE
        ).toQueryMap()

        assertEquals("50.45", query["lat"])
        assertEquals("30.52", query["lng"])
        assertEquals("RUNNING,CYCLING", query["sportType"])
        assertEquals("distance", query["sort"])
        assertFalse("search" in query)
        assertFalse("difficulty" in query)
    }
}
