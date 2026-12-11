package com.tyshko.rysporty.feature.profile.edit

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tyshko.data.device.ImageFileReader
import com.tyshko.domain.common.AppResult
import com.tyshko.domain.common.DomainError
import com.tyshko.domain.model.user.ProfileUpdate
import com.tyshko.domain.model.user.UserProfile
import com.tyshko.domain.usecase.user.DeleteAvatarUseCase
import com.tyshko.domain.usecase.user.GetMyProfileUseCase
import com.tyshko.domain.usecase.user.UpdateProfileUseCase
import com.tyshko.domain.usecase.user.UploadAvatarUseCase
import com.tyshko.domain.validation.FormField
import com.tyshko.domain.validation.ValidationReason
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate

data class EditProfileUiState(
    val isLoading: Boolean = true,
    val avatarUrl: String? = null,
    val fullName: String = "",
    val firstName: String = "",
    val lastName: String = "",
    val nickname: String = "",
    val phone: String = "",
    val birthDate: LocalDate? = null,
    val fieldErrors: Map<FormField, ValidationReason> = emptyMap(),
    val isSaving: Boolean = false,
    val isAvatarUploading: Boolean = false,
    val message: DomainError? = null,
    val isSaved: Boolean = false
)

class EditProfileViewModel(
    private val getMyProfile: GetMyProfileUseCase,
    private val updateProfile: UpdateProfileUseCase,
    private val uploadAvatar: UploadAvatarUseCase,
    private val deleteAvatar: DeleteAvatarUseCase,
    private val imageFileReader: ImageFileReader
) : ViewModel() {

    private val _state = MutableStateFlow(EditProfileUiState())
    val state: StateFlow<EditProfileUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            when (val result = getMyProfile()) {
                is AppResult.Success -> _state.update { it.fillFrom(result.data) }
                is AppResult.Failure -> _state.update { it.copy(isLoading = false, message = result.error) }
            }
        }
    }

    private fun EditProfileUiState.fillFrom(profile: UserProfile) = copy(
        isLoading = false,
        avatarUrl = profile.avatarUrl,
        fullName = profile.fullName,
        firstName = profile.firstName,
        lastName = profile.lastName,
        nickname = profile.nickname,
        phone = profile.phone.orEmpty(),
        birthDate = profile.birthDate
    )

    fun onFirstNameChange(v: String) = edit(FormField.FIRST_NAME) { copy(firstName = v) }
    fun onLastNameChange(v: String) = edit(FormField.LAST_NAME) { copy(lastName = v) }
    fun onNicknameChange(v: String) = edit(FormField.NICKNAME) { copy(nickname = v) }
    fun onPhoneChange(v: String) = edit(FormField.PHONE) { copy(phone = v) }
    fun onBirthDateChange(v: LocalDate) = edit(FormField.BIRTH_DATE) { copy(birthDate = v) }

    fun onAvatarPicked(uri: Uri) {
        _state.update { it.copy(isAvatarUploading = true) }
        viewModelScope.launch {
            val file = imageFileReader.read(uri)
            if (file == null) {
                _state.update { it.copy(isAvatarUploading = false, message = DomainError.Unknown()) }
                return@launch
            }
            updateAvatar { uploadAvatar(file) }
        }
    }

    fun onDeleteAvatar() {
        _state.update { it.copy(isAvatarUploading = true) }
        viewModelScope.launch { updateAvatar { deleteAvatar() } }
    }

    private suspend fun updateAvatar(action: suspend () -> AppResult<UserProfile>) {
        when (val result = action()) {
            is AppResult.Success -> _state.update { it.copy(isAvatarUploading = false, avatarUrl = result.data.avatarUrl) }
            is AppResult.Failure -> _state.update { it.copy(isAvatarUploading = false, message = result.error) }
        }
    }

    fun save() {
        val s = _state.value
        if (s.isSaving) return
        val birthDate = s.birthDate
        if (birthDate == null) {
            _state.update { it.copy(fieldErrors = it.fieldErrors + (FormField.BIRTH_DATE to ValidationReason.REQUIRED)) }
            return
        }
        _state.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            val update = ProfileUpdate(
                firstName = s.firstName,
                lastName = s.lastName,
                nickname = s.nickname,
                phone = s.phone,
                birthDate = birthDate
            )
            when (val result = updateProfile(update)) {
                is AppResult.Success -> _state.update { it.copy(isSaving = false, isSaved = true) }
                is AppResult.Failure -> _state.update {
                    val error = result.error
                    if (error is DomainError.Validation) {
                        it.copy(isSaving = false, fieldErrors = error.errors.associate { e -> e.field to e.reason })
                    } else {
                        it.copy(isSaving = false, message = error)
                    }
                }
            }
        }
    }

    fun onMessageShown() = _state.update { it.copy(message = null) }

    private fun edit(field: FormField, change: EditProfileUiState.() -> EditProfileUiState) = _state.update {
        val changed = it.change()
        changed.copy(fieldErrors = changed.fieldErrors - field)
    }
}
