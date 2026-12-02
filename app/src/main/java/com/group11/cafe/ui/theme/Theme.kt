package com.group11.cafe.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

@Composable
fun CAFETheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (darkTheme) NightShift else Crema,
        typography = Typography,
        shapes = Shapes(RoundedCornerShape(8.dp), RoundedCornerShape(12.dp),
            RoundedCornerShape(16.dp), RoundedCornerShape(24.dp), RoundedCornerShape(28.dp)),
        content = content
    )
}
