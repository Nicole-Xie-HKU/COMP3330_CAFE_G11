package com.group11.cafe.ui.event

import com.group11.cafe.utils.TimeUtils

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.TrendingDown
import androidx.compose.material.icons.automirrored.outlined.TrendingUp
import androidx.compose.material.icons.outlined.Directions
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Icon
import androidx.compose.ui.Alignment
import com.group11.cafe.ui.components.ActionTile
import com.group11.cafe.ui.components.EarlyColor
import com.group11.cafe.ui.components.LateColor
import com.group11.cafe.ui.components.RollingText
import com.group11.cafe.ui.components.StatusChip

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.group11.cafe.data.model.Session
import com.group11.cafe.utils.SessionIntents
import com.group11.cafe.viewmodel.EventViewModel
import com.group11.cafe.viewmodel.SessionViewModel

@Composable
fun ParticipantSessionPage(
    sessionId: String
) {
    val sessionViewModel: SessionViewModel = viewModel()
    val eventViewModel: EventViewModel = viewModel()
    val context = LocalContext.current
    var session by remember { mutableStateOf<Session?>(null) }
    var eventDate by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    DisposableEffect(sessionId) {
        var fetchedEventId: String? = null
        val listener = sessionViewModel.listenToSession(
            sessionId,
            onChange = { updated ->
                session = updated
                if (updated == null) {
                    errorMessage = "Session not found."
                } else {
                    errorMessage = null
                    if (fetchedEventId != updated.eventId) {
                        eventDate = ""
                        fetchedEventId = updated.eventId
                        eventViewModel.getEventById(
                            updated.eventId,
                            onSuccess = { eventDate = it.date },
                            onFailure = { fetchedEventId = null }
                        )
                    }
                }
            },
            onFailure = {
                errorMessage = it.message ?: "Could not load the session."
            }
        )

        onDispose {
            listener.remove()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        val current = session

        if (errorMessage != null) {
            Text(
                text = errorMessage ?: "",
                color = MaterialTheme.colorScheme.error
            )
        } else if (current == null) {
            CircularProgressIndicator()
        } else {
            Text(
                text = current.title,
                style = MaterialTheme.typography.headlineMedium
            )

            Spacer(modifier = Modifier.height(16.dp))

            RollingText(
                "${TimeUtils.clock(current.startTime)} – ${TimeUtils.clock(current.endTime)}",
                MaterialTheme.typography.headlineSmall,
                MaterialTheme.colorScheme.primary
            )
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 8.dp)) {
                Icon(Icons.Outlined.Place, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(current.location, modifier = Modifier.padding(start = 6.dp))
            }
            if (current.movedMinutes > 0) {
                StatusChip("Moved ${current.movedMinutes} min later", Icons.AutoMirrored.Outlined.TrendingUp, LateColor)
            } else if (current.movedMinutes < 0) {
                StatusChip("Moved ${-current.movedMinutes} min earlier", Icons.AutoMirrored.Outlined.TrendingDown, EarlyColor)
            }

            Spacer(modifier = Modifier.height(24.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ActionTile("Directions", Icons.Outlined.Directions, { SessionIntents.openDirections(context, current) }, Modifier.weight(1f))
                ActionTile("Calendar", Icons.Outlined.EventAvailable, {
                    if (eventDate.isNotBlank()) SessionIntents.addToCalendar(context, current, eventDate)
                }, Modifier.weight(1f))
                ActionTile("Share", Icons.Outlined.Share, { SessionIntents.share(context, current) }, Modifier.weight(1f))
            }
        }
    }
}
