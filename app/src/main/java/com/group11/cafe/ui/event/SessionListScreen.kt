package com.group11.cafe.ui.event

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.TrendingDown
import androidx.compose.material.icons.automirrored.outlined.TrendingUp
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.group11.cafe.data.model.Session
import com.group11.cafe.ui.components.EarlyColor
import com.group11.cafe.ui.components.LateColor
import com.group11.cafe.ui.components.PressableCard
import com.group11.cafe.ui.components.RollingText
import com.group11.cafe.ui.components.StatusChip
import com.group11.cafe.ui.components.currentTime
import com.group11.cafe.ui.components.enterUp
import com.group11.cafe.utils.TimeUtils
import kotlin.math.abs

@Composable
fun SessionListScreen(
    sessions: List<Session>,
    eventDate: String,
    onSessionClick: (Session) -> Unit,
    modifier: Modifier = Modifier
) {
    val now = currentTime()
    val rows = sessions.sortedBy { TimeUtils.toMinutes(it.startTime) }
    val next = rows.firstOrNull { (TimeUtils.toMillis(eventDate, it.startTime) ?: 0) > now }
    val palette = MaterialTheme.colorScheme
    val pulse = rememberInfiniteTransition(label = "now")
    val glow by pulse.animateFloat(0.3f, 1f, infiniteRepeatable(tween(900), RepeatMode.Reverse), label = "glow")

    LazyColumn(modifier) {
        itemsIndexed(rows, key = { _, session -> session.id }) { index, session ->
            val start = TimeUtils.toMillis(eventDate, session.startTime)
            val end = TimeUtils.toMillis(eventDate, session.endTime)
            val live = TimeUtils.isNow(eventDate, session.startTime, session.endTime, now)
            val past = !live && end != null && end < now

            Row(
                Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
                    .animateItem()
                    .enterUp(index)
                    .alpha(if (past) 0.55f else 1f)
            ) {
                Column(Modifier.width(56.dp).padding(top = 14.dp)) {
                    RollingText(TimeUtils.clock(session.startTime), MaterialTheme.typography.titleMedium)
                    RollingText(TimeUtils.clock(session.endTime), MaterialTheme.typography.bodySmall, palette.onSurfaceVariant)
                }
                Canvas(Modifier.width(20.dp).fillMaxHeight()) {
                    val x = size.width / 2
                    val dotY = 24.dp.toPx()
                    drawLine(if (past || live) palette.primary else palette.outline, Offset(x, 0f), Offset(x, dotY), 2.dp.toPx())
                    drawLine(if (past) palette.primary else palette.outline, Offset(x, dotY), Offset(x, size.height), 2.dp.toPx())
                    when {
                        live -> {
                            drawCircle(palette.primary.copy(alpha = glow * 0.35f), 11.dp.toPx(), Offset(x, dotY))
                            drawCircle(palette.primary, 6.dp.toPx(), Offset(x, dotY))
                        }
                        past -> drawCircle(palette.primary, 5.dp.toPx(), Offset(x, dotY))
                        else -> {
                            drawCircle(palette.background, 5.dp.toPx(), Offset(x, dotY))
                            drawCircle(palette.outline, 5.dp.toPx(), Offset(x, dotY), style = Stroke(2.dp.toPx()))
                        }
                    }
                }
                PressableCard(
                    onClick = { onSessionClick(session) },
                    modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp, horizontal = 4.dp),
                    color = if (live) palette.primaryContainer else palette.surface,
                    border = if (live) null else palette.outline
                ) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(session.title, style = MaterialTheme.typography.titleMedium)
                        if (session.location.isNotBlank()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Outlined.Place, null, Modifier.size(16.dp), tint = palette.onSurfaceVariant)
                                Text(
                                    session.location,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.onSurfaceVariant,
                                    modifier = Modifier.padding(start = 4.dp)
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            if (live) StatusChip("Live", null, palette.primary)
                            else if (session.id == next?.id) StatusChip("Next", Icons.Outlined.Schedule, palette.secondary)
                            if (session.movedMinutes > 0) {
                                StatusChip("Late +${session.movedMinutes}", Icons.AutoMirrored.Outlined.TrendingUp, LateColor)
                            } else if (session.movedMinutes < 0) {
                                StatusChip("Early ${abs(session.movedMinutes)}", Icons.AutoMirrored.Outlined.TrendingDown, EarlyColor)
                            }
                            if (session.fixedTime) StatusChip("Fixed", Icons.Outlined.Lock, palette.onSurfaceVariant)
                        }
                        if (live && start != null && end != null && end > start) {
                            LinearProgressIndicator(
                                progress = { ((now - start).toFloat() / (end - start)).coerceIn(0f, 1f) },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }
    }
}
