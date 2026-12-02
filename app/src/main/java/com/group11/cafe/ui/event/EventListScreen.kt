package com.group11.cafe.ui.event

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.group11.cafe.data.model.Event
import com.group11.cafe.ui.components.EventCover

@Composable
fun EventListScreen(events: List<Event>, onEventClick: (Event) -> Unit, modifier: Modifier = Modifier) {
    LazyColumn(modifier, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        items(events, key = { it.id }) { event ->
            OutlinedCard(onClick = { onEventClick(event) }, shape = MaterialTheme.shapes.large) {
                EventCover(event)
                if (event.description.isNotBlank()) Text(event.description, Modifier.padding(16.dp),
                    maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}
