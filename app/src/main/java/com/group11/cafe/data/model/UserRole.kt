package com.group11.cafe.data.model

object UserRole {

    const val ORGANIZER = "Organizer"

    const val CREW = "Crew"

    const val PARTICIPANT = "Participant"

    fun canWork(role: String) = role == ORGANIZER || role == CREW
}
