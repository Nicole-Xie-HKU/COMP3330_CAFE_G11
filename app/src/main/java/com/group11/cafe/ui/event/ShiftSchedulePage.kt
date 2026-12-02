package com.group11.cafe.ui.event

import androidx.compose.material3.Switch

import com.group11.cafe.utils.TimeUtils

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.automirrored.outlined.Undo
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.foundation.horizontalScroll
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material3.Card
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import com.group11.cafe.ui.components.RollingText
import com.group11.cafe.utils.ShiftAmount
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextDecoration
import com.group11.cafe.ui.components.EarlyColor
import com.group11.cafe.ui.components.LateColor
import com.group11.cafe.ui.components.PrimaryButton
import com.group11.cafe.ui.components.SectionTitle
import com.group11.cafe.ui.components.StatusChip
import com.group11.cafe.utils.Feedback

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.group11.cafe.data.model.Session
import com.group11.cafe.utils.ShiftUtils
import com.group11.cafe.viewmodel.SessionViewModel

@Composable
fun ShiftSchedulePage(
    sessionId: String
) {
    val sessionViewModel: SessionViewModel = viewModel()
    var sessions by remember { mutableStateOf<List<Session>>(emptyList()) }
    var startingSession by remember { mutableStateOf<Session?>(null) }
    var moveFixed by remember { mutableStateOf(false) }
    var minutes by remember { mutableIntStateOf(0) }
    var scope by remember { mutableIntStateOf(0) }
    var oldSessions by remember { mutableStateOf<List<Session>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var message by remember { mutableStateOf<String?>(null) }

    fun showError(exception: Exception) {
        message = exception.message ?: "Something went wrong."
        isLoading = false
    }

    fun load() {
        isLoading = true
        sessionViewModel.getSessionById(
            sessionId,
            onSuccess = { session ->
                startingSession = session
                sessionViewModel.getAllSessionsForEvent(
                    session.eventId,
                    onSuccess = {
                        sessions = it
                        isLoading = false
                    },
                    onFailure = { showError(it) }
                )
            },
            onFailure = { showError(it) }
        )
    }

    fun save(changed: List<Session>, text: String, undo: List<Session>) {
        isLoading = true
        sessionViewModel.updateSessions(
            changed,
            onSuccess = {
                message = text
                oldSessions = undo
                minutes = 0
                load()
            },
            onFailure = { showError(it) }
        )
    }

    LaunchedEffect(sessionId) {
        load()
    }

    val context = LocalContext.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        val start = startingSession
        if (isLoading) {
            CircularProgressIndicator()
        } else if (start != null) {
            val wholeDay = scope == 1
            val first = if (wholeDay) ShiftAmount.earliest(sessions) ?: start else start
            Text(
                if (wholeDay) "Whole day" else "From ${start.title} onwards",
                style = MaterialTheme.typography.titleLarge
            )
            Text(
                "Pick how far to move the sessions. Fixed sessions stay put.",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            val scopes = listOf("From ${start.title}", "Whole day")
            SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                scopes.forEachIndexed { index, label ->
                    SegmentedButton(
                        selected = scope == index,
                        onClick = { scope = index },
                        shape = SegmentedButtonDefaults.itemShape(index, scopes.size)
                    ) {
                        Text(label, maxLines = 1)
                    }
                }
            }

            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilledTonalIconButton(onClick = {
                    minutes = ShiftAmount.clamp(minutes - 5)
                    message = null
                }) {
                    Icon(Icons.Outlined.Remove, "Minus 5 minutes")
                }
                RollingText(
                    ShiftAmount.label(minutes),
                    MaterialTheme.typography.displaySmall,
                    if (minutes > 0) LateColor else if (minutes < 0) EarlyColor else MaterialTheme.colorScheme.onSurface
                )
                FilledTonalIconButton(onClick = {
                    minutes = ShiftAmount.clamp(minutes + 5)
                    message = null
                }) {
                    Icon(Icons.Outlined.Add, "Plus 5 minutes")
                }
            }
            Row(
                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(-15, 10, 15, 30, 60).forEach { value ->
                    FilterChip(
                        selected = minutes == value,
                        onClick = {
                            minutes = value
                            message = null
                        },
                        label = { Text(ShiftAmount.label(value)) }
                    )
                }
            }

            if (sessions.any { it.fixedTime }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Also move fixed sessions", style = MaterialTheme.typography.titleMedium)
                        Text("For when a fixed slot has to slip too", style = MaterialTheme.typography.bodySmall)
                    }
                    Switch(checked = moveFixed, onCheckedChange = { moveFixed = it })
                }
            }

            AnimatedContent(Pair(minutes, moveFixed), label = "preview") { (amount, fixedToo) ->
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (amount != 0) {
                        val pool = if (fixedToo) sessions.map { it.copy(fixedTime = false) } else sessions
                        val before = ShiftUtils.sessionsToMove(pool, first)
                        val after = ShiftUtils.move(before, amount)
                        val staying = ShiftUtils.fixedSessionsStaying(pool, first)
                        if (before.isEmpty()) {
                            InfoCard(Icons.Outlined.Lock, "Nothing to move. These sessions are fixed.", false)
                        } else if (ShiftUtils.passesMidnight(before, amount)) {
                            InfoCard(Icons.Outlined.Warning, "A session would pass midnight.", true)
                        } else {
                            val clashes = ShiftUtils.clashes(pool, after)
                            SectionTitle("Preview")
                            after.forEach { moved ->
                                val old = before.find { it.id == moved.id }
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                                ) {
                                    Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Text(moved.title, modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                                        Text(
                                            TimeUtils.clock(old?.startTime ?: ""),
                                            textDecoration = TextDecoration.LineThrough,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Icon(Icons.AutoMirrored.Outlined.ArrowForward, null, Modifier.padding(horizontal = 6.dp).size(16.dp))
                                        Text(
                                            TimeUtils.clock(moved.startTime),
                                            style = MaterialTheme.typography.titleMedium,
                                            color = if (amount > 0) LateColor else EarlyColor
                                        )
                                    }
                                }
                            }
                            staying.forEach {
                                StatusChip("${it.title} stays at ${TimeUtils.clock(it.startTime)}", Icons.Outlined.Lock, MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            clashes.forEach {
                                InfoCard(Icons.Outlined.Warning, "Overlaps with $it.", true)
                            }
                            if (clashes.isNotEmpty()) {
                                val safe = ShiftAmount.largestSafe(pool, first, amount)
                                if (safe != 0) {
                                    FilledTonalButton(onClick = { minutes = safe }, modifier = Modifier.fillMaxWidth()) {
                                        Text("Use the largest safe move: ${ShiftAmount.label(safe)}")
                                    }
                                } else {
                                    Text(
                                        "No safe move in this direction. Turn on \"Also move fixed sessions\" or pick a later session.",
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            if (clashes.isEmpty()) {
                                PrimaryButton("Move ${after.size} " + (if (after.size == 1) "session" else "sessions") + " by ${ShiftAmount.label(amount)}", {
                                    Feedback.success(context)
                                    fun keepFlags(list: List<Session>) = list.map { moved ->
                                        moved.copy(fixedTime = sessions.find { it.id == moved.id }?.fixedTime ?: moved.fixedTime)
                                    }
                                    save(keepFlags(after), "Schedule moved.", keepFlags(before))
                                })
                            }
                        }
                    }
                }
            }

            if (oldSessions.isNotEmpty()) {
                FilledTonalButton(
                    onClick = {
                        save(oldSessions, "Shift undone.", emptyList())
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.AutoMirrored.Outlined.Undo, null)
                    Text("Undo last shift", modifier = Modifier.padding(start = 8.dp))
                }
            }
        }

        AnimatedVisibility(message != null, enter = fadeIn() + scaleIn(spring(dampingRatio = 0.5f), initialScale = 0.8f)) {
            InfoCard(Icons.Outlined.CheckCircle, message ?: "", false)
        }
    }
}

@Composable
private fun InfoCard(icon: ImageVector, text: String, error: Boolean) {
    val container = if (error) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.primaryContainer
    val content = if (error) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onPrimaryContainer
    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = container)) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = content)
            Text(text, color = content, modifier = Modifier.padding(start = 10.dp))
        }
    }
}
