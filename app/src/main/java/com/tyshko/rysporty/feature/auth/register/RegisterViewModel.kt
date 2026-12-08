package com.tyshko.rysporty.feature.auth.register

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tyshko.domain.common.AppResult
import com.tyshko.domain.common.DomainError
import com.tyshko.domain.model.auth.RegistrationData
import com.tyshko.domain.usecase.auth.RegisterUseCase
import com.tyshko.domain.validation.FormField
import com.tyshko.domain.validation.ValidationReason
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RegisterUiState(
    val firstName: String = "",
    val lastName: String = "",
    val nickname: String = "",
    val email: String = "",
    val phone: String = "",
    val age: String = "",
    val password: String = "",
    val passwordConfirm: String = "",
    val passwordsMismatch: Boolean = false,
    val fieldErrors: Map<FormField, ValidationReason> = emptyMap(),
    val error: DomainError? = null,
    val isLoading: Boolean = false,
    val isRegistered: Boolean = false
)

class RegisterViewModel(private val register: RegisterUseCase) : ViewModel() {

    private val _state = MutableStateFlow(RegisterUiState())
    val state: StateFlow<RegisterUiState> = _state.asStateFlow()

    fun onFirstNameChange(v: String) = edit(FormField.FIRST_NAME) { copy(firstName = v) }
    fun onLastNameChange(v: String) = edit(FormField.LAST_NAME) { copy(lastName = v) }
    fun onNicknameChange(v: String) = edit(FormField.NICKNAME) { copy(nickname = v) }
    fun onEmailChange(v: String) = edit(FormField.EMAIL) { copy(email = v) }
    fun onPhoneChange(v: String) = edit(FormField.PHONE) { copy(phone = v) }
    fun onAgeChange(v: String) = edit(FormField.AGE) { copy(age = v.filter(Char::isDigit).take(3)) }
    fun onPasswordChange(v: String) = edit(FormField.PASSWORD) { copy(password = v, passwordsMismatch = false) }
    fun onPasswordConfirmChange(v: String) = edit(null) { copy(passwordConfirm = v, passwordsMismatch = false) }

    fun submit() {
        val s = _state.value
        if (s.isLoading) return
        if (s.password != s.passwordConfirm) {
            _state.update { it.copy(passwordsMismatch = true) }
            return
        }
        _state.update { it.copy(isLoading = true, error = null) }

        val data = RegistrationData(
            firstName = s.firstName,
            lastName = s.lastName,
            nickname = s.nickname,
            email = s.email,
            phone = s.phone,
            age = s.age.toIntOrNull() ?: 0,
            password = s.password
        )
        viewModelScope.launch {
            when (val result = register(data)) {
                is AppResult.Success -> _state.update { it.copy(isLoading = false, isRegistered = true) }
                is AppResult.Failure -> _state.update { state ->
                    val error = result.error
                    if (error is DomainError.Validation) {
                        state.copy(isLoading = false, fieldErrors = error.errors.associate { it.field to it.reason })
                    } else {
                        state.copy(isLoading = false, error = error)
                    }
                }
            }
        }
    }

    private fun edit(field: FormField?, change: RegisterUiState.() -> RegisterUiState) = _state.update {
        val changed = it.change()
        changed.copy(fieldErrors = if (field != null) changed.fieldErrors - field else changed.fieldErrors, error = null)
    }
}
