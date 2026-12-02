package com.group11.cafe.ui.event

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
            Text(session.title, style = MaterialTheme.typography.headlineMedium)
            Text("${session.startTime} – ${session.endTime}", style = MaterialTheme.typography.headlineSmall)
            Text(session.location)
            if (session.fixedTime) Text("Fixed time")
        } }
        PrimaryButton("Scan check-ins", onScanClick)
        if (canEdit) FilledTonalButton(onShiftClick, modifier = Modifier.fillMaxWidth()) { Text("Running late or early?") }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ActionTile("Attendance", Icons.Outlined.People, onAttendanceClick, Modifier.weight(1f))
            ActionTile("Tasks", Icons.Outlined.Checklist, onTasksClick, Modifier.weight(1f))
        }
        if (canEdit) {
            TextButton(onEditClick) { Text("Edit session") }
            TextButton({ deleting = true }) { Text("Delete session", color = MaterialTheme.colorScheme.error) }
        }
    }
    if (deleting) ConfirmAction("Delete this session?", "The session will leave the schedule. Its tasks and attendance records remain stored.", "Delete",
        { deleting = false }, { deleting = false; onDeleteClick() })
}
