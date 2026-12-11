package com.tyshko.rysporty.ui

import com.tyshko.domain.common.DomainError
import com.tyshko.domain.validation.ValidationReason
import com.tyshko.rysporty.R
import com.tyshko.rysporty.ui.util.formatKm
import com.tyshko.rysporty.ui.util.messageRes
import org.junit.Assert.assertEquals
import org.junit.Test

class ErrorTextTest {

    @Test
    fun `known server messages get their own texts`() {
        assertEquals(R.string.error_no_spots, DomainError.Conflict("There are no free spots left").messageRes())
        assertEquals(R.string.error_nickname_taken, DomainError.Conflict("This nickname is already taken").messageRes())
        assertEquals(R.string.error_invalid_credentials, DomainError.BadRequest("Invalid email or password").messageRes())
        assertEquals(R.string.error_age_restriction, DomainError.Forbidden("Minimum age for this event is 18").messageRes())
    }

    @Test
    fun `unknown messages fall back to the error type`() {
        assertEquals(R.string.error_conflict, DomainError.Conflict("Something new").messageRes())
        assertEquals(R.string.error_network, DomainError.Network.messageRes())
        assertEquals(R.string.error_unauthorized, DomainError.Unauthorized.messageRes())
        assertEquals(R.string.error_location, DomainError.LocationUnavailable.messageRes())
        assertEquals(R.string.error_server, DomainError.Server(null).messageRes())
    }

    @Test
    fun `validation reasons are mapped to texts`() {
        assertEquals(R.string.validation_required, ValidationReason.REQUIRED.messageRes())
        assertEquals(R.string.validation_in_future, ValidationReason.MUST_BE_IN_FUTURE.messageRes())
        assertEquals(R.string.validation_too_large, ValidationReason.TOO_LARGE.messageRes())
    }

    @Test
    fun `distance is shown with one decimal`() {
        assertEquals("0.5", 0.46.formatKm())
        assertEquals("12.0", 12.0.formatKm())
    }
}
