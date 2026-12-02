package com.group11.cafe.navigation

sealed class Screen(val route: String) {

    object Login : Screen("login")

    object Register : Screen("register")

    object Dashboard : Screen("dashboard")

    object Settings : Screen("settings")
    object Discover : Screen("discover")
    object MyTasks : Screen("my_tasks")
    object Members : Screen("members/{eventId}") {
        fun createRoute(eventId: String) = "members/$eventId"
    }

    object CreateEvent :
        Screen("create_event")

    object EventDetails :
        Screen("event_details/{eventId}") {

        fun createRoute(
            eventId: String
        ) = "event_details/$eventId"
    }

    object Announcements :
        Screen("announcements/{eventId}") {

        fun createRoute(
            eventId: String
        ) = "announcements/$eventId"
    }

    object AskHelp :
        Screen("ask_help/{eventId}") {

        fun createRoute(
            eventId: String
        ) = "ask_help/$eventId"
    }

    object HelpList :
        Screen("help_list/{eventId}") {

        fun createRoute(
            eventId: String
        ) = "help_list/$eventId"
    }

    object SessionList :
        Screen("session_list/{eventId}") {

        fun createRoute(
            eventId: String
        ) = "session_list/$eventId"
    }

    object CreateSession :
        Screen("create_session/{eventId}") {

        fun createRoute(
            eventId: String
        ) = "create_session/$eventId"
    }

    object EditSession :
        Screen("edit_session/{eventId}/{sessionId}") {

        fun createRoute(
            eventId: String,
            sessionId: String
        ) = "edit_session/$eventId/$sessionId"
    }

    object EditEvent :
        Screen("edit_event/{eventId}") {

        fun createRoute(
            eventId: String
        ) = "edit_event/$eventId"
    }

    object SessionDetails :
        Screen("session_details/{eventId}/{sessionId}") {

        fun createRoute(
            eventId: String,
            sessionId: String
        ) = "session_details/$eventId/$sessionId"
    }

    object SessionTasks :
        Screen("session_tasks/{eventId}/{sessionId}") {

        fun createRoute(
            eventId: String,
            sessionId: String
        ) = "session_tasks/$eventId/$sessionId"
    }

    object ShiftSchedule :
        Screen("shift_schedule/{eventId}/{sessionId}") {

        fun createRoute(
            eventId: String,
            sessionId: String
        ) = "shift_schedule/$eventId/$sessionId"
    }

    object AttendanceScanner :
        Screen("attendance_scanner/{eventId}/{sessionId}") {

        fun createRoute(
            eventId: String,
            sessionId: String
        ) = "attendance_scanner/$eventId/$sessionId"
    }

    object AttendanceList :
        Screen("attendance_list/{eventId}/{sessionId}") {

        fun createRoute(
            eventId: String,
            sessionId: String
        ) = "attendance_list/$eventId/$sessionId"
    }
}