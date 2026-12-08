package com.tyshko.rysporty.feature.auth.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tyshko.domain.common.AppResult
import com.tyshko.domain.common.DomainError
import com.tyshko.domain.model.auth.Credentials
import com.tyshko.domain.usecase.auth.LoginUseCase
import com.tyshko.domain.validation.FormField
import com.tyshko.domain.validation.ValidationReason
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val fieldErrors: Map<FormField, ValidationReason> = emptyMap(),
    val error: DomainError? = null,
    val isLoading: Boolean = false,
    val isLoggedIn: Boolean = false
)

class LoginViewModel(private val login: LoginUseCase) : ViewModel() {

    private val _state = MutableStateFlow(LoginUiState())
    val state: StateFlow<LoginUiState> = _state.asStateFlow()

    fun onEmailChange(value: String) = _state.update {
        it.copy(email = value, fieldErrors = it.fieldErrors - FormField.EMAIL, error = null)
    }

    fun onPasswordChange(value: String) = _state.update {
        it.copy(password = value, fieldErrors = it.fieldErrors - FormField.PASSWORD, error = null)
    }

    fun submit() {
        val current = _state.value
        if (current.isLoading) return
        _state.update { it.copy(isLoading = true, error = null) }

        viewModelScope.launch {
            when (val result = login(Credentials(current.email, current.password))) {
                is AppResult.Success -> _state.update { it.copy(isLoading = false, isLoggedIn = true) }
                is AppResult.Failure -> _state.update { it.withError(result.error) }
            }
        }
    }

    private fun LoginUiState.withError(error: DomainError): LoginUiState =
        if (error is DomainError.Validation) {
            copy(isLoading = false, fieldErrors = error.errors.associate { it.field to it.reason })
        } else {
            copy(isLoading = false, error = error)
        }
}
