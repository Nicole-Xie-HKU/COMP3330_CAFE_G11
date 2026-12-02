package com.group11.cafe.ui.event

import com.group11.cafe.utils.TimeUtils

import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.ui.Alignment
import com.group11.cafe.ui.components.OverflowMenu
import com.group11.cafe.ui.components.PressableCard
import com.group11.cafe.ui.components.RollingText
import com.group11.cafe.ui.components.StatusChip

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import com.group11.cafe.ui.components.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.group11.cafe.data.model.Session

@Composable
fun SessionDetailsScreen(
    session: Session,
    canEdit: Boolean,
    onScanClick: () -> Unit,
    onAttendanceClick: () -> Unit,
    onTasksClick: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onShiftClick: () -> Unit
) {

    var deleting by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)) {
        OutlinedCard(Modifier.fillMaxWidth()) { Column(Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                Text(session.title, style = MaterialTheme.typography.headlineMedium, modifier = Modifier.weight(1f))
                if (canEdit) OverflowMenu(listOf("Edit session" to onEditClick, "Delete session" to { deleting = true }))
            }
            RollingText("${TimeUtils.clock(session.startTime)} – ${TimeUtils.clock(session.endTime)}", MaterialTheme.typography.headlineSmall, MaterialTheme.colorScheme.primary)
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 6.dp)) {
                Icon(Icons.Outlined.Place, null, Modifier.size(18.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(session.location, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(start = 4.dp))
            }
            if (session.fixedTime) StatusChip("Fixed time", Icons.Outlined.Lock, MaterialTheme.colorScheme.onSurfaceVariant)
        } }
        PrimaryButton("Scan check-ins", onScanClick)
        if (canEdit) {
            PressableCard(onShiftClick, Modifier.fillMaxWidth(), color = MaterialTheme.colorScheme.secondaryContainer, border = null) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Schedule, null, tint = MaterialTheme.colorScheme.onSecondaryContainer)
                    Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                        Text("Running late or early?", style = MaterialTheme.typography.titleMedium)
                        Text("Shift this and later sessions", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ActionTile("Attendance", Icons.Outlined.People, onAttendanceClick, Modifier.weight(1f))
            ActionTile("Tasks", Icons.Outlined.Checklist, onTasksClick, Modifier.weight(1f))
        }
    }
    if (deleting) ConfirmAction("Delete this session?", "The session will leave the schedule. Its tasks and attendance records remain stored.", "Delete",
        { deleting = false }, { deleting = false; onDeleteClick() })
}
