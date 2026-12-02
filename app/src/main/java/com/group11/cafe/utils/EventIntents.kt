package com.group11.cafe.utils

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.provider.CalendarContract
import android.widget.Toast
import com.group11.cafe.data.model.Event

object EventIntents {

    fun share(context: Context, event: Event, firstStart: String?, extraLine: String = "") {
        var text = event.name + "\n" + event.date
        if (firstStart != null) {
            text += ", starts at $firstStart"
        }
        if (event.description.isNotBlank()) {
            text += "\n" + event.description
        }
        if (extraLine.isNotBlank()) {
            text += "\n" + extraLine
        }

        val intent = Intent(Intent.ACTION_SEND)
        intent.type = "text/plain"
        intent.putExtra(Intent.EXTRA_TEXT, text)
        open(context, Intent.createChooser(intent, "Share event"))
    }

    fun addToCalendar(context: Context, event: Event, start: String?, end: String?) {
        val intent = Intent(Intent.ACTION_INSERT)
        intent.data = CalendarContract.Events.CONTENT_URI
        intent.putExtra(CalendarContract.Events.TITLE, event.name)
        intent.putExtra(CalendarContract.Events.DESCRIPTION, event.description)

        val begin = if (start != null) TimeUtils.toMillis(event.date, start) else null
        val finish = if (end != null) TimeUtils.toMillis(event.date, end) else null

        if (begin != null && finish != null) {
            intent.putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, begin)
            intent.putExtra(CalendarContract.EXTRA_EVENT_END_TIME, finish)
        } else {
            val day = TimeUtils.toMillis(event.date, "0:00")
            if (day != null) {
                intent.putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, day)
                intent.putExtra(CalendarContract.EXTRA_EVENT_END_TIME, day + 24 * 60 * 60 * 1000L)
            }
            intent.putExtra(CalendarContract.EXTRA_EVENT_ALL_DAY, true)
        }

        open(context, intent)
    }

    private fun open(context: Context, intent: Intent) {
        try {
            context.startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(context, "No app found.", Toast.LENGTH_SHORT).show()
        }
    }
}
