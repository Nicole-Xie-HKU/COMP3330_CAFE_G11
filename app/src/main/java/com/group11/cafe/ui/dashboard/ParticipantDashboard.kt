package com.group11.cafe.ui.dashboard

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ConfirmationNumber
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.outlined.History
import androidx.compose.ui.Alignment
import com.group11.cafe.ui.components.EmptyState
import com.group11.cafe.ui.components.PressableCard
import com.group11.cafe.ui.components.SectionTitle
import com.group11.cafe.ui.components.StatusChip
import com.group11.cafe.ui.components.enterUp
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.firebase.auth.FirebaseAuth
import com.group11.cafe.data.model.Signup
import com.group11.cafe.ui.components.DashboardHeader
import com.group11.cafe.ui.components.ParticipantQrCard
import com.group11.cafe.utils.GuestUtils
import com.group11.cafe.utils.Prefs
import com.group11.cafe.viewmodel.DashboardViewModel
import com.group11.cafe.viewmodel.SignupViewModel

@Composable
fun ParticipantDashboard(
    onLastEventClick: (String) -> Unit
) {
    val context = LocalContext.current
    val lastEventId = Prefs.lastEventId(context)

    val dashboardViewModel: DashboardViewModel = viewModel()
    val signupViewModel: SignupViewModel = viewModel()
    val isGuest = GuestUtils.isGuest()
    val uid = FirebaseAuth.getInstance().currentUser?.uid
    var qrCode by remember { mutableStateOf("") }
    var isLoadingQr by remember { mutableStateOf(!isGuest) }
    var signups by remember { mutableStateOf<List<Signup>>(emptyList()) }
    var signupsLoaded by remember { mutableStateOf(false) }
    var signupError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(isGuest) {
        if (isGuest) {
            return@LaunchedEffect
        }

        dashboardViewModel.loadCurrentUser(
            onSuccess = {
                qrCode = it.participantQrCode
                isLoadingQr = false
            },
            onFailure = {
                isLoadingQr = false
            }
        )
    }

    DisposableEffect(uid, isGuest) {
        if (isGuest || uid.isNullOrBlank()) {
            onDispose { }
        } else {
            val listener = signupViewModel.listenForUser(
                uid,
                onChange = {
                    signups = it.sortedBy { signup -> signup.eventName }
                    signupsLoaded = true
                },
                onFailure = {
                    signupError = it.message ?: "Could not load your events."
                    signupsLoaded = true
                }
            )
            onDispose { listener.remove() }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        DashboardHeader(fallbackRole = "Participant")

        Spacer(modifier = Modifier.height(4.dp))

        if (isGuest) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
            ) {
                Text(
                    "Browsing as a guest. Create a participant account to get a check-in pass and save events.",
                    modifier = Modifier.padding(16.dp),
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
        } else if (!isLoadingQr) {
            ParticipantQrCard(qrCode = qrCode)
        }

        if (lastEventId.isNotBlank()) {
            PressableCard(onClick = { onLastEventClick(lastEventId) }, modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.History, null, tint = MaterialTheme.colorScheme.primary)
                    Text(
                        "Continue: ${Prefs.lastEventName(context)}",
                        modifier = Modifier.weight(1f).padding(horizontal = 12.dp),
                        style = MaterialTheme.typography.titleMedium
                    )
                    Icon(Icons.AutoMirrored.Outlined.ArrowForward, null)
                }
            }
        }

        if (!isGuest) {
            SectionTitle("My events")

            if (!signupsLoaded) {
                CircularProgressIndicator()
            } else if (signupError != null) {
                Text(
                    text = signupError ?: "",
                    color = MaterialTheme.colorScheme.error
                )
            } else if (signups.isEmpty()) {
                EmptyState(Icons.Outlined.EventAvailable, "No saved events yet", "Open the Events tab and tap I'm going.")
            } else {
                signups.forEachIndexed { index, signup ->
                    PressableCard(
                        onClick = { onLastEventClick(signup.eventId) },
                        modifier = Modifier.fillMaxWidth().enterUp(index)
                    ) {
                        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.ConfirmationNumber, null, tint = MaterialTheme.colorScheme.secondary)
                            Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                                Text(signup.eventName, style = MaterialTheme.typography.titleMedium)
                                Text(signup.eventDate, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            StatusChip("Going", Icons.Outlined.CheckCircle, MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }
    }
}
