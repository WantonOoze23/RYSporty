package com.tyshko.rysporty.feature

import com.tyshko.rysporty.MainDispatcherRule
import com.tyshko.rysporty.testing.TestData
import com.tyshko.rysporty.testing.TestUseCases
import com.tyshko.rysporty.testing.commentsViewModel
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test

class CommentsViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    private val useCases = TestUseCases().apply {
        comments.comments += listOf(TestData.comment(id = 2, content = "Який темп?"), TestData.comment(id = 1, content = "Буду!"))
    }

    @Test
    fun `comments are loaded on start`() = runTest {
        val viewModel = useCases.commentsViewModel(eventId = 1)

        assertEquals(listOf(2L, 1L), viewModel.state.value.comments.map { it.id })
        assertFalse(viewModel.state.value.isLoading)
    }

    @Test
    fun `sent comment appears on top and the input is cleared`() = runTest {
        val viewModel = useCases.commentsViewModel(eventId = 1)
        viewModel.onInputChange("  Візьму воду  ")

        viewModel.send()

        assertEquals("Візьму воду", viewModel.state.value.comments.first().content)
        assertEquals("", viewModel.state.value.input)
    }

    @Test
    fun `blank comment is not sent`() = runTest {
        val viewModel = useCases.commentsViewModel(eventId = 1)
        viewModel.onInputChange("   ")

        viewModel.send()

        assertEquals(2, viewModel.state.value.comments.size)
    }

    @Test
    fun `deleted comment disappears`() = runTest {
        val viewModel = useCases.commentsViewModel(eventId = 1)

        viewModel.delete(viewModel.state.value.comments.first())

        assertEquals(listOf(1L), viewModel.state.value.comments.map { it.id })
    }
}
