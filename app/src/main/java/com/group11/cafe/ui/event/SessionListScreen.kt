package com.group11.cafe.ui.event

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.dp
import com.group11.cafe.data.model.Session
import com.group11.cafe.ui.components.NowDot
import com.group11.cafe.ui.components.currentTime
import com.group11.cafe.utils.TimeUtils

@Composable
fun SessionListScreen(sessions: List<Session>, eventDate: String, onSessionClick: (Session) -> Unit,
                      modifier: Modifier = Modifier) {
    val now = currentTime()
    val rows = sessions.sortedBy { TimeUtils.toMinutes(it.startTime) }
    val next = rows.firstOrNull { (TimeUtils.toMillis(eventDate, it.startTime) ?: 0) > now }
    val palette = MaterialTheme.colorScheme
    LazyColumn(modifier) {
        items(rows, key = { it.id }) { session ->
            val live = TimeUtils.isNow(eventDate, session.startTime, session.endTime, now)
            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
                Column(Modifier.width(56.dp).padding(top = 12.dp)) {
                    Text(session.startTime, style = MaterialTheme.typography.titleMedium)
                    Text(session.endTime, style = MaterialTheme.typography.bodySmall)
                }
                Canvas(Modifier.width(18.dp).fillMaxHeight()) {
                    val x = size.width / 2
                    drawLine(palette.outline, Offset(x, 0f), Offset(x, size.height), 2.dp.toPx())
                    drawCircle(if (live) palette.primary else palette.outline, 5.dp.toPx(), Offset(x, 22.dp.toPx()))
                }
                Card(onClick = { onSessionClick(session) }, modifier = Modifier.fillMaxWidth().padding(4.dp),
                    colors = CardDefaults.cardColors(containerColor = if (live) palette.primaryContainer else palette.surface)) {
                    Column(Modifier.padding(14.dp)) {
                        Text(session.title, style = MaterialTheme.typography.titleLarge)
                        Text(session.location)
                        if (live) NowDot() else if (session.id == next?.id) Text("Next")
                        if (session.fixedTime) Text("Fixed time")
                        if (session.movedMinutes != 0) Text("Moved ${kotlin.math.abs(session.movedMinutes)} min " +
                            if (session.movedMinutes > 0) "later" else "earlier")
                    }
                }
            }
        }
    }
}
