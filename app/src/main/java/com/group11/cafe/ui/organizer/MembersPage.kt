package com.group11.cafe.ui.organizer

import android.content.Intent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import com.google.firebase.auth.FirebaseAuth
import com.group11.cafe.data.model.EventMember
import com.group11.cafe.data.model.UserRole
import com.group11.cafe.data.repository.EventMemberRepository
import com.group11.cafe.data.repository.EventRepository
import com.group11.cafe.ui.components.*

@Composable
fun MembersPage(eventId: String) {
    val repository = remember { EventMemberRepository() }
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current
    val roles = listOf(UserRole.ORGANIZER, UserRole.CREW, UserRole.PARTICIPANT)
    var owner by remember { mutableStateOf("") }
    var roster by remember { mutableStateOf(emptyList<EventMember>()) }
    var codes by remember { mutableStateOf(emptyMap<String, String>()) }
    var error by remember { mutableStateOf<String?>(null) }
    var editing by remember { mutableStateOf<EventMember?>(null) }
    var removing by remember { mutableStateOf<EventMember?>(null) }
    fun failed(e: Exception) { error = e.message }

    DisposableEffect(eventId) {
        val event = EventRepository().listenToEvent(eventId, { owner = it?.organizerId.orEmpty() }, ::failed)
        val members = repository.listenRoster(eventId, false, { roster = it }, ::failed)
        val invites = repository.listenCodes(eventId, { codes = it }, ::failed)
        onDispose { event.remove(); members.remove(); invites.remove() }
    }

    LazyColumn(contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        error?.let { item { Text(it, color = MaterialTheme.colorScheme.error) } }
        for (role in roles.drop(1)) {
            item {
                val code = codes[role]
                SectionTitle("$role code")
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(code ?: "…", Modifier.weight(1f), style = MaterialTheme.typography.headlineSmall)
                    if (code != null) {
                        TextButton({ clipboard.setText(AnnotatedString(code)) }) { Text("Copy") }
                        TextButton({
                            val intent = Intent(Intent.ACTION_SEND).setType("text/plain")
                                .putExtra(Intent.EXTRA_TEXT, "Join my CAFE event as $role with code $code")
                            context.startActivity(Intent.createChooser(intent, "Share event code"))
                        }) { Text("Share") }
                    }
                }
            }
        }
        for (role in roles) {
            val group = roster.filter { it.role == role }.sortedBy { it.name }
            item { SectionTitle("$role (${group.size})") }
            items(group, key = { it.userId }) { member ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AvatarInitial(member.name)
                            Text(member.name, Modifier.weight(1f))
                            if (member.userId == owner) StatusChip("Owner", null, MaterialTheme.colorScheme.primary)
                        }
                        if (member.teamName.isNotBlank()) Text(member.teamName)
                        if (owner.isNotBlank() && member.userId != owner) {
                            ChoiceMenu(member.role, roles, { it }, { repository.updateRole(member, it, ::failed) })
                        }
                        Row {
                            if (owner.isNotEmpty() && (member.userId != owner || owner == FirebaseAuth.getInstance().currentUser?.uid)) {
                                TextButton({ editing = member }) { Text("Edit team") }
                            }
                            if (owner.isNotBlank() && member.userId != owner) {
                                TextButton({ removing = member }) { Text("Remove") }
                            }
                        }
                    }
                }
            }
        }
    }
    editing?.let { member ->
        var team by remember(member.userId) { mutableStateOf(member.teamName) }
        AlertDialog(onDismissRequest = { editing = null }, title = { Text("Team for ${member.name}") },
            text = { OutlinedTextField(team, { team = it }, singleLine = true, label = { Text("Team") }) },
            confirmButton = { TextButton({ repository.updateTeam(member, team, ::failed); editing = null }) { Text("Save") } },
            dismissButton = { TextButton({ editing = null }) { Text("Cancel") } })
    }
    removing?.let { member ->
        ConfirmAction("Remove ${member.name}?", "They will lose access to this event.", "Remove", { removing = null }) {
            repository.remove(member, {}, ::failed)
            removing = null
        }
    }
}
