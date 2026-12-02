package com.group11.cafe.ui.auth

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Mail
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.group11.cafe.ui.components.PageTitle
import com.group11.cafe.ui.components.PrimaryButton

@Composable
fun RegisterScreen(
    onRegisterClick: (String, String, String) -> Unit,
    errorMessage: String? = null,
    isLoading: Boolean = false
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        PageTitle("Join CAFE", "One account for every event you run, crew or attend.")

        OutlinedTextField(name, { name = it }, Modifier.fillMaxWidth(), label = { Text("Name") },
            leadingIcon = { Icon(Icons.Outlined.Person, null) }, singleLine = true)
        OutlinedTextField(email, { email = it }, Modifier.fillMaxWidth(), label = { Text("Email") },
            leadingIcon = { Icon(Icons.Outlined.Mail, null) }, singleLine = true)
        OutlinedTextField(password, { password = it }, Modifier.fillMaxWidth(), label = { Text("Password") },
            leadingIcon = { Icon(Icons.Outlined.Lock, null) }, singleLine = true,
            visualTransformation = PasswordVisualTransformation())

        Spacer(Modifier.height(8.dp))
        PrimaryButton(if (isLoading) "Creating..." else "Create account", { onRegisterClick(name, email, password) }, !isLoading)

        if (errorMessage != null) {
            Text(errorMessage, color = MaterialTheme.colorScheme.error)
        }
    }
}
