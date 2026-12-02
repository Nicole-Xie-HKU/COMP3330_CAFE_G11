package com.group11.cafe.ui.help

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.firebase.auth.FirebaseAuth
import com.group11.cafe.data.model.HelpRequest
import com.group11.cafe.utils.GuestUtils
import com.group11.cafe.viewmodel.DashboardViewModel
import com.group11.cafe.viewmodel.HelpViewModel
import java.util.UUID

@Composable
fun AskHelpPage(
    eventId: String
) {
    val helpViewModel: HelpViewModel = viewModel()
    val dashboardViewModel: DashboardViewModel = viewModel()
    val requesterId = FirebaseAuth.getInstance().currentUser?.uid.orEmpty()

    var name by remember { mutableStateOf("Guest") }
    var place by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var requests by remember { mutableStateOf<List<HelpRequest>>(emptyList()) }
    var message by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        if (!GuestUtils.isGuest()) {
            dashboardViewModel.loadCurrentUser(
                onSuccess = { name = it.name },
                onFailure = { message = it.message }
            )
        }
    }

    DisposableEffect(eventId) {
        val listener = helpViewModel.listen(
            eventId,
            onChange = {
                requests = it
                    .filter { request -> request.requesterId == requesterId }
                    .sortedByDescending { request -> request.createdAt }
            },
            onFailure = { message = it.message }
        )

        onDispose {
            listener.remove()
        }
    }

    fun send() {
        if (place.isBlank()) {
            message = "Enter where you are."
            return
        }

        helpViewModel.send(
            HelpRequest(
                id = UUID.randomUUID().toString(),
                eventId = eventId,
                requesterId = requesterId,
                requesterName = name,
                place = place.trim(),
                note = note.trim(),
                createdAt = System.currentTimeMillis()
            ),
            onSuccess = {
                note = ""
                message = "Help is on the way."
            },
            onFailure = { message = it.message ?: "Could not send." }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)
        ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Crew will come to you", style = MaterialTheme.typography.titleLarge)
                OutlinedTextField(
                    value = place,
                    onValueChange = { place = it },
                    label = { Text("Where are you?") },
                    leadingIcon = { Icon(Icons.Outlined.Place, null) },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("What do you need?") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                Button(onClick = { send() }, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Outlined.PanTool, null)
                    Text("Send", modifier = Modifier.padding(start = 8.dp))
                }
            }
        }
        if (message != null) {
            Text(message ?: "", color = MaterialTheme.colorScheme.primary)
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(requests, key = { it.id }) { request ->
                Card(
                    modifier = Modifier.fillMaxWidth().animateItem(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(request.place, style = MaterialTheme.typography.titleMedium)
                        Text(request.note)
                        HelpStatus(request)
                    }
                }
            }
        }
    }
}

@Composable
private fun HelpStatus(request: com.group11.cafe.data.model.HelpRequest) {
    when (request.status) {
        "open" -> StatusChip("Waiting for crew", Icons.Outlined.PanTool, MaterialTheme.colorScheme.tertiary)
        "claimed" -> StatusChip("${request.crewName} is coming", Icons.Outlined.DirectionsRun, LateColor)
        else -> StatusChip("Done", Icons.Outlined.CheckCircle, MaterialTheme.colorScheme.primary)
    }
}
