package com.group11.cafe.ui.dashboard

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.UserProfileChangeRequest
import com.group11.cafe.data.model.Event
import com.group11.cafe.data.model.EventMember
import com.group11.cafe.data.repository.EventMemberRepository
import com.group11.cafe.data.repository.EventRepository
import com.group11.cafe.data.repository.UserRepository
import com.group11.cafe.ui.components.*
import com.group11.cafe.utils.ParticipantQrParser

@Composable
fun HomePage(memberships: List<EventMember>?, onEvent: (String) -> Unit, onCreate: () -> Unit) {
    val user = FirebaseAuth.getInstance().currentUser ?: return
    val members = remember { EventMemberRepository() }
    val events = remember { EventRepository() }
    var name by remember(user.uid) { mutableStateOf(user.displayName.orEmpty()) }
    var error by remember { mutableStateOf<String?>(null) }
    var joining by remember { mutableStateOf(false) }
    var waiting by remember { mutableStateOf(false) }
    var code by remember { mutableStateOf("") }
    var guestName by remember(user.uid) { mutableStateOf(name) }
    val needsName = user.isAnonymous && name.isBlank()

    LaunchedEffect(user.uid) {
        if (!user.isAnonymous) UserRepository().getCurrentUser({ name = it.name }, { error = it.message })
    }

    LazyColumn(contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { DashboardHeader(name.ifBlank { "Welcome" }) }
        item { ParticipantQrCard(ParticipantQrParser.pass(user.uid)) }
        if (!memberships.isNullOrEmpty()) item { CrewNowCard(user.uid, memberships) }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (!user.isAnonymous) FilledTonalButton(onCreate) { Text("New event") }
                OutlinedButton({ error = null; guestName = name; joining = true }) { Text("Join with code") }
            }
        }
        if (!joining && !needsName && error != null) item { Text(error.orEmpty(), color = MaterialTheme.colorScheme.error) }
        item { SectionTitle("Your events") }
        if (memberships == null) item { CircularProgressIndicator() }
        else if (memberships.isEmpty()) item { EmptyState(Icons.Outlined.Event, "You haven't joined an event yet.") }
        else items(memberships.sortedByDescending { it.joinedAt }, key = { it.eventId }) { member ->
            var event by remember { mutableStateOf<Event?>(null) }
            DisposableEffect(member.eventId) {
                // A removed member's card can get "permission denied" just before it disappears, so ignore errors here.
                val listener = events.listenToEvent(member.eventId, { event = it }, {})
                onDispose { listener.remove() }
            }
            event?.let { current ->
                PressableCard(onClick = { onEvent(current.id) }, modifier = Modifier.fillMaxWidth()) {
                    EventCover(current)
                    Box(Modifier.padding(12.dp)) { StatusChip(member.role, null, MaterialTheme.colorScheme.primary) }
                }
            }
        }
    }

    if (joining || needsName) {
        fun failed(e: Exception) { waiting = false; error = e.message }
        fun submit() {
            waiting = true
            error = null
            fun proceed() {
                if (needsName && !joining) { waiting = false; return }
                members.joinWithCode(code, if (user.isAnonymous) guestName else name, {
                    waiting = false
                    joining = false
                    code = ""
                    onEvent(it)
                }, ::failed)
            }
            if (user.isAnonymous && guestName.trim() != name) {
                val profile = UserProfileChangeRequest.Builder().setDisplayName(guestName.trim()).build()
                user.updateProfile(profile).addOnSuccessListener {
                    name = guestName.trim()
                    proceed()
                }.addOnFailureListener(::failed)
            } else proceed()
        }
        AlertDialog(
            onDismissRequest = { if (!waiting && !needsName) joining = false },
            title = { Text(if (joining) "Join with code" else "Your display name") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (joining) OutlinedTextField(code, { code = it }, singleLine = true, label = { Text("Event code") })
                    if (user.isAnonymous) OutlinedTextField(guestName, { guestName = it }, singleLine = true, label = { Text("Name") })
                    error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                }
            },
            confirmButton = {
                TextButton(::submit, enabled = !waiting && (!joining || code.isNotBlank()) &&
                    (if (user.isAnonymous) guestName else name).isNotBlank()) { Text(if (joining) "Join" else "Save") }
            },
            dismissButton = { if (joining) TextButton({ joining = false }, enabled = !waiting) { Text("Cancel") } }
        )
    }
}
