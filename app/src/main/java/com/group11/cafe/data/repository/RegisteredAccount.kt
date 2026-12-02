package com.group11.cafe.data.repository

import com.group11.cafe.data.model.User
import com.group11.cafe.data.model.UserRole

// Kept for callers of the original account builder.
private const val COULD_NOT_CREATE_ACCOUNT =
    "Could not create the account."

data class RegisteredAccount(
    val user: User?,
    val error: Exception?
)

fun registeredAccount(
    uid: String?,
    name: String,
    email: String,
    role: String,
    inviteCode: String
): RegisteredAccount {
    if (uid == null) {
        return RegisteredAccount(
            user = null,
            error = Exception(COULD_NOT_CREATE_ACCOUNT)
        )
    }

    return RegisteredAccount(
        user = User(
            id = uid,
            name = name,
            email = email,
            role = role,
            inviteCode = if (role == UserRole.ORGANIZER) {
                inviteCode
            } else {
                ""
            },
            participantQrCode = if (role == UserRole.PARTICIPANT) {
                "CAFE-$uid"
            } else {
                ""
            }
        ),
        error = null
    )
}
