package com.tyshko.rysporty.feature

import com.tyshko.domain.common.DomainError
import com.tyshko.domain.model.enums.SportType
import com.tyshko.domain.model.event.EventFilter
import com.tyshko.rysporty.MainDispatcherRule
import com.tyshko.rysporty.testing.TestData
import com.tyshko.rysporty.testing.TestUseCases
import com.tyshko.rysporty.testing.bookmarksViewModel
import com.tyshko.rysporty.testing.feedViewModel
import com.tyshko.rysporty.testing.mapViewModel
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class FeedMapBookmarksViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    private val useCases = TestUseCases()

    // Feed

    @Test
    fun `feed loads the first page with user location`() = runTest {
        useCases.events.remoteEvents = List(3) { TestData.card(id = it.toLong()) }

        val viewModel = useCases.feedViewModel()

        assertEquals(3, viewModel.state.value.events.size)
        assertEquals(listOf(0), useCases.events.requestedPages)
        assertEquals(TestData.KYIV, useCases.events.requestedFilters.first().location)
        assertFalse(viewModel.state.value.isRefreshing)
    }

    @Test
    fun `next page is requested only while there is more data`() = runTest {
        useCases.events.remoteEvents = List(25) { TestData.card(id = it.toLong()) }
        val viewModel = useCases.feedViewModel()
        assertTrue(viewModel.state.value.hasNext)

        viewModel.loadMore()
        assertEquals(listOf(0, 1), useCases.events.requestedPages)
        assertEquals(25, viewModel.state.value.events.size)
        assertFalse(viewModel.state.value.hasNext)

        viewModel.loadMore()
        assertEquals("No request after the last page", listOf(0, 1), useCases.events.requestedPages)
    }

    @Test
    fun `network error with empty cache is exposed as error`() = runTest {
        useCases.events.failure = DomainError.Network

        val viewModel = useCases.feedViewModel()

        assertEquals(DomainError.Network, viewModel.state.value.error)
        assertTrue(viewModel.state.value.events.isEmpty())
    }

    @Test
    fun `applying a filter reloads the feed with it`() = runTest {
        val viewModel = useCases.feedViewModel()
        val filter = EventFilter(sportTypes = setOf(SportType.SWIMMING))

        viewModel.applyFilter(filter)

        assertEquals(setOf(SportType.SWIMMING), useCases.events.requestedFilters.last().sportTypes)
        assertEquals(filter, viewModel.state.value.filter)
    }

    @Test
    fun `join and bookmark update the cached feed, failures become a message`() = runTest {
        val event = TestData.card(id = 1)
        useCases.events.remoteEvents = listOf(event)
        useCases.events.details[1] = TestData.details(id = 1)
        val viewModel = useCases.feedViewModel()

        viewModel.onJoin(viewModel.state.value.events.first())
        viewModel.onBookmark(viewModel.state.value.events.first())
        assertTrue(viewModel.state.value.events.first().isJoined)
        assertTrue(viewModel.state.value.events.first().isBookmarked)

        useCases.events.failure = DomainError.Conflict("There are no free spots left")
        viewModel.onJoin(event)
        assertEquals(DomainError.Conflict("There are no free spots left"), viewModel.state.value.message)
        viewModel.onMessageShown()
        assertNull(viewModel.state.value.message)
    }

    // Map

    @Test
    fun `map centers on the user and loads nearby points`() = runTest {
        useCases.events.mapPoints = listOf(TestData.mapPoint(1), TestData.mapPoint(2))

        val viewModel = useCases.mapViewModel()

        assertEquals(TestData.KYIV, viewModel.state.value.userLocation)
        assertEquals(2, viewModel.state.value.points.size)
        assertEquals(TestData.KYIV, useCases.events.requestedFilters.last().location)
    }

    @Test
    fun `map still loads points without location permission`() = runTest {
        useCases.location.location = null
        useCases.events.mapPoints = listOf(TestData.mapPoint(1))

        val viewModel = useCases.mapViewModel()

        assertNull(viewModel.state.value.userLocation)
        assertEquals(1, viewModel.state.value.points.size)
        assertNull(useCases.events.requestedFilters.last().location)
    }

    // Bookmarks

    @Test
    fun `removing a bookmark removes the card from the list`() = runTest {
        useCases.events.feed.value = listOf(TestData.card(id = 1, isBookmarked = true), TestData.card(id = 2))
        useCases.events.bookmarks.value = listOf(TestData.card(id = 1, isBookmarked = true))
        val viewModel = useCases.bookmarksViewModel()
        assertEquals(1, viewModel.state.value.events.size)

        viewModel.onBookmark(viewModel.state.value.events.first())

        assertTrue(viewModel.state.value.events.isEmpty())
    }
}
