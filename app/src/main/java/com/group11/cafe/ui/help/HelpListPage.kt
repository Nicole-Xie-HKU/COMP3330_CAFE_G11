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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.group11.cafe.data.model.HelpRequest
import com.group11.cafe.utils.Feedback
import com.group11.cafe.viewmodel.DashboardViewModel
import com.group11.cafe.viewmodel.HelpViewModel

@Composable
fun HelpListPage(
    eventId: String
) {
    val helpViewModel: HelpViewModel = viewModel()
    val dashboardViewModel: DashboardViewModel = viewModel()
    val context = LocalContext.current
    var requests by remember { mutableStateOf<List<HelpRequest>>(emptyList()) }
    var hasLoaded by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("Crew") }
    var message by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        dashboardViewModel.loadCurrentUser(
            onSuccess = { name = it.name },
            onFailure = { message = it.message }
        )
    }

    DisposableEffect(eventId) {
        val listener = helpViewModel.listen(
            eventId,
            onChange = { all ->
                val waiting = all.filter { it.status != "done" }

                val hasNew = waiting.any { new ->
                    requests.none { it.id == new.id }
                }

                if (hasLoaded && hasNew) {
                    Feedback.success(context)
                }

                hasLoaded = true
                requests = waiting.sortedBy { it.createdAt }
            },
            onFailure = { message = it.message }
        )

        onDispose {
            listener.remove()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {
        if (message != null) {
            Text(message ?: "", color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(bottom = 8.dp))
        }
        if (requests.isEmpty()) {
            EmptyState(Icons.Outlined.SentimentSatisfied, "Nobody needs help right now.", "New requests appear here with a beep.")
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(requests, key = { it.id }) { request ->
                Card(
                    modifier = Modifier.fillMaxWidth().animateItem(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.Place, null, Modifier.size(18.dp), tint = MaterialTheme.colorScheme.tertiary)
                            Text(
                                "${request.requesterName} at ${request.place}",
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.padding(start = 6.dp)
                            )
                        }
                        Text(request.note)
                        HelpStatus(request)
                        if (request.status == "open") {
                            Button(
                                onClick = {
                                    helpViewModel.claim(
                                        request.id,
                                        name,
                                        onSuccess = { claimed ->
                                            message = if (claimed) {
                                                "You claimed this request."
                                            } else {
                                                "Someone else already claimed it."
                                            }
                                        },
                                        onFailure = { message = it.message }
                                    )
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Outlined.DirectionsRun, null)
                                Text("I will go", modifier = Modifier.padding(start = 8.dp))
                            }
                        } else {
                            FilledTonalButton(
                                onClick = {
                                    helpViewModel.finish(
                                        request.id,
                                        onSuccess = { message = "Marked as done." },
                                        onFailure = { message = it.message }
                                    )
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Done")
                            }
                        }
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
