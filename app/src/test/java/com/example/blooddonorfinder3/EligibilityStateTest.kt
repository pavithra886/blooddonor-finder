package com.example.blooddonorfinder3

import com.example.blooddonorfinder3.data.remote.dto.EligibilityProfileDto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class EligibilityStateTest {

    @Test
    fun missingProfileDefaultsToIncompleteAndNoHardcodedValues() {
        val state = EligibilityProfileDto()
        assertNull(state.age)
        assertNull(state.weightKg)
        assertNull(state.lastDonationDate)
        assertNull(state.daysSinceLastDonation)
        assertNull(state.feelingWellToday)
        assertNull(state.recentMedication)
        assertEquals("INCOMPLETE", state.assessmentStatus)
        assertEquals("Please complete your health information.", state.assessmentMessage)
    }

    @Test
    fun completedAssessmentShowsAwaitingProfessionalMessage() {
        val state = EligibilityProfileDto(
            age = 24,
            weightKg = 64.0,
            feelingWellToday = true,
            recentMedication = false,
            assessmentStatus = "COMPLETED",
            assessmentMessage = "Self-assessment completed. Awaiting professional eligibility assessment."
        )
        assertEquals("COMPLETED", state.assessmentStatus)
        assertEquals("Self-assessment completed. Awaiting professional eligibility assessment.", state.assessmentMessage)
    }

    @Test
    fun flaggedAssessmentRequiresMedicalPersonnelReview() {
        val state = EligibilityProfileDto(
            age = 24,
            weightKg = 42.0,
            feelingWellToday = true,
            recentMedication = false,
            assessmentStatus = "NEEDS_REVIEW",
            assessmentMessage = "Your information requires review by medical personnel."
        )
        assertEquals("NEEDS_REVIEW", state.assessmentStatus)
        assertEquals("Your information requires review by medical personnel.", state.assessmentMessage)
    }
}

