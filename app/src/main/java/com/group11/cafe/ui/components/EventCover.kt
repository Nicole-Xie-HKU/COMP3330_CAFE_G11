package com.group11.cafe.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.group11.cafe.data.model.Event
import java.time.LocalDate
import java.time.format.DateTimeFormatter

private val inks = listOf(0xff2f6b4f, 0xff855424, 0xff923e2c, 0xff3f5e8c, 0xff6e4a6b, 0xff4a3428)
private val tints = listOf(0xff548767, 0xffb17943, 0xffb5523b, 0xff5878a4, 0xff986f91, 0xff775645)

@Composable
fun EventCover(event: Event) {
    val index = Math.floorMod(event.id.hashCode(), inks.size)
    val date = runCatching {
        LocalDate.parse(event.date).format(DateTimeFormatter.ofPattern("dd / MMM")).uppercase()
    }.getOrDefault(event.date)
    Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp))
        .background(Brush.horizontalGradient(listOf(Color(inks[index]), Color(tints[index]))))) {
        Canvas(Modifier.matchParentSize()) {
            val center = Offset(size.width * 1.04f, size.height * .2f)
            repeat(5) { ring ->
                drawCircle(Color.White.copy(alpha = .2f), (28 + ring * 30).dp.toPx(), center,
                    style = Stroke(9.dp.toPx()))
            }
        }
        Column(Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text(date, color = Color.White, style = MaterialTheme.typography.labelLarge)
            Text(event.name, color = Color.White, style = MaterialTheme.typography.headlineMedium)
        }
    }
}
