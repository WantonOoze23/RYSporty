package com.tyshko.rysporty.feature

import com.tyshko.domain.common.DomainError
import com.tyshko.domain.model.enums.EventStatus
import com.tyshko.domain.model.enums.ReportReason
import com.tyshko.domain.model.event.EventReport
import com.tyshko.domain.model.review.ReviewDraft
import com.tyshko.rysporty.MainDispatcherRule
import com.tyshko.rysporty.R
import com.tyshko.rysporty.testing.TestData
import com.tyshko.rysporty.testing.TestUseCases
import com.tyshko.rysporty.testing.eventDetailsViewModel
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class EventDetailsViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    private val useCases = TestUseCases().apply {
        events.details[1] = TestData.details(id = 1)
    }

    private fun loadedViewModel() = useCases.eventDetailsViewModel(eventId = 1).apply { load() }

    @Test
    fun `details are loaded by the route argument`() = runTest {
        val viewModel = loadedViewModel()

        assertEquals(1L, viewModel.state.value.event?.id)
        assertFalse(viewModel.state.value.isLoading)
    }

    @Test
    fun `unknown event shows a full-screen error`() = runTest {
        val viewModel = useCases.eventDetailsViewModel(eventId = 404).apply { load() }

        assertTrue(viewModel.state.value.loadError is DomainError.NotFound)
        assertNull(viewModel.state.value.event)
    }

    @Test
    fun `joining reloads details with the new participant`() = runTest {
        val viewModel = loadedViewModel()

        viewModel.join()

        val event = viewModel.state.value.event!!
        assertTrue(event.isJoined)
        assertEquals(4, event.participantsCount)
        assertFalse(viewModel.state.value.isActionInProgress)
    }

    @Test
    fun `failed join keeps the event and shows a message`() = runTest {
        val viewModel = loadedViewModel()
        useCases.events.failure = DomainError.Forbidden("Minimum age for this event is 18")

        viewModel.join()

        assertEquals(DomainError.Forbidden("Minimum age for this event is 18"), viewModel.state.value.message)
        assertFalse(viewModel.state.value.event!!.isJoined)
    }

    @Test
    fun `organizer can cancel the event`() = runTest {
        useCases.events.details[1] = TestData.details(id = 1, isCreator = true, isJoined = true)
        val viewModel = loadedViewModel()

        viewModel.cancel()

        assertEquals(1, useCases.events.cancelCalls)
        assertEquals(EventStatus.CANCELLED, viewModel.state.value.event?.status)
    }

    @Test
    fun `bookmark toggles without a full reload`() = runTest {
        val viewModel = loadedViewModel()

        viewModel.toggleBookmark()

        assertTrue(viewModel.state.value.event!!.isBookmarked)
    }

    @Test
    fun `report and review show a confirmation`() = runTest {
        val viewModel = loadedViewModel()

        viewModel.report(EventReport(ReportReason.SPAM, "  "))
        assertEquals(R.string.event_report_sent, viewModel.state.value.info)
        assertNull("Blank details are dropped", useCases.events.reports.single().second.details)

        viewModel.onMessageShown()
        viewModel.review(ReviewDraft(rating = 5, comment = "Супер"))
        assertEquals(R.string.event_review_sent, viewModel.state.value.info)
        assertEquals(5, useCases.reviews.drafts.single().second.rating)
    }

    @Test
    fun `event is added to the calendar with its address`() = runTest {
        val viewModel = loadedViewModel()

        viewModel.addToCalendar()

        val entry = useCases.calendar.entries.single()
        assertEquals("Ранкова пробіжка", entry.title)
        assertEquals("Майдан Незалежності", entry.location)
    }
}
