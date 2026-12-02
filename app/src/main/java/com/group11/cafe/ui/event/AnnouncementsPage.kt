package com.group11.cafe.ui.event

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material3.Icon
import androidx.compose.ui.Alignment
import com.group11.cafe.ui.components.EmptyState
import com.group11.cafe.ui.components.LateColor
import com.group11.cafe.ui.components.StatusChip

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.group11.cafe.data.model.Announcement
import com.group11.cafe.viewmodel.AnnouncementViewModel
import java.util.UUID

@Composable
fun AnnouncementsPage(
    eventId: String,
    canPost: Boolean
) {
    val announcementViewModel: AnnouncementViewModel = viewModel()
    var announcements by remember { mutableStateOf<List<Announcement>>(emptyList()) }
    var text by remember { mutableStateOf("") }
    var message by remember { mutableStateOf<String?>(null) }

    DisposableEffect(eventId) {
        val listener = announcementViewModel.listen(
            eventId,
            onChange = {
                announcements = it.sortedByDescending { item -> item.createdAt }
            },
            onFailure = { message = it.message }
        )

        onDispose {
            listener.remove()
        }
    }

    fun post() {
        if (text.isBlank()) {
            message = "Write a message first."
            return
        }

        announcementViewModel.post(
            Announcement(
                id = UUID.randomUUID().toString(),
                eventId = eventId,
                text = text.trim(),
                createdAt = System.currentTimeMillis()
            ),
            onSuccess = {
                text = ""
                message = "Posted."
            },
            onFailure = { message = it.message ?: "Could not post." }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {
        if (message != null) {
            Text(message ?: "", color = MaterialTheme.colorScheme.primary)
        }
        if (announcements.isEmpty()) {
            EmptyState(Icons.Outlined.Campaign, "No announcements yet.", "News from the organizer shows up here.")
        }
        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(announcements, key = { it.id }) { item ->
                Card(
                    modifier = Modifier.fillMaxWidth().animateItem(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(Modifier.padding(16.dp)) {
                        Icon(Icons.Outlined.Campaign, null, tint = MaterialTheme.colorScheme.secondary)
                        Text(
                            text = item.text,
                            modifier = Modifier.padding(start = 12.dp)
                        )
                    }
                }
            }
        }
        if (canPost) {
            Row(Modifier.padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    label = { Text("Message") },
                    shape = MaterialTheme.shapes.extraLarge,
                    modifier = Modifier.weight(1f)
                )
                FilledIconButton(onClick = { post() }, modifier = Modifier.padding(start = 8.dp)) {
                    Icon(Icons.AutoMirrored.Outlined.Send, "Post")
                }
            }
        }
    }
}
