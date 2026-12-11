package com.tyshko.rysporty.feature

import androidx.lifecycle.SavedStateHandle
import com.tyshko.data.device.ImageFileReader
import com.tyshko.domain.model.common.GeoPoint
import com.tyshko.domain.model.enums.SportType
import com.tyshko.domain.validation.FormField
import com.tyshko.domain.validation.ValidationReason
import com.tyshko.rysporty.MainDispatcherRule
import com.tyshko.rysporty.feature.event.editor.EventEditorViewModel
import com.tyshko.rysporty.navigation.EventEditor
import com.tyshko.rysporty.testing.TestData
import com.tyshko.rysporty.testing.TestUseCases
import com.tyshko.rysporty.util.AddressResolver
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime

class EventEditorViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    private val useCases = TestUseCases()
    private val addressResolver = mockk<AddressResolver>()
    private val imageFileReader = mockk<ImageFileReader>(relaxed = true)

    private fun viewModel(eventId: Long = EventEditor.NEW_EVENT) = EventEditorViewModel(
        savedStateHandle = SavedStateHandle(mapOf("eventId" to eventId)),
        getEventDetails = useCases.getEventDetails,
        createEvent = useCases.createEvent,
        updateEvent = useCases.updateEvent,
        addEventPhotos = useCases.addEventPhotos,
        deleteEventPhoto = useCases.deleteEventPhoto,
        getCurrentLocation = useCases.getCurrentLocation,
        imageFileReader = imageFileReader,
        addressResolver = addressResolver
    )

    private fun EventEditorViewModel.fillValidForm() {
        onTitleChange("Вечірній заплив")
        onDescriptionChange("1 км у басейні")
        onSportTypeChange(SportType.SWIMMING)
        onDateChange(LocalDate.now().plusDays(2))
        onTimeChange(LocalTime.of(19, 0))
        onDurationChange("45")
        onAddressChange("Басейн Акватор")
        onLocationPicked(GeoPoint(50.45, 30.52))
    }

    @Test
    fun `current location is suggested for the map picker`() = runTest {
        assertEquals(TestData.KYIV, viewModel().state.value.suggestedLocation)
    }

    @Test
    fun `date, time and location are required before saving`() = runTest {
        val viewModel = viewModel()
        viewModel.onTitleChange("Вечірній заплив")

        viewModel.save()

        val errors = viewModel.state.value.fieldErrors
        assertEquals(ValidationReason.REQUIRED, errors[FormField.START_TIME])
        assertEquals(ValidationReason.REQUIRED, errors[FormField.LOCATION])
        assertTrue(useCases.events.createdDrafts.isEmpty())
    }

    @Test
    fun `domain validation errors are shown on fields`() = runTest {
        val viewModel = viewModel().apply {
            fillValidForm()
            onTitleChange("Ok")
            onMaxParticipantsChange("1")
        }

        viewModel.save()

        val errors = viewModel.state.value.fieldErrors
        assertEquals(ValidationReason.TOO_SHORT, errors[FormField.TITLE])
        assertEquals(ValidationReason.OUT_OF_RANGE, errors[FormField.MAX_PARTICIPANTS])
    }

    @Test
    fun `valid form creates the event`() = runTest {
        val viewModel = viewModel().apply { fillValidForm() }

        viewModel.save()

        val draft = useCases.events.createdDrafts.single()
        assertEquals("Вечірній заплив", draft.title)
        assertEquals(SportType.SWIMMING, draft.sportType)
        assertEquals(45, draft.durationMinutes)
        assertEquals(100L, viewModel.state.value.savedEventId)
    }

    @Test
    fun `picked point fills an empty address but never overwrites a typed one`() = runTest {
        coEvery { addressResolver.resolve(any()) } returns "вулиця Хрещатик, Київ"

        val empty = viewModel().apply { onLocationPicked(GeoPoint(50.45, 30.52)) }
        assertEquals("вулиця Хрещатик, Київ", empty.state.value.address)

        val typed = viewModel().apply {
            onAddressChange("Біля фонтану")
            onLocationPicked(GeoPoint(50.45, 30.52))
        }
        assertEquals("Біля фонтану", typed.state.value.address)
    }

    @Test
    fun `edit mode loads the event and saves through update`() = runTest {
        useCases.events.details[7] = TestData.details(id = 7, title = "Стара назва", isCreator = true)
        val viewModel = viewModel(eventId = 7)

        assertTrue(viewModel.state.value.isEditMode)
        assertEquals("Стара назва", viewModel.state.value.title)

        viewModel.onTitleChange("Нова назва")
        viewModel.save()

        assertEquals(7L to "Нова назва", useCases.events.updatedDrafts.single().let { it.first to it.second.title })
        assertEquals(7L, viewModel.state.value.savedEventId)
        assertNull(viewModel.state.value.message)
    }

    @Test
    fun `typing keeps only digits in numeric fields`() = runTest {
        val viewModel = viewModel()

        viewModel.onDurationChange("9a0")
        viewModel.onMaxParticipantsChange("1-2")

        assertEquals("90", viewModel.state.value.durationMinutes)
        assertEquals("12", viewModel.state.value.maxParticipants)
    }
}
