package com.group11.cafe.data.model

data class EventMember(
    val eventId: String = "",
    val userId: String = "",
    val name: String = "",
    val role: String = "",
    val teamName: String = "",
    val code: String = "",
    val joinedAt: Long = 0
)
