package com.group11.cafe.ui.task

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import com.group11.cafe.ui.components.ChoiceMenu
import com.group11.cafe.ui.components.OverflowMenu
import com.group11.cafe.ui.components.PrimaryButton
import com.group11.cafe.ui.components.StatusChip

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.firebase.auth.FirebaseAuth
import com.group11.cafe.data.model.Event
import com.group11.cafe.data.model.Session
import com.group11.cafe.data.model.Task
import com.group11.cafe.data.model.EventMember
import com.group11.cafe.data.model.UserRole
import androidx.compose.runtime.DisposableEffect
import com.group11.cafe.utils.TimeUtils
import com.group11.cafe.viewmodel.EventViewModel
import com.group11.cafe.data.repository.EventMemberRepository
import com.group11.cafe.viewmodel.SessionViewModel
import com.group11.cafe.viewmodel.TaskViewModel
import java.util.UUID

@Composable
fun SessionTasksPage(
    sessionId: String,
    canEdit: Boolean
) {
    val sessionViewModel: SessionViewModel = viewModel()
    val eventViewModel: EventViewModel = viewModel()
    val members = remember { EventMemberRepository() }
    val taskViewModel: TaskViewModel = viewModel()
    val userId = FirebaseAuth.getInstance().currentUser?.uid.orEmpty()

    var session by remember { mutableStateOf(Session()) }
    var event by remember { mutableStateOf(Event()) }
    var tasks by remember { mutableStateOf<List<Task>>(emptyList()) }
    var crew by remember { mutableStateOf<List<EventMember>>(emptyList()) }
    var message by remember { mutableStateOf<String?>(null) }

    var title by remember { mutableStateOf("") }
    var minutesBefore by remember { mutableStateOf("") }
    var selectedCrew by remember { mutableStateOf<EventMember?>(null) }

    fun showError(exception: Exception) {
        message = exception.message ?: "Something went wrong."
    }

    fun loadTasks() {
        taskViewModel.getTasksForSession(
            session.eventId, sessionId,
            onSuccess = { tasks = it.sortedBy { task -> task.offsetMinutes } },
            onFailure = { showError(it) }
        )
    }

    fun addTask() {
        val member = selectedCrew
        val minutes = minutesBefore.trim().toIntOrNull()
        val start = TimeUtils.toMinutes(session.startTime)

        if (start == null || event.id.isBlank()) {
            message = "Still loading."
            return
        }

        if (title.isBlank() || minutes == null || member == null) {
            message = "Enter a title, the minutes and pick a crew member."
            return
        }

        if (start - minutes < 0 || start - minutes >= 24 * 60) {
            message = "The task must be on the event day."
            return
        }

        val task = Task(
            id = UUID.randomUUID().toString(),
            eventId = session.eventId,
            eventName = event.name,
            eventDate = event.date,
            sessionId = sessionId,
            crewId = member.userId,
            crewName = member.name,
            title = title.trim(),
            offsetMinutes = -minutes
        )

        taskViewModel.createTask(
            task,
            onSuccess = {
                title = ""
                minutesBefore = ""
                message = "Task added."
                loadTasks()
            },
            onFailure = { showError(it) }
        )
    }

    LaunchedEffect(sessionId) {
        sessionViewModel.getSessionById(
            sessionId,
            onSuccess = { loaded ->
                session = loaded
                loadTasks()
                eventViewModel.getEventById(
                    loaded.eventId,
                    onSuccess = { event = it },
                    onFailure = { showError(it) }
                )
            },
            onFailure = { showError(it) }
        )

    }

    if (canEdit && session.eventId.isNotEmpty()) {
        DisposableEffect(session.eventId) {
            val listener = members.listenRoster(session.eventId, false, { roster ->
                crew = roster.filter { it.role == UserRole.CREW || it.role == UserRole.ORGANIZER }
                selectedCrew = crew.find { it.userId == selectedCrew?.userId }
            }, ::showError)
            onDispose { listener.remove() }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(session.title, style = MaterialTheme.typography.headlineMedium)
        Text("Starts ${session.startTime}", color = MaterialTheme.colorScheme.onSurfaceVariant)

        val done = tasks.count { it.done }
        val progress by animateFloatAsState(if (tasks.isEmpty()) 0f else done.toFloat() / tasks.size, label = "progress")
        LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth())
        Text("$done of ${tasks.size} done", style = MaterialTheme.typography.labelLarge)

        if (message != null) {
            Text(message ?: "")
        }

        tasks.forEach { task ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        TimeUtils.addMinutes(session.startTime, task.offsetMinutes.toLong()),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                        Text(task.title, style = MaterialTheme.typography.titleMedium)
                        Text(task.crewName, style = MaterialTheme.typography.bodySmall)
                    }
                    if (task.done) {
                        StatusChip("Done", Icons.Outlined.CheckCircle, MaterialTheme.colorScheme.primary)
                    }
                    if (canEdit) {
                        OverflowMenu(listOf("Delete task" to {
                            taskViewModel.deleteTask(
                                task.id,
                                onSuccess = { loadTasks() },
                                onFailure = { showError(it) }
                            )
                        }))
                    }
                }
            }
        }

        if (canEdit) {
            Card(
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Add a task", style = MaterialTheme.typography.titleLarge)

                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Task") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    ChoiceMenu(
                        if (minutesBefore.isBlank()) "When" else "$minutesBefore min before start",
                        listOf(5, 10, 15, 20, 30, 45, 60, 90),
                        { "$it min before start" },
                        { minutesBefore = it.toString() }
                    )

                    if (crew.isEmpty()) {
                        Text("No crew members have joined yet.")
                    } else {
                        ChoiceMenu(
                            selectedCrew?.name ?: "Give it to",
                            crew,
                            { it.name },
                            { selectedCrew = it }
                        )
                    }

                    PrimaryButton("Add task", { addTask() })
                }
            }
        }
    }
}
