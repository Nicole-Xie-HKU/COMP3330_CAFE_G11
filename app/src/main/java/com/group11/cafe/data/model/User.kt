package com.group11.cafe.data.model

import com.google.firebase.firestore.Exclude

data class User(
    val id: String = "",
    val name: String = "",
    val email: String = "",
    @get:Exclude val role: String = "",
    @get:Exclude val inviteCode: String = "",
    val participantQrCode: String = ""
)