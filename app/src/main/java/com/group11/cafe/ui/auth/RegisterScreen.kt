package com.group11.cafe.ui.auth

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.ConfirmationNumber
import androidx.compose.material.icons.outlined.EventNote
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Mail
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.group11.cafe.ui.components.ChoiceCard
import com.group11.cafe.ui.components.PageTitle
import com.group11.cafe.ui.components.PrimaryButton

private val roles = listOf(
    Triple("Organizer", "Plan events and move the schedule", Icons.Outlined.EventNote),
    Triple("Crew", "Get your tasks and check people in", Icons.Outlined.Badge),
    Triple("Participant", "Follow schedules and get help", Icons.Outlined.ConfirmationNumber)
)

@Composable
fun RegisterScreen(
    onRegisterClick: (String, String, String, String) -> Unit,
    errorMessage: String? = null,
    isLoading: Boolean = false
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var role by remember { mutableStateOf("Participant") }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        PageTitle("Create account", "One account, one live timeline.")

        OutlinedTextField(name, { name = it }, Modifier.fillMaxWidth(), label = { Text("Name") },
            leadingIcon = { Icon(Icons.Outlined.Person, null) }, singleLine = true)
        OutlinedTextField(email, { email = it }, Modifier.fillMaxWidth(), label = { Text("Email") },
            leadingIcon = { Icon(Icons.Outlined.Mail, null) }, singleLine = true)
        OutlinedTextField(password, { password = it }, Modifier.fillMaxWidth(), label = { Text("Password") },
            leadingIcon = { Icon(Icons.Outlined.Lock, null) }, singleLine = true,
            visualTransformation = PasswordVisualTransformation())

        Text("I am joining as", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 8.dp))
        roles.forEach { (value, hint, icon) ->
            ChoiceCard(value, hint, icon, role == value) { role = value }
        }

        Spacer(Modifier.height(8.dp))
        PrimaryButton(if (isLoading) "Creating..." else "Create account", { onRegisterClick(name, email, password, role) }, !isLoading)

        if (errorMessage != null) {
            Text(errorMessage, color = MaterialTheme.colorScheme.error)
        }
    }
}
