package com.group11.cafe.utils

import com.group11.cafe.data.model.Session

object ShiftAmount {

    const val MIN = -120
    const val MAX = 240

    fun clamp(minutes: Int): Int {
        return minutes.coerceIn(MIN, MAX)
    }

    fun label(minutes: Int): String {
        return if (minutes > 0) "+$minutes min" else "$minutes min"
    }

    fun earliest(sessions: List<Session>): Session? {
        return sessions
            .filter { TimeUtils.toMinutes(it.startTime) != null }
            .minByOrNull { TimeUtils.toMinutes(it.startTime) ?: 0 }
    }
}
