package com.group11.cafe.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.google.firebase.auth.FirebaseAuth
import com.group11.cafe.ui.theme.ThemeMode
import com.group11.cafe.utils.Prefs

@Composable
fun SettingsPage(
    onLogoutClick: () -> Unit
) {
    val context = LocalContext.current
    val email = FirebaseAuth.getInstance().currentUser?.email.orEmpty()
    var confirmLogout by remember { mutableStateOf(false) }
    var showCredits by remember { mutableStateOf(false) }
    val modes = listOf("System", "Light", "Dark")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        PageTitle("Settings")

        if (email.isNotBlank()) {
            Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    AvatarInitial(email)
                    Text(email, modifier = Modifier.padding(start = 12.dp), style = MaterialTheme.typography.titleMedium)
                }
            }
        }

        SectionTitle("Appearance")
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
            modes.forEachIndexed { index, mode ->
                SegmentedButton(
                    selected = ThemeMode.mode == mode,
                    onClick = {
                        ThemeMode.mode = mode
                        Prefs.setThemeMode(context, mode)
                    },
                    shape = SegmentedButtonDefaults.itemShape(index, modes.size)
                ) {
                    Text(mode)
                }
            }
        }

        SectionTitle("About")
        PressableCard(onClick = { showCredits = true }, modifier = Modifier.fillMaxWidth()) {
            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.Info, null, tint = MaterialTheme.colorScheme.primary)
                Column(Modifier.padding(start = 12.dp)) {
                    Text("CAFE, Cool App For Events", style = MaterialTheme.typography.titleMedium)
                    Text("Group 11 · COMP3330 · Credits", style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        Spacer(Modifier.height(8.dp))
        OutlinedButton(
            onClick = { confirmLogout = true },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
        ) {
            Icon(Icons.AutoMirrored.Outlined.Logout, null)
            Text("Log out", modifier = Modifier.padding(start = 8.dp))
        }
    }

    if (confirmLogout) {
        ConfirmAction("Log out?", "You can log back in with the same email.", "Log out",
            { confirmLogout = false }, { confirmLogout = false; onLogoutClick() })
    }

    if (showCredits) {
        AlertDialog(
            onDismissRequest = { showCredits = false },
            title = { Text("Credits") },
            text = {
                Text(
                    "Fraunces and DM Sans fonts: SIL Open Font License 1.1.\n" +
                        "Material icons: Apache License 2.0.\n" +
                        "QR codes: ZXing. Scanning: Google ML Kit."
                )
            },
            confirmButton = { TextButton({ showCredits = false }) { Text("OK") } }
        )
    }
}
