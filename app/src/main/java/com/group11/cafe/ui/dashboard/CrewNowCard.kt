package com.group11.cafe.ui.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.PanTool
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.group11.cafe.data.model.EventMember
import com.group11.cafe.data.model.HelpRequest
import com.group11.cafe.data.model.Session
import com.group11.cafe.data.model.Task
import com.group11.cafe.data.model.UserRole
import com.group11.cafe.data.repository.HelpRepository
import com.group11.cafe.data.repository.SessionRepository
import com.group11.cafe.data.repository.TaskRepository
import com.group11.cafe.ui.components.StatusChip
import com.group11.cafe.ui.components.currentTime
import com.group11.cafe.utils.TimeUtils

@Composable
fun CrewNowCard(uid: String, memberships: List<EventMember>) {
    val staffEvents = memberships
        .filter { it.role == UserRole.CREW || it.role == UserRole.ORGANIZER }
        .map { it.eventId }
    if (staffEvents.isEmpty()) return

    var tasks by remember { mutableStateOf<Map<String, List<Task>>>(emptyMap()) }
    var sessions by remember { mutableStateOf<Map<String, List<Session>>>(emptyMap()) }
    var help by remember { mutableStateOf<Map<String, List<HelpRequest>>>(emptyMap()) }
    val now = currentTime()

    DisposableEffect(staffEvents) {
        val listeners = staffEvents.flatMap { eventId ->
            listOf(
                TaskRepository().listenAssigned(eventId, uid, { tasks = tasks + (eventId to it) }, {}),
                SessionRepository().listenToSessions(eventId, { sessions = sessions + (eventId to it) }, {}),
                HelpRepository().listen(eventId, { help = help + (eventId to it) }, {})
            )
        }
        onDispose { listeners.forEach { it.remove() } }
    }

    fun timeOf(task: Task): String? {
        val session = sessions[task.eventId]?.find { it.id == task.sessionId } ?: return null
        return TimeUtils.addMinutes(session.startTime, task.offsetMinutes.toLong())
    }

    // Only use events where this person is still crew, and skip tasks from past days.
    val next = tasks.filterKeys { it in staffEvents }.values.flatten()
        .filter { !it.done && timeOf(it) != null && !TimeUtils.isBeforeToday(it.eventDate, now) }
        .minByOrNull { TimeUtils.toMillis(it.eventDate, timeOf(it) ?: "") ?: Long.MAX_VALUE }
    val openHelp = help.filterKeys { it in staffEvents }.values.flatten().count { it.status == "open" }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("On shift", style = MaterialTheme.typography.titleLarge)
            if (next == null) {
                Text("No tasks waiting for you.", color = MaterialTheme.colorScheme.onPrimaryContainer)
            } else {
                val time = timeOf(next) ?: ""
                val due = TimeUtils.toMillis(next.eventDate, time)
                val session = sessions[next.eventId]?.find { it.id == next.sessionId }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Checklist, null, tint = MaterialTheme.colorScheme.primary)
                    Column(Modifier.weight(1f).padding(horizontal = 10.dp)) {
                        Text("$time  ${next.title}", style = MaterialTheme.typography.titleMedium)
                        if (session != null) {
                            Text("${session.title} at ${session.location}", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    if (due != null && due < now) {
                        StatusChip("Overdue", Icons.Outlined.Warning, MaterialTheme.colorScheme.error)
                    } else {
                        Text(TimeUtils.timeLeft(next.eventDate, time, now), style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
            if (openHelp > 0) {
                StatusChip("$openHelp open help request" + if (openHelp > 1) "s" else "", Icons.Outlined.PanTool,
                    MaterialTheme.colorScheme.tertiary)
            }
        }
    }
}
