package com.group11.cafe.ui.event

import com.group11.cafe.ui.components.EventActions
import com.group11.cafe.ui.components.HostLine

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.PanTool
import androidx.compose.material.icons.outlined.ViewTimeline
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import com.group11.cafe.ui.components.ActionTile
import com.group11.cafe.ui.components.EventCover
import com.group11.cafe.ui.components.OverflowMenu

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.group11.cafe.data.model.Event
import com.group11.cafe.data.model.UserRole
import com.group11.cafe.ui.components.StatusChip
import androidx.compose.material.icons.outlined.Groups

@Composable
fun EventDetailsScreen(
    event: Event,
    role: String?,
    owner: Boolean,
    onShare: () -> Unit,
    onCalendar: () -> Unit,
    onJoin: () -> Unit,
    onLeave: () -> Unit,
    onMembers: () -> Unit,
    onAsk: () -> Unit,
    errorMessage: String? = null,
    onAnnouncementsClick: () -> Unit,
    onHelpClick: () -> Unit,
    onViewSessionsClick: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    var showDeleteDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box {
            EventCover(event)
            if (role == UserRole.ORGANIZER) {
                Box(Modifier.align(Alignment.TopEnd).padding(4.dp)) {
                    CompositionLocalProvider(LocalContentColor provides Color.White) {
                        OverflowMenu(buildList {
                            add("Edit" to onEditClick)
                            if (owner) add("Delete" to { showDeleteDialog = true })
                        })
                    }
                }
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            if (event.hostName.isNotBlank()) {
                Box(Modifier.weight(1f)) { HostLine(event.hostName) }
            } else {
                Spacer(Modifier.weight(1f))
            }
            if (role != null) StatusChip(role, null, MaterialTheme.colorScheme.primary)
        }
        EventActions(onShare, onCalendar)

        if (event.description.isNotBlank()) {
            var open by remember { mutableStateOf(false) }
            Text(
                event.description,
                maxLines = if (open) Int.MAX_VALUE else 3,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.animateContentSize().clickable { open = !open }
            )
        }

        if (role == null) {
            Button(onJoin) { Text("Join") }
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ActionTile("Schedule", Icons.Outlined.ViewTimeline, onViewSessionsClick, Modifier.weight(1f))
                ActionTile("Announcements", Icons.Outlined.Campaign, onAnnouncementsClick, Modifier.weight(1f))
            }
            if (role != UserRole.PARTICIPANT) {
                ActionTile("Help requests", Icons.Outlined.PanTool, onHelpClick, Modifier.fillMaxWidth())
            } else {
                ActionTile("Need help", Icons.Outlined.PanTool, onAsk, Modifier.fillMaxWidth())
            }
            if (role == UserRole.ORGANIZER) {
                ActionTile("Members & codes", Icons.Outlined.Groups, onMembers, Modifier.fillMaxWidth())
            }
            if (!owner) OutlinedButton(onLeave) { Text("Leave event") }
        }

        if (errorMessage != null) {
            Text(
                text = errorMessage,
                color = MaterialTheme.colorScheme.error
            )
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete this event?") },
            text = {
                Text(
                    "Sessions, tasks, announcements, help requests, and attendance for this event will be removed."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        onDeleteClick()
                    }
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
