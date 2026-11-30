package com.example.blooddonorfinder3

import com.example.blooddonorfinder3.data.remote.dto.RequestStatsDto
import com.example.blooddonorfinder3.model.BloodRequest
import com.example.blooddonorfinder3.model.RequestStatus
import com.example.blooddonorfinder3.model.UrgencyLevel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RequestStatsTest {

    @Test
    fun testInitialEmptyState_hasZeroCounts() {
        val stats = RequestStatsDto(
            pending = 0,
            accepted = 0,
            fulfilled = 0,
            hasDonorActivity = false,
            registeredDonorsCount = 0
        )
        assertEquals(0, stats.pending)
        assertEquals(0, stats.accepted)
        assertEquals(0, stats.fulfilled)
        assertFalse(stats.hasDonorActivity)
    }

    @Test
    fun testDonorRegistered_butNoRequestAccepted() {
        val stats = RequestStatsDto(
            pending = 1,
            accepted = 0,
            fulfilled = 0,
            hasDonorActivity = false,
            registeredDonorsCount = 1
        )
        assertEquals(1, stats.pending)
        assertEquals(0, stats.accepted)
        assertEquals(0, stats.fulfilled)
        assertFalse(stats.hasDonorActivity)
    }

    @Test
    fun testDonorAcceptsRequest_acceptedCountIncreases() {
        val initial = RequestStatsDto(
            pending = 1,
            accepted = 0,
            fulfilled = 0,
            hasDonorActivity = false,
            registeredDonorsCount = 1
        )
        // Donor accepts
        val updated = initial.copy(
            pending = initial.pending - 1,
            accepted = initial.accepted + 1,
            hasDonorActivity = true
        )
        assertEquals(0, updated.pending)
        assertEquals(1, updated.accepted)
        assertEquals(0, updated.fulfilled)
        assertTrue(updated.hasDonorActivity)
    }

    @Test
    fun testRequestFulfilled_fulfilledIncreases() {
        val acceptedState = RequestStatsDto(
            pending = 0,
            accepted = 1,
            fulfilled = 0,
            hasDonorActivity = true,
            registeredDonorsCount = 1
        )
        // Mark fulfilled
        val fulfilledState = acceptedState.copy(
            accepted = acceptedState.accepted - 1,
            fulfilled = acceptedState.fulfilled + 1
        )
        assertEquals(0, fulfilledState.pending)
        assertEquals(0, fulfilledState.accepted)
        assertEquals(1, fulfilledState.fulfilled)
    }

    @Test
    fun testRequestCancelled_countsRemainAccurate() {
        val pendingState = RequestStatsDto(
            pending = 1,
            accepted = 0,
            fulfilled = 0,
            hasDonorActivity = false,
            registeredDonorsCount = 1
        )
        // Recipient cancels request
        val cancelledState = pendingState.copy(
            pending = 0
        )
        assertEquals(0, cancelledState.pending)
        assertEquals(0, cancelledState.accepted)
        assertEquals(0, cancelledState.fulfilled)
    }

    @Test
    fun testFilterMutualExclusivity() {
        val req1 = BloodRequest(
            id = "BL101",
            recipientName = "Alice",
            bloodGroup = "O+",
            units = 1,
            hospitalName = "Apollo Hospital",
            neededByTime = "2 PM",
            urgency = UrgencyLevel.URGENT,
            status = RequestStatus.PENDING,
            alertRadiusKm = 5,
            notifiedCount = 4,
            createdAt = "10:00 AM"
        )
        val req2 = BloodRequest(
            id = "BL102",
            recipientName = "Alice",
            bloodGroup = "A+",
            units = 2,
            hospitalName = "MIOT Hospital",
            neededByTime = "4 PM",
            urgency = UrgencyLevel.URGENT,
            status = RequestStatus.ACCEPTED,
            alertRadiusKm = 10,
            notifiedCount = 6,
            createdAt = "11:00 AM"
        )
        val req3 = BloodRequest(
            id = "BL103",
            recipientName = "Alice",
            bloodGroup = "B+",
            units = 1,
            hospitalName = "Fortis Malar",
            neededByTime = "Yesterday",
            urgency = UrgencyLevel.ROUTINE,
            status = RequestStatus.FULFILLED,
            alertRadiusKm = 5,
            notifiedCount = 2,
            createdAt = "Yesterday"
        )
        val all = listOf(req1, req2, req3)

        val pending = all.filter { it.status == RequestStatus.PENDING }
        val accepted = all.filter { it.status == RequestStatus.ACCEPTED }
        val fulfilled = all.filter { it.status == RequestStatus.FULFILLED }

        assertEquals(1, pending.size)
        assertEquals(1, accepted.size)
        assertEquals(1, fulfilled.size)

        // Ensure no overlap between states
        assertTrue(pending.none { it.status == RequestStatus.ACCEPTED || it.status == RequestStatus.FULFILLED })
        assertTrue(accepted.none { it.status == RequestStatus.PENDING || it.status == RequestStatus.FULFILLED })
        assertTrue(fulfilled.none { it.status == RequestStatus.PENDING || it.status == RequestStatus.ACCEPTED })
    }
}

