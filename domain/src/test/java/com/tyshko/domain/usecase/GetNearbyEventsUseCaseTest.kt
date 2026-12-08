package com.tyshko.domain.usecase

import com.tyshko.domain.common.AppResult
import com.tyshko.domain.common.DomainError
import com.tyshko.domain.fake.FakeEventRepository
import com.tyshko.domain.fake.FakeLocationRepository
import com.tyshko.domain.model.common.GeoPoint
import com.tyshko.domain.model.enums.EventSort
import com.tyshko.domain.model.event.EventFilter
import com.tyshko.domain.usecase.event.GetNearbyEventsUseCase
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GetNearbyEventsUseCaseTest {

    private val events = FakeEventRepository()
    private val location = FakeLocationRepository()
    private val useCase = GetNearbyEventsUseCase(events, location)

    @Test
    fun `current location is added to filter`() = runTest {
        useCase(EventFilter())
        assertEquals(GeoPoint(50.4501, 30.5234), events.lastFilter?.location)
    }

    @Test
    fun `explicit location in filter is kept`() = runTest {
        val lviv = GeoPoint(49.8397, 24.0297)
        useCase(EventFilter(location = lviv))
        assertEquals(lviv, events.lastFilter?.location)
    }

    @Test
    fun `without location events are loaded without distance`() = runTest {
        location.result = AppResult.Failure(DomainError.LocationUnavailable)
        val result = useCase(EventFilter())
        assertTrue(result is AppResult.Success)
        assertNull(events.lastFilter?.location)
    }

    @Test
    fun `sorting by distance without location fails`() = runTest {
        location.result = AppResult.Failure(DomainError.LocationUnavailable)
        val result = useCase(EventFilter(sort = EventSort.DISTANCE))
        assertEquals(AppResult.Failure(DomainError.LocationUnavailable), result)
    }

    @Test
    fun `radius and blank search are normalized`() = runTest {
        useCase(EventFilter(radiusKm = 1000.0, search = "   "))
        assertEquals(EventFilter.MAX_RADIUS_KM, events.lastFilter?.radiusKm)
        assertNull(events.lastFilter?.search)
    }
}
