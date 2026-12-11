package com.tyshko.rysporty.feature

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.tyshko.domain.common.DomainError
import com.tyshko.domain.model.auth.AuthSession
import com.tyshko.rysporty.R
import com.tyshko.rysporty.feature.auth.login.LoginScreen
import com.tyshko.rysporty.feature.auth.register.RegisterScreen
import com.tyshko.rysporty.feature.landing.LandingScreen
import com.tyshko.rysporty.testing.FakeAuthRepository
import com.tyshko.rysporty.testing.TestUseCases
import com.tyshko.rysporty.testing.landingViewModel
import com.tyshko.rysporty.testing.loginViewModel
import com.tyshko.rysporty.testing.registerViewModel
import com.tyshko.rysporty.ui.str
import com.tyshko.rysporty.ui.theme.RYSportyTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AuthScreensTest {

    @get:Rule
    val composeRule = createComposeRule()

    // Landing

    @Test
    fun landing_loggedOut_showsLoginAndRegisterAfterIntro() {
        var loginClicked = false
        val viewModel = TestUseCases(auth = FakeAuthRepository(null)).landingViewModel()
        composeRule.setContent {
            RYSportyTheme {
                LandingScreen(onLogin = { loginClicked = true }, onRegister = {}, onLoggedIn = {}, viewModel = viewModel)
            }
        }

        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodes(hasText(str(R.string.landing_login))).fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText(str(R.string.landing_register)).assertIsDisplayed()
        composeRule.onNodeWithText(str(R.string.landing_login)).performClick()

        assertTrue(loginClicked)
    }

    @Test
    fun landing_loggedIn_opensMainWithoutButtons() {
        var openedMain = false
        val viewModel = TestUseCases(auth = FakeAuthRepository(AuthSession(1))).landingViewModel()
        composeRule.setContent {
            RYSportyTheme {
                LandingScreen(onLogin = {}, onRegister = {}, onLoggedIn = { openedMain = true }, viewModel = viewModel)
            }
        }

        composeRule.waitUntil(timeoutMillis = 5_000) { openedMain }
        composeRule.onNodeWithText(str(R.string.landing_login)).assertDoesNotExist()
    }

    // Login

    @Test
    fun login_emptyForm_showsRequiredErrors() {
        val useCases = TestUseCases()
        composeRule.setContent {
            RYSportyTheme {
                LoginScreen(onBack = {}, onLoggedIn = {}, onRegisterClick = {}, viewModel = useCases.loginViewModel())
            }
        }

        composeRule.onNodeWithText(str(R.string.landing_login)).performClick()

        assertEquals(2, composeRule.onAllNodesWithText(str(R.string.validation_required)).fetchSemanticsNodes().size)
    }

    @Test
    fun login_wrongPassword_showsLocalizedError() {
        val useCases = TestUseCases().apply { auth.failure = DomainError.BadRequest("Invalid email or password") }
        composeRule.setContent {
            RYSportyTheme {
                LoginScreen(onBack = {}, onLoggedIn = {}, onRegisterClick = {}, viewModel = useCases.loginViewModel())
            }
        }

        composeRule.onNodeWithText(str(R.string.field_email)).performTextInput("olena@test.com")
        composeRule.onNodeWithText(str(R.string.field_password)).performTextInput("wrong-pass")
        composeRule.onNodeWithText(str(R.string.landing_login)).performClick()

        composeRule.onNodeWithText(str(R.string.error_invalid_credentials)).assertIsDisplayed()
    }

    @Test
    fun login_validCredentials_navigatesToMain() {
        var loggedIn = false
        val useCases = TestUseCases()
        composeRule.setContent {
            RYSportyTheme {
                LoginScreen(onBack = {}, onLoggedIn = { loggedIn = true }, onRegisterClick = {}, viewModel = useCases.loginViewModel())
            }
        }

        composeRule.onNodeWithText(str(R.string.field_email)).performTextInput("olena@test.com")
        composeRule.onNodeWithText(str(R.string.field_password)).performTextInput("password123")
        composeRule.onNodeWithText(str(R.string.landing_login)).performClick()

        composeRule.waitUntil(timeoutMillis = 3_000) { loggedIn }
        assertEquals("olena@test.com", useCases.auth.lastCredentials?.email)
    }

    // Register

    @Test
    fun register_differentPasswords_showMismatchError() {
        val useCases = TestUseCases()
        composeRule.setContent {
            RYSportyTheme {
                RegisterScreen(onBack = {}, onRegistered = {}, onLoginClick = {}, viewModel = useCases.registerViewModel())
            }
        }

        composeRule.onNodeWithText(str(R.string.field_password)).performScrollTo().performTextInput("password123")
        composeRule.onNodeWithText(str(R.string.field_password_confirm)).performScrollTo().performTextInput("password124")
        composeRule.onNodeWithText(str(R.string.landing_register)).performScrollTo().performClick()

        composeRule.onNodeWithText(str(R.string.passwords_mismatch)).assertIsDisplayed()
    }

    @Test
    fun register_withoutBirthDate_showsRequiredError() {
        val useCases = TestUseCases()
        composeRule.setContent {
            RYSportyTheme {
                RegisterScreen(onBack = {}, onRegistered = {}, onLoginClick = {}, viewModel = useCases.registerViewModel())
            }
        }

        composeRule.onNodeWithText(str(R.string.field_password)).performScrollTo().performTextInput("password123")
        composeRule.onNodeWithText(str(R.string.field_password_confirm)).performScrollTo().performTextInput("password123")
        composeRule.onNodeWithText(str(R.string.landing_register)).performScrollTo().performClick()

        composeRule.onNodeWithText(str(R.string.validation_required)).performScrollTo().assertIsDisplayed()
        assertEquals(null, useCases.auth.lastRegistration)
    }
}
