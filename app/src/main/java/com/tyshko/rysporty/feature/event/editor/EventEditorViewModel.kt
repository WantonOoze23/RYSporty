package com.tyshko.rysporty.feature.event.editor

import android.net.Uri
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.tyshko.data.device.ImageFileReader
import com.tyshko.domain.common.AppResult
import com.tyshko.domain.common.DomainError
import com.tyshko.domain.common.getOrNull
import com.tyshko.domain.model.common.GeoPoint
import com.tyshko.domain.model.common.ImageFile
import com.tyshko.domain.model.enums.DifficultyLevel
import com.tyshko.domain.model.enums.EventEnvironment
import com.tyshko.domain.model.enums.SportType
import com.tyshko.domain.model.event.EventDetails
import com.tyshko.domain.model.event.EventDraft
import com.tyshko.domain.model.event.EventPhoto
import com.tyshko.domain.usecase.event.AddEventPhotosUseCase
import com.tyshko.domain.usecase.event.CreateEventUseCase
import com.tyshko.domain.usecase.event.DeleteEventPhotoUseCase
import com.tyshko.domain.usecase.event.GetEventDetailsUseCase
import com.tyshko.domain.usecase.event.UpdateEventUseCase
import com.tyshko.domain.usecase.location.GetCurrentLocationUseCase
import com.tyshko.domain.validation.FormField
import com.tyshko.domain.validation.ValidationReason
import com.tyshko.domain.validation.ValidationRules
import com.tyshko.rysporty.navigation.EventEditor
import com.tyshko.rysporty.util.AddressResolver
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

/** A photo picked on this screen and not uploaded yet. */
data class NewPhoto(val uri: Uri, val file: ImageFile)

data class EventEditorUiState(
    val isEditMode: Boolean = false,
    val isLoading: Boolean = false,
    val title: String = "",
    val description: String = "",
    val sportType: SportType = SportType.RUNNING,
    val environment: EventEnvironment = EventEnvironment.OUTDOOR,
    val difficulty: DifficultyLevel = DifficultyLevel.BEGINNER,
    val date: LocalDate? = null,
    val time: LocalTime? = null,
    val durationMinutes: String = "60",
    val location: GeoPoint? = null,
    val address: String = "",
    val minAge: String = "",
    val maxAge: String = "",
    val maxParticipants: String = "",
    val existingPhotos: List<EventPhoto> = emptyList(),
    val newPhotos: List<NewPhoto> = emptyList(),
    val suggestedLocation: GeoPoint? = null,
    val fieldErrors: Map<FormField, ValidationReason> = emptyMap(),
    val isSaving: Boolean = false,
    val message: DomainError? = null,
    val photoUploadFailed: Boolean = false,
    val savedEventId: Long? = null
) {
    val photosCount: Int get() = existingPhotos.size + newPhotos.size
}

class EventEditorViewModel(
    savedStateHandle: SavedStateHandle,
    private val getEventDetails: GetEventDetailsUseCase,
    private val createEvent: CreateEventUseCase,
    private val updateEvent: UpdateEventUseCase,
    private val addEventPhotos: AddEventPhotosUseCase,
    private val deleteEventPhoto: DeleteEventPhotoUseCase,
    private val getCurrentLocation: GetCurrentLocationUseCase,
    private val imageFileReader: ImageFileReader,
    private val addressResolver: AddressResolver
) : ViewModel() {

    private val eventId = savedStateHandle.toRoute<EventEditor>().eventId.takeIf { it != EventEditor.NEW_EVENT }

    private val _state = MutableStateFlow(EventEditorUiState(isEditMode = eventId != null, isLoading = eventId != null))
    val state: StateFlow<EventEditorUiState> = _state.asStateFlow()

    init {
        if (eventId != null) loadEvent(eventId)
        viewModelScope.launch {
            val location = getCurrentLocation().getOrNull()
            _state.update { it.copy(suggestedLocation = location) }
        }
    }

    private fun loadEvent(id: Long) {
        viewModelScope.launch {
            when (val result = getEventDetails(id, withDistance = false)) {
                is AppResult.Success -> _state.update { it.fillFrom(result.data) }
                is AppResult.Failure -> _state.update { it.copy(isLoading = false, message = result.error) }
            }
        }
    }

    private fun EventEditorUiState.fillFrom(event: EventDetails): EventEditorUiState {
        val start = LocalDateTime.ofInstant(event.startTime, ZoneId.systemDefault())
        return copy(
            isLoading = false,
            title = event.title,
            description = event.description,
            sportType = event.sportType,
            environment = event.environment,
            difficulty = event.difficulty,
            date = start.toLocalDate(),
            time = start.toLocalTime(),
            durationMinutes = event.durationMinutes.toString(),
            location = event.location,
            address = event.address.orEmpty(),
            minAge = event.minAge?.toString().orEmpty(),
            maxAge = event.maxAge?.toString().orEmpty(),
            maxParticipants = event.maxParticipants?.toString().orEmpty(),
            existingPhotos = event.photos
        )
    }

    fun onTitleChange(v: String) = edit(FormField.TITLE) { copy(title = v) }
    fun onDescriptionChange(v: String) = edit(FormField.DESCRIPTION) { copy(description = v) }
    fun onSportTypeChange(v: SportType) = edit(null) { copy(sportType = v) }
    fun onEnvironmentChange(v: EventEnvironment) = edit(null) { copy(environment = v) }
    fun onDifficultyChange(v: DifficultyLevel) = edit(null) { copy(difficulty = v) }
    fun onDateChange(v: LocalDate) = edit(FormField.START_TIME) { copy(date = v) }
    fun onTimeChange(v: LocalTime) = edit(FormField.START_TIME) { copy(time = v) }
    fun onDurationChange(v: String) = edit(FormField.DURATION) { copy(durationMinutes = v.digits(4)) }
    fun onAddressChange(v: String) = edit(FormField.ADDRESS) { copy(address = v) }
    fun onMinAgeChange(v: String) = edit(FormField.MIN_AGE) { copy(minAge = v.digits(3)) }
    fun onMaxAgeChange(v: String) = edit(FormField.MAX_AGE) { copy(maxAge = v.digits(3)) }
    fun onMaxParticipantsChange(v: String) = edit(FormField.MAX_PARTICIPANTS) { copy(maxParticipants = v.digits(4)) }

    fun onLocationPicked(point: GeoPoint) {
        edit(FormField.LOCATION) { copy(location = point) }
        // The address is prefilled by the geocoder only if the user hasn't typed one
        if (_state.value.address.isBlank()) {
            viewModelScope.launch {
                addressResolver.resolve(point)?.let { address ->
                    _state.update { if (it.address.isBlank()) it.copy(address = address) else it }
                }
            }
        }
    }

    fun onPhotosPicked(uris: List<Uri>) {
        viewModelScope.launch {
            val free = (ValidationRules.MAX_PHOTOS_PER_EVENT - _state.value.photosCount).coerceAtLeast(0)
            val photos = uris.take(free).mapNotNull { uri -> imageFileReader.read(uri)?.let { NewPhoto(uri, it) } }
            _state.update { it.copy(newPhotos = it.newPhotos + photos, fieldErrors = it.fieldErrors - FormField.PHOTOS) }
        }
    }

    fun removeNewPhoto(photo: NewPhoto) = _state.update { it.copy(newPhotos = it.newPhotos - photo) }

    fun removeExistingPhoto(photo: EventPhoto) {
        val id = eventId ?: return
        viewModelScope.launch {
            when (val result = deleteEventPhoto(id, photo.id)) {
                is AppResult.Success -> _state.update { it.copy(existingPhotos = it.existingPhotos - photo) }
                is AppResult.Failure -> _state.update { it.copy(message = result.error) }
            }
        }
    }

    fun save() {
        val s = _state.value
        if (s.isSaving) return

        // Fields that can't be expressed in EventDraft are checked here
        val missing = buildMap {
            if (s.date == null || s.time == null) put(FormField.START_TIME, ValidationReason.REQUIRED)
            if (s.location == null) put(FormField.LOCATION, ValidationReason.REQUIRED)
            if (s.durationMinutes.isBlank()) put(FormField.DURATION, ValidationReason.REQUIRED)
        }
        if (missing.isNotEmpty() || s.date == null || s.time == null || s.location == null) {
            _state.update { it.copy(fieldErrors = it.fieldErrors + missing) }
            return
        }

        val draft = EventDraft(
            title = s.title,
            description = s.description,
            sportType = s.sportType,
            environment = s.environment,
            difficulty = s.difficulty,
            startTime = LocalDateTime.of(s.date, s.time).atZone(ZoneId.systemDefault()).toInstant(),
            durationMinutes = s.durationMinutes.toIntOrNull() ?: 0,
            location = s.location,
            address = s.address,
            minAge = s.minAge.toIntOrNull(),
            maxAge = s.maxAge.toIntOrNull(),
            maxParticipants = s.maxParticipants.toIntOrNull()
        )

        _state.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            if (eventId == null) create(draft, s.newPhotos.map { it.file }) else update(eventId, draft, s)
        }
    }

    private suspend fun create(draft: EventDraft, photos: List<ImageFile>) {
        when (val result = createEvent(draft, photos)) {
            is AppResult.Success -> _state.update {
                it.copy(
                    isSaving = false,
                    savedEventId = result.data.event.id,
                    photoUploadFailed = result.data.photoUploadError != null
                )
            }
            is AppResult.Failure -> onSaveFailed(result.error)
        }
    }

    private suspend fun update(id: Long, draft: EventDraft, s: EventEditorUiState) {
        when (val result = updateEvent(id, draft)) {
            is AppResult.Success -> {
                val photoResult = if (s.newPhotos.isNotEmpty()) {
                    addEventPhotos(id, s.newPhotos.map { it.file }, s.existingPhotos.size)
                } else {
                    null
                }
                _state.update {
                    it.copy(
                        isSaving = false,
                        savedEventId = id,
                        photoUploadFailed = photoResult is AppResult.Failure
                    )
                }
            }
            is AppResult.Failure -> onSaveFailed(result.error)
        }
    }

    private fun onSaveFailed(error: DomainError) = _state.update {
        if (error is DomainError.Validation) {
            it.copy(isSaving = false, fieldErrors = it.fieldErrors + error.errors.associate { e -> e.field to e.reason })
        } else {
            it.copy(isSaving = false, message = error)
        }
    }

    fun onMessageShown() = _state.update { it.copy(message = null) }

    private fun edit(field: FormField?, change: EventEditorUiState.() -> EventEditorUiState) = _state.update {
        val changed = it.change()
        if (field == null) changed else changed.copy(fieldErrors = changed.fieldErrors - field)
    }

    private fun String.digits(max: Int) = filter(Char::isDigit).take(max)
}
