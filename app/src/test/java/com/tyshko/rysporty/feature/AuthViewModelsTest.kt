package com.tyshko.rysporty.feature

import com.tyshko.domain.common.DomainError
import com.tyshko.domain.validation.FormField
import com.tyshko.domain.validation.ValidationReason
import com.tyshko.rysporty.MainDispatcherRule
import com.tyshko.rysporty.feature.auth.register.RegisterViewModel
import com.tyshko.rysporty.testing.TestUseCases
import com.tyshko.rysporty.testing.loginViewModel
import com.tyshko.rysporty.testing.registerViewModel
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate

class AuthViewModelsTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    private val useCases = TestUseCases()

    // Login

    @Test
    fun `successful login sets isLoggedIn and normalizes email`() = runTest {
        val viewModel = useCases.loginViewModel()
        viewModel.onEmailChange("  Olena@Test.com ")
        viewModel.onPasswordChange("password123")

        viewModel.submit()

        assertTrue(viewModel.state.value.isLoggedIn)
        assertEquals("olena@test.com", useCases.auth.lastCredentials?.email)
    }

    @Test
    fun `empty login form shows field errors and does not call the server`() = runTest {
        val viewModel = useCases.loginViewModel()

        viewModel.submit()

        val errors = viewModel.state.value.fieldErrors
        assertEquals(ValidationReason.REQUIRED, errors[FormField.EMAIL])
        assertEquals(ValidationReason.REQUIRED, errors[FormField.PASSWORD])
        assertNull(useCases.auth.lastCredentials)
    }

    @Test
    fun `server error is shown and cleared after editing`() = runTest {
        useCases.auth.failure = DomainError.BadRequest("Invalid email or password")
        val viewModel = useCases.loginViewModel()
        viewModel.onEmailChange("a@b.com")
        viewModel.onPasswordChange("wrong-pass")

        viewModel.submit()
        assertEquals(DomainError.BadRequest("Invalid email or password"), viewModel.state.value.error)
        assertFalse(viewModel.state.value.isLoading)

        viewModel.onPasswordChange("other-pass")
        assertNull(viewModel.state.value.error)
    }

    // Register

    private fun RegisterViewModel.fillValid(birthDate: LocalDate? = LocalDate.now().minusYears(22)) {
        onFirstNameChange("Богдан")
        onLastNameChange("Учасник")
        onNicknameChange("bohdan")
        onEmailChange("bohdan@test.com")
        onPasswordChange("password123")
        onPasswordConfirmChange("password123")
        birthDate?.let(::onBirthDateChange)
    }

    @Test
    fun `registration sends birth date and marks user as registered`() = runTest {
        val viewModel = useCases.registerViewModel().apply { fillValid() }

        viewModel.submit()

        assertTrue(viewModel.state.value.isRegistered)
        assertEquals(LocalDate.now().minusYears(22), useCases.auth.lastRegistration?.birthDate)
    }

    @Test
    fun `different passwords are reported before any request`() = runTest {
        val viewModel = useCases.registerViewModel().apply {
            fillValid()
            onPasswordConfirmChange("another123")
        }

        viewModel.submit()

        assertTrue(viewModel.state.value.passwordsMismatch)
        assertNull(useCases.auth.lastRegistration)
    }

    @Test
    fun `missing birth date is required`() = runTest {
        val viewModel = useCases.registerViewModel().apply { fillValid(birthDate = null) }

        viewModel.submit()

        assertEquals(ValidationReason.REQUIRED, viewModel.state.value.fieldErrors[FormField.BIRTH_DATE])
        assertNull(useCases.auth.lastRegistration)
    }

    @Test
    fun `user younger than 12 can't register`() = runTest {
        val viewModel = useCases.registerViewModel().apply { fillValid(LocalDate.now().minusYears(10)) }

        viewModel.submit()

        assertEquals(ValidationReason.OUT_OF_RANGE, viewModel.state.value.fieldErrors[FormField.BIRTH_DATE])
        assertFalse(viewModel.state.value.isRegistered)
    }
}
