package com.group11.cafe.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun EventActions(onShare: () -> Unit, onCalendar: () -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        FilledTonalButton(onClick = onShare, modifier = Modifier.weight(1f)) {
            Icon(Icons.Outlined.Share, null)
            Text("Share", modifier = Modifier.padding(start = 8.dp))
        }
        FilledTonalButton(onClick = onCalendar, modifier = Modifier.weight(1f)) {
            Icon(Icons.Outlined.EventAvailable, null)
            Text("Add to calendar", modifier = Modifier.padding(start = 8.dp), maxLines = 1)
        }
    }
}

@Composable
fun HostLine(name: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        AvatarInitial(name, 28.dp)
        Text(
            "Hosted by $name",
            modifier = Modifier.padding(start = 8.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
