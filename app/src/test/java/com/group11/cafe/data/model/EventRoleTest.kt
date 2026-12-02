package com.group11.cafe.data.model

import com.group11.cafe.utils.ParticipantQrParser
import org.junit.Assert.*
import org.junit.Test

class EventRoleTest {
    @Test fun onlyStaffCanReceiveTasks() {
        assertTrue(UserRole.canWork("Organizer"))
        assertTrue(UserRole.canWork("Crew"))
        assertFalse(UserRole.canWork("Participant"))
        assertFalse(UserRole.canWork(""))
    }

    @Test fun everyPassResolvesToItsOwnUid() {
        for (uid in listOf("abc123", "anonymous-42", "GUEST")) {
            assertEquals(uid, ParticipantQrParser.userId(ParticipantQrParser.pass(uid)))
        }
        assertNull(ParticipantQrParser.userId("CAFE-"))
        assertNull(ParticipantQrParser.userId("CAFE-a/b"))
    }
}
