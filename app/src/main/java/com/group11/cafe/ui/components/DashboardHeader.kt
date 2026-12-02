package com.group11.cafe.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.group11.cafe.utils.GuestUtils
import com.group11.cafe.viewmodel.DashboardViewModel
import java.util.Calendar

@Composable
fun DashboardHeader(
    fallbackRole: String
) {
    val dashboardViewModel: DashboardViewModel = viewModel()
    var name by remember { mutableStateOf("there") }
    var role by remember { mutableStateOf(fallbackRole) }
    var profileError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        if (GuestUtils.isGuest()) {
            return@LaunchedEffect
        }

        dashboardViewModel.loadCurrentUser(
            onSuccess = { user ->
                if (user.name.isNotBlank()) {
                    name = user.name
                }
                if (user.role.isNotBlank()) {
                    role = user.role
                }
            },
            onFailure = {
                profileError = it.message ?: "Profile unavailable."
            }
        )
    }

    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    val greeting = when {
        hour < 12 -> "Good morning"
        hour < 18 -> "Good afternoon"
        else -> "Good evening"
    }

    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = greeting,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = name,
                    style = MaterialTheme.typography.headlineSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            StatusChip(role, null, MaterialTheme.colorScheme.primary)
            AvatarInitial(name)
        }

        if (profileError != null) {
            Text(
                text = profileError ?: "",
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}
