package com.group11.cafe.ui.dashboard

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material.icons.outlined.Update
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.group11.cafe.ui.components.ActionTile
import com.group11.cafe.ui.components.DashboardHeader
import com.group11.cafe.ui.components.SectionTitle
import com.group11.cafe.ui.components.enterUp

@Composable
fun CrewDashboard(
    onTasksClick: () -> Unit,
    onEventsClick: () -> Unit,
    onAssignedTasksClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        DashboardHeader(fallbackRole = "Crew")

        SectionTitle("Today on shift")
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ActionTile("Assigned tasks", Icons.Outlined.Checklist, onAssignedTasksClick, Modifier.weight(1f).enterUp(0))
            ActionTile("Events and check-ins", Icons.Outlined.QrCodeScanner, onEventsClick, Modifier.weight(1f).enterUp(1))
        }

        Card(
            modifier = Modifier.fillMaxWidth().enterUp(2),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
        ) {
            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.Update, null, tint = MaterialTheme.colorScheme.onSecondaryContainer)
                Text(
                    "When the organizer shifts the schedule, your task times move with it.",
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(start = 12.dp)
                )
            }
        }
    }
}
