package com.group11.cafe.utils

object EventDeleteSteps {

    // Collections cleared (by eventId) before the event itself is deleted.
    val names = listOf(
        "eventCodes",
        "sessions",
        "tasks",
        "announcements",
        "helpRequests",
        "attendance",
        "eventMembers"
    )

    fun run(
        steps: List<(onSuccess: () -> Unit, onFailure: (Exception) -> Unit) -> Unit>,
        onSuccess: () -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        fun next(index: Int) {
            if (index == steps.size) {
                onSuccess()
                return
            }

            steps[index](
                { next(index + 1) },
                onFailure
            )
        }

        next(0)
    }
}
