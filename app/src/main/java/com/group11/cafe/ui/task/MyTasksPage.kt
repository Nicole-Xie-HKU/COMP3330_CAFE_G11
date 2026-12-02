package com.group11.cafe.ui.task

import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.Warning
import com.group11.cafe.ui.components.StatusChip
import androidx.compose.material3.Icon
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.style.TextDecoration
import com.group11.cafe.ui.components.EmptyState
import com.group11.cafe.ui.components.PressableCard
import com.group11.cafe.ui.components.ProgressRing
import com.group11.cafe.ui.components.RollingText

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.firebase.auth.FirebaseAuth
import com.group11.cafe.data.model.Session
import com.group11.cafe.data.model.Task
import com.group11.cafe.reminder.TaskReminder
import com.group11.cafe.ui.components.currentTime
import com.group11.cafe.utils.Feedback
import com.group11.cafe.utils.TimeUtils
import com.group11.cafe.viewmodel.SessionViewModel
import com.group11.cafe.viewmodel.TaskViewModel
import com.group11.cafe.viewmodel.OrganizationViewModel
import com.group11.cafe.data.model.OrganizationMember

@Composable
fun MyTasksPage() {
    val taskViewModel: TaskViewModel = viewModel()
    val sessionViewModel: SessionViewModel = viewModel()
    val organizationViewModel: OrganizationViewModel = viewModel()
    val crewId = FirebaseAuth.getInstance().currentUser?.uid.orEmpty()

    var tasks by remember { mutableStateOf<List<Task>>(emptyList()) }
    var sessions by remember { mutableStateOf<List<Session>>(emptyList()) }
    var organizerIds by remember { mutableStateOf<List<String>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var alert by remember { mutableStateOf<String?>(null) }
    val context = LocalContext.current
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val now = currentTime()

    fun loadTasks() {

        if (organizerIds.isEmpty()) {
            tasks = emptyList()
            isLoading = false
            return
        }

        taskViewModel.getTasksForOrganizers(
            organizerIds,

            onSuccess = { loaded ->

                tasks = loaded

                isLoading = false
            },

            onFailure = {

                errorMessage =
                    it.message ?: "Could not load tasks."

                isLoading = false
            }
        )
    }

    fun timeOf(task: Task): String {
        val session = sessions.find { it.id == task.sessionId } ?: return ""
        return TimeUtils.addMinutes(session.startTime, task.offsetMinutes.toLong())
    }

    fun setDone(task: Task, done: Boolean) {
        taskViewModel.setDone(
            task.id,
            done,
            onSuccess = {
                tasks = tasks.map {
                    if (it.id == task.id) it.copy(done = done) else it
                }
            },
            onFailure = { errorMessage = it.message }
        )
    }

    LaunchedEffect(crewId) {

        organizationViewModel.getMembershipsForCrew(

            crewId,

            onSuccess = {

                organizerIds =
                    it.map { member ->
                        member.organizerId
                    }

                loadTasks()
            },

            onFailure = {

                errorMessage =
                    it.message ?: "Could not load team memberships."

                isLoading = false
            }
        )
    }

    LaunchedEffect(tasks, sessions) {
        tasks.forEach { task ->
            val time = TimeUtils.toMillis(task.eventDate, timeOf(task))
            if (time != null) {
                TaskReminder.set(context, task, time)
            }
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) {}

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= 33) {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    val eventIds = tasks.map { it.eventId }.distinct()

    DisposableEffect(eventIds) {
        val listeners = eventIds.map { eventId ->
            sessionViewModel.listenToSessions(
                eventId,
                onChange = { changed ->
                    val moved = changed.any { new ->
                        val old = sessions.find { it.id == new.id }
                        old != null && old.startTime != new.startTime &&
                            tasks.any { it.sessionId == new.id }
                    }
                    if (moved) {
                        alert = "The schedule changed. Check your task times."
                        Feedback.success(context)
                    }
                    sessions = sessions.filter { it.eventId != eventId } + changed
                },
                onFailure = { errorMessage = it.message }
            )
        }

        onDispose {
            listeners.forEach { it.remove() }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {
        if (alert != null) {
            Text(
                text = alert ?: "",
                color = MaterialTheme.colorScheme.error
            )
        }

        if (errorMessage != null) {
            Text(
                text = errorMessage ?: "",
                color = MaterialTheme.colorScheme.error
            )
        }

        if (isLoading) {
            CircularProgressIndicator()
        } else if (tasks.isEmpty()) {
            EmptyState(Icons.Outlined.Checklist, "You have no tasks yet.", "Tasks the organizer gives you appear here.")
        } else {
            val sortedTasks = tasks
                .filter { task -> sessions.any { it.id == task.sessionId } }
                .sortedBy { TimeUtils.toMillis(it.eventDate, timeOf(it)) }
            val doneCount = sortedTasks.count { it.done }

            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 16.dp)) {
                ProgressRing(doneCount, sortedTasks.size)
                Column(Modifier.padding(start = 16.dp)) {
                    Text("My tasks", style = MaterialTheme.typography.headlineMedium)
                    Text("$doneCount of ${sortedTasks.size} done", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(sortedTasks, key = { it.id }) { task ->
                    val session = sessions.find { it.id == task.sessionId }
                    val haptics = LocalHapticFeedback.current
                    val textColor by animateColorAsState(
                        if (task.done) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                        label = "done"
                    )

                    PressableCard(
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            setDone(task, !task.done)
                        },
                        modifier = Modifier.fillMaxWidth().animateItem()
                    ) {
                        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Crossfade(task.done, label = "tick") { done ->
                                Icon(
                                    if (done) Icons.Filled.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                                    contentDescription = if (done) "Done" else "Not done",
                                    tint = if (done) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                    modifier = Modifier.size(28.dp)
                                )
                            }

                            Column(modifier = Modifier.weight(1f).padding(horizontal = 12.dp)) {
                                Text(
                                    task.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = textColor,
                                    textDecoration = if (task.done) TextDecoration.LineThrough else null
                                )
                                if (session != null) {
                                    Text(
                                        "${session.title} at ${session.location}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    "${task.eventName} ${task.eventDate}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (!task.done) {
                                    val due = TimeUtils.toMillis(task.eventDate, timeOf(task))
                                    if (due != null && due < now) {
                                        StatusChip("Overdue", Icons.Outlined.Warning, MaterialTheme.colorScheme.error)
                                    } else {
                                        Text(
                                            TimeUtils.timeLeft(task.eventDate, timeOf(task), now),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.secondary
                                        )
                                    }
                                }
                            }

                            RollingText(timeOf(task), MaterialTheme.typography.titleMedium, MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }
    }
}
