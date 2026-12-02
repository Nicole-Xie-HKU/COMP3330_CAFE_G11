package com.group11.cafe.ui.dashboard

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.group11.cafe.ui.components.ActionTile
import com.group11.cafe.ui.components.DashboardHeader
import com.group11.cafe.ui.components.PressableCard
import com.group11.cafe.ui.components.SectionTitle
import com.group11.cafe.ui.components.enterUp

@Composable
fun OrganizerDashboard(
    onCreateEventClick: () -> Unit,
    onViewEventsClick: () -> Unit,
    onManageTasksClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        DashboardHeader(fallbackRole = "Organizer")

        Spacer(Modifier.height(8.dp))

        PressableCard(
            onClick = onCreateEventClick,
            modifier = Modifier.fillMaxWidth().enterUp(0),
            color = MaterialTheme.colorScheme.primary,
            border = null
        ) {
            Row(Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.Add, null, tint = MaterialTheme.colorScheme.onPrimary)
                Column(Modifier.weight(1f).padding(horizontal = 14.dp)) {
                    Text("New event", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onPrimary)
                    Text("Start a live timeline", color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f))
                }
                Icon(Icons.AutoMirrored.Outlined.ArrowForward, null, tint = MaterialTheme.colorScheme.onPrimary)
            }
        }

        SectionTitle("Run your events")
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ActionTile("My events", Icons.Outlined.CalendarMonth, onViewEventsClick, Modifier.weight(1f).enterUp(1))
            ActionTile("Manage tasks", Icons.Outlined.Checklist, onManageTasksClick, Modifier.weight(1f).enterUp(2))
        }
    }
}
