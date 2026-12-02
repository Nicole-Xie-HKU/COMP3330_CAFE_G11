package com.group11.cafe.data.model

data class Event(
    val id: String = "",
    val name: String = "",
    val description: String = "",
    val date: String = "",
    val organizerId: String = "",
    val createdAt: Long = 0,
    val hostName: String = ""
)