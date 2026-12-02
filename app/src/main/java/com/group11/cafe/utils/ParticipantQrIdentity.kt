package com.group11.cafe.utils

data class ParticipantQrIdentity(
    val id: String,
    val isGuest: Boolean
)

object ParticipantQrParser {

    private const val PARTICIPANT_PREFIX = "CAFE-"
    const val GUEST_QR_CODE = "CAFE-GUEST"

    fun pass(uid: String) = PARTICIPANT_PREFIX + uid

    fun userId(value: String): String? {
        val text = value.trim()
        if (!text.startsWith(PARTICIPANT_PREFIX)) return null
        return text.removePrefix(PARTICIPANT_PREFIX).takeIf { it.isNotBlank() && '/' !in it }
    }

    fun parse(value: String): ParticipantQrIdentity? {
        val trimmedValue = value.trim()

        if (trimmedValue == GUEST_QR_CODE) {
            return ParticipantQrIdentity(
                id = GUEST_QR_CODE,
                isGuest = true
            )
        }

        val id = userId(trimmedValue) ?: return null

        return ParticipantQrIdentity(
            id = id,
            isGuest = false
        )
    }
}
