package com.tyshko.domain.validation

import com.tyshko.domain.model.auth.RegistrationData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Clock
import java.time.LocalDate
import java.time.ZoneOffset

class RegistrationValidatorTest {

    private val today = LocalDate.of(2026, 12, 1)
    private val validator = RegistrationValidator(Clock.fixed(today.atStartOfDay(ZoneOffset.UTC).toInstant(), ZoneOffset.UTC))

    private val valid = RegistrationData(
        firstName = "Богдан",
        lastName = "Учасник",
        nickname = "bohdan_run",
        email = "bohdan@test.com",
        phone = "+380501234567",
        birthDate = today.minusYears(22),
        password = "password123"
    )

    @Test
    fun `valid data passes`() {
        assertTrue(validator.validate(valid).isValid)
    }

    @Test
    fun `invalid email is rejected`() {
        val result = validator.validate(valid.copy(email = "not-an-email"))
        assertEquals(ValidationReason.INVALID_FORMAT, result.errorFor(FormField.EMAIL))
    }

    @Test
    fun `short password is rejected`() {
        val result = validator.validate(valid.copy(password = "123"))
        assertEquals(ValidationReason.TOO_SHORT, result.errorFor(FormField.PASSWORD))
    }

    @Test
    fun `age below 12 is rejected`() {
        val result = validator.validate(valid.copy(birthDate = today.minusYears(10)))
        assertEquals(ValidationReason.OUT_OF_RANGE, result.errorFor(FormField.BIRTH_DATE))
    }

    @Test
    fun `birth date in the future is rejected`() {
        val result = validator.validate(valid.copy(birthDate = today.plusDays(1)))
        assertEquals(ValidationReason.OUT_OF_RANGE, result.errorFor(FormField.BIRTH_DATE))
    }

    @Test
    fun `age is counted in full years`() {
        // Turns 12 tomorrow, so is still 11 today
        val result = validator.validate(valid.copy(birthDate = today.minusYears(12).plusDays(1)))
        assertEquals(ValidationReason.OUT_OF_RANGE, result.errorFor(FormField.BIRTH_DATE))
    }

    @Test
    fun `several errors are reported at once`() {
        val result = validator.validate(valid.copy(firstName = "", email = "x", password = "1"))
        assertEquals(3, result.errors.size)
    }
}
