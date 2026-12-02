package com.group11.cafe.ui.components

import android.graphics.Bitmap
import android.graphics.Color
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.dp
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter

@Composable
fun ParticipantQrCard(qrCode: String) {
    var expanded by rememberSaveable(qrCode) { mutableStateOf(false) }
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        TextButton(onClick = { expanded = !expanded }) { Text(if (expanded) "Hide QR code" else "Show QR code") }
        if (expanded && qrCode.isNotBlank()) {
            HorizontalDivider()
            val bitmap = remember(qrCode) {
                val matrix = QRCodeWriter().encode(qrCode, BarcodeFormat.QR_CODE, 512, 512)
                val pixels = IntArray(512 * 512) { if (matrix[it % 512, it / 512]) Color.BLACK else Color.WHITE }
                Bitmap.createBitmap(pixels, 512, 512, Bitmap.Config.ARGB_8888).asImageBitmap()
            }
            Image(bitmap, "Your check-in QR code", Modifier.size(220.dp))
        }
    }
}
