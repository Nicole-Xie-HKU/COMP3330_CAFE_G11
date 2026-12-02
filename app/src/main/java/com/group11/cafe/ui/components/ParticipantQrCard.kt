package com.group11.cafe.ui.components

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.graphics.Bitmap
import android.graphics.Color
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.QrCode2
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter

@Composable
fun ParticipantQrCard(qrCode: String) {
    var expanded by rememberSaveable(qrCode) { mutableStateOf(false) }
    val context = LocalContext.current

    if (expanded) {
        DisposableEffect(Unit) {
            val window = context.findActivity()?.window
            val params = window?.attributes
            val oldBrightness = params?.screenBrightness
            if (window != null && params != null) {
                params.screenBrightness = 1f
                window.attributes = params
            }
            onDispose {
                if (window != null && params != null && oldBrightness != null) {
                    params.screenBrightness = oldBrightness
                    window.attributes = params
                }
            }
        }
    }

    PressableCard(
        onClick = { expanded = !expanded },
        modifier = Modifier.fillMaxWidth().animateContentSize(spring(dampingRatio = 0.85f))
    ) {
        Row(Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Your CAFE pass", style = MaterialTheme.typography.titleLarge)
                Text(
                    if (expanded) "Show this to crew at check-in" else "Tap to show your QR code",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(Icons.Outlined.QrCode2, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(32.dp))
        }

        val dash = MaterialTheme.colorScheme.outline
        Canvas(Modifier.fillMaxWidth().height(1.dp)) {
            drawLine(dash, Offset(0f, 0f), Offset(size.width, 0f), 2.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f)))
        }

        AnimatedVisibility(expanded, enter = fadeIn() + scaleIn(initialScale = 0.9f)) {
            Box(Modifier.fillMaxWidth().padding(20.dp), contentAlignment = Alignment.Center) {
                if (qrCode.isBlank()) {
                    Text("This account does not have a QR code yet.", color = MaterialTheme.colorScheme.error)
                } else {
                    val bitmap = remember(qrCode) {
                        val matrix = QRCodeWriter().encode(qrCode, BarcodeFormat.QR_CODE, 512, 512)
                        val pixels = IntArray(512 * 512) { if (matrix[it % 512, it / 512]) Color.BLACK else Color.WHITE }
                        Bitmap.createBitmap(pixels, 512, 512, Bitmap.Config.ARGB_8888).asImageBitmap()
                    }
                    Image(bitmap, "Your check-in QR code", Modifier.size(220.dp))
                }
            }
        }
    }
}

private fun Context.findActivity(): Activity? {
    var current = this
    while (current is ContextWrapper) {
        if (current is Activity) return current
        current = current.baseContext
    }
    return null
}
