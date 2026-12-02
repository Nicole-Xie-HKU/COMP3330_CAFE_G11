package com.group11.cafe.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier

@Composable
fun <T> ChoiceMenu(label: String, values: List<T>, title: (T) -> String, onSelect: (T) -> Unit) {
    var open by remember { mutableStateOf(false) }
    Box {
        OutlinedButton({ open = true }, enabled = values.isNotEmpty(), modifier = Modifier.fillMaxWidth()) { Text("$label ▾") }
        DropdownMenu(open, { open = false }) {
            values.forEach { value ->
                DropdownMenuItem(text = { Text(title(value)) }, onClick = { open = false; onSelect(value) })
            }
        }
    }
}

@Composable
fun ConfirmAction(title: String, message: String, action: String, dismiss: () -> Unit, confirm: () -> Unit) {
    AlertDialog(onDismissRequest = dismiss, title = { Text(title) }, text = { Text(message) },
        confirmButton = { TextButton(onClick = confirm) { Text(action, color = MaterialTheme.colorScheme.error) } },
        dismissButton = { TextButton(onClick = dismiss) { Text("Cancel") } })
}
