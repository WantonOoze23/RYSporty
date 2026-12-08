package com.tyshko.domain.usecase

import com.tyshko.domain.common.AppResult
import com.tyshko.domain.common.DomainError
import com.tyshko.domain.fake.FakeEventRepository
import com.tyshko.domain.fake.TestData
import com.tyshko.domain.usecase.event.CreateEventUseCase
import com.tyshko.domain.validation.EventValidator
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Clock
import java.time.ZoneOffset

class CreateEventUseCaseTest {

    private val events = FakeEventRepository()
    private val useCase = CreateEventUseCase(
        eventRepository = events,
        validator = EventValidator(clock = Clock.fixed(TestData.NOW, ZoneOffset.UTC))
    )

    @Test
    fun `invalid draft is not sent to server`() = runTest {
        val result = useCase(TestData.draft(title = ""))
        assertTrue((result as AppResult.Failure).error is DomainError.Validation)
        assertEquals(0, events.createCalls)
    }

    @Test
    fun `event with photos is created`() = runTest {
        val result = useCase(TestData.draft(), photos = listOf(TestData.png()))
        val created = (result as AppResult.Success).data
        assertEquals(1, created.event.photos.size)
        assertNull(created.photoUploadError)
    }

    @Test
    fun `photo upload failure does not lose created event`() = runTest {
        events.addPhotosResult = AppResult.Failure(DomainError.Network)
        val result = useCase(TestData.draft(), photos = listOf(TestData.png()))
        val created = (result as AppResult.Success).data
        assertEquals(1L, created.event.id)
        assertNotNull(created.photoUploadError)
        assertEquals(1, events.createCalls)
    }

    @Test
    fun `title is trimmed before saving`() = runTest {
        val result = useCase(TestData.draft(title = "   Вечірній заплив   "))
        assertEquals("Вечірній заплив", (result as AppResult.Success).data.event.title)
    }
}
