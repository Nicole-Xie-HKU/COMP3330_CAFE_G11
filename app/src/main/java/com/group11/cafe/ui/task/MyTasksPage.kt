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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import com.group11.cafe.data.repository.TaskRepository
import com.group11.cafe.data.model.EventMember
import com.group11.cafe.data.model.UserRole

@Composable
fun MyTasksPage(memberships: List<EventMember>?) {
    val taskViewModel: TaskViewModel = viewModel()
    val sessionViewModel: SessionViewModel = viewModel()
    val repository = remember { TaskRepository() }
    val crewId = FirebaseAuth.getInstance().currentUser?.uid.orEmpty()

    var tasks by remember { mutableStateOf<List<Task>>(emptyList()) }
    var sessions by remember { mutableStateOf<List<Session>>(emptyList()) }
    val staffEvents = memberships.orEmpty().filter { UserRole.canWork(it.role) }.map { it.eventId }
    var loading by remember(staffEvents) { mutableStateOf(staffEvents.toSet()) }
    val isLoading = memberships == null || loading.isNotEmpty()
    var alert by remember { mutableStateOf<String?>(null) }
    val context = LocalContext.current
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val now = currentTime()

    fun timeOf(task: Task): String {
        val session = sessions.find { it.id == task.sessionId } ?: return ""
        return TimeUtils.addMinutes(session.startTime, task.offsetMinutes.toLong())
    }

    var ticked by remember { mutableStateOf<Map<String, Boolean>>(emptyMap()) }

    fun setDone(task: Task, done: Boolean) {
        ticked = ticked + (task.id to done)
        taskViewModel.setDone(
            task.id,
            done,
            onSuccess = {},
            onFailure = {
                ticked = ticked - task.id
                errorMessage = it.message
            }
        )
    }

    DisposableEffect(staffEvents, crewId) {
        tasks = tasks.filter { it.eventId in staffEvents }
        val listeners = staffEvents.map { id ->
            repository.listenAssigned(id, crewId, { changed ->
                tasks = tasks.filter { it.eventId != id } + changed
                loading = loading - id
            }, {
                tasks = tasks.filter { it.eventId != id }
                loading = loading - id
                errorMessage = it.message
            })
        }
        onDispose { listeners.forEach { it.remove() } }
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
            val doneCount = sortedTasks.count { ticked[it.id] ?: it.done }

            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 16.dp)) {
                ProgressRing(doneCount, sortedTasks.size)
                Column(Modifier.padding(start = 16.dp)) {
                    Text("My tasks", style = MaterialTheme.typography.headlineMedium)
                    Text("$doneCount of ${sortedTasks.size} done", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(sortedTasks, key = { it.id }) { task ->
                    val isDone = ticked[task.id] ?: task.done
                    LaunchedEffect(task.done) {
                        if (ticked[task.id] == task.done) ticked = ticked - task.id
                    }
                    val session = sessions.find { it.id == task.sessionId }
                    val haptics = LocalHapticFeedback.current
                    val textColor by animateColorAsState(
                        if (isDone) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                        label = "done"
                    )

                    PressableCard(
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            setDone(task, !isDone)
                        },
                        modifier = Modifier.fillMaxWidth().animateItem()
                    ) {
                        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Crossfade(isDone, label = "tick") { done ->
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
                                    textDecoration = if (isDone) TextDecoration.LineThrough else null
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
                                if (!isDone) {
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
