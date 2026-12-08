package com.tyshko.domain.validation

import com.tyshko.domain.fake.TestData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Clock
import java.time.ZoneOffset

class EventValidatorTest {

    private val validator = EventValidator(clock = Clock.fixed(TestData.NOW, ZoneOffset.UTC))

    @Test
    fun `valid draft passes`() {
        assertTrue(validator.validate(TestData.draft()).isValid)
    }

    @Test
    fun `start time in the past is rejected`() {
        val result = validator.validate(TestData.draft(startTime = TestData.NOW.minusSeconds(60)))
        assertEquals(ValidationReason.MUST_BE_IN_FUTURE, result.errorFor(FormField.START_TIME))
    }

    @Test
    fun `short title is rejected`() {
        val result = validator.validate(TestData.draft(title = "Ok"))
        assertEquals(ValidationReason.TOO_SHORT, result.errorFor(FormField.TITLE))
    }

    @Test
    fun `min age greater than max age is rejected`() {
        val result = validator.validate(TestData.draft(minAge = 30, maxAge = 18))
        assertEquals(ValidationReason.MIN_GREATER_THAN_MAX, result.errorFor(FormField.MAX_AGE))
    }

    @Test
    fun `participant limit below 2 is rejected`() {
        val result = validator.validate(TestData.draft(maxParticipants = 1))
        assertEquals(ValidationReason.OUT_OF_RANGE, result.errorFor(FormField.MAX_PARTICIPANTS))
    }

    @Test
    fun `more than 10 photos in total is rejected`() {
        val result = validator.validatePhotos(List(3) { TestData.png() }, existingCount = 8)
        assertEquals(ValidationReason.TOO_MANY, result.errorFor(FormField.PHOTOS))
    }

    @Test
    fun `too large photo is rejected`() {
        val result = validator.validatePhotos(listOf(TestData.png(sizeBytes = 6 * 1024 * 1024)))
        assertEquals(ValidationReason.TOO_LARGE, result.errorFor(FormField.PHOTOS))
    }

    @Test
    fun `blank comment is rejected`() {
        assertFalse(validator.validateComment("   ").isValid)
    }
}
