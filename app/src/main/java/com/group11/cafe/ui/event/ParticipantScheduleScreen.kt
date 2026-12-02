package com.group11.cafe.ui.event

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddCircle
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.PanTool
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.ui.Alignment
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import com.group11.cafe.ui.components.EventCover

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import com.group11.cafe.data.model.Event
import com.group11.cafe.data.model.Session
import com.group11.cafe.data.model.Signup
import com.group11.cafe.ui.components.ShakeListener
import com.group11.cafe.ui.components.currentTime
import com.group11.cafe.utils.Feedback
import com.group11.cafe.utils.GuestUtils
import com.group11.cafe.utils.NetworkUtils
import com.group11.cafe.utils.Prefs
import com.group11.cafe.utils.SignupButton
import com.group11.cafe.viewmodel.DashboardViewModel
import com.group11.cafe.viewmodel.SignupViewModel

@Composable
fun ParticipantScheduleScreen(
    event: Event,
    sessions: List<Session>,
    isLoading: Boolean,
    errorMessage: String?,
    onAnnouncementsClick: () -> Unit,
    onHelpClick: () -> Unit,
    onSessionClick: (Session) -> Unit
) {
    val context = LocalContext.current
    val now = currentTime()
    val isOnline = remember(now) { NetworkUtils.isOnline(context) }
    val signupViewModel: SignupViewModel = viewModel()
    val dashboardViewModel: DashboardViewModel = viewModel()
    val uid = FirebaseAuth.getInstance().currentUser?.uid
    var signup by remember { mutableStateOf<Signup?>(null) }
    var participantName by remember { mutableStateOf("Participant") }
    var isSaving by remember { mutableStateOf(false) }
    var signupError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(event.id) {
        if (event.id.isNotBlank()) {
            Prefs.saveLastEvent(context, event.id, event.name)
        }
    }

    LaunchedEffect(Unit) {
        if (!GuestUtils.isGuest()) {
            dashboardViewModel.loadCurrentUser(
                onSuccess = { user ->
                    if (user.name.isNotBlank()) {
                        participantName = user.name
                    }
                },
                onFailure = {}
            )
        }
    }

    DisposableEffect(event.id, uid) {
        if (GuestUtils.isGuest() || uid.isNullOrBlank() || event.id.isBlank()) {
            signup = null
            onDispose { }
        } else {
            val listener = signupViewModel.listen(
                event.id,
                uid,
                onChange = { signup = it },
                onFailure = {
                    signupError = it.message ?: "Could not load your place."
                }
            )
            onDispose { listener.remove() }
        }
    }

    ShakeListener {
        Feedback.success(context)
        onHelpClick()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        EventCover(event)
        if (SignupButton.visible(GuestUtils.isGuest())) {
            Spacer(modifier = Modifier.height(12.dp))

            val going = signup != null
            val haptics = LocalHapticFeedback.current
            Button(
                colors = if (going) ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                ) else ButtonDefaults.buttonColors(),
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    val userId = uid
                    if (userId.isNullOrBlank() || !SignupButton.canPress(isSaving, event.id)) {
                        return@Button
                    }
                    isSaving = true
                    signupError = null
                    if (signup == null) {
                        signupViewModel.signUp(
                            SignupButton.newSignup(
                                eventId = event.id,
                                eventName = event.name,
                                eventDate = event.date,
                                userId = userId,
                                participantName = participantName,
                                nowMillis = System.currentTimeMillis()
                            ),
                            onSuccess = { isSaving = false },
                            onFailure = {
                                isSaving = false
                                signupError = it.message ?: "Could not save your place."
                            }
                        )
                    } else {
                        signupViewModel.cancel(
                            event.id,
                            userId,
                            onSuccess = { isSaving = false },
                            onFailure = {
                                isSaving = false
                                signupError = it.message ?: "Could not cancel your place."
                            }
                        )
                    }
                },
                enabled = SignupButton.canPress(isSaving, event.id),
                modifier = Modifier.fillMaxWidth()
            ) {
                AnimatedContent(going, label = "going") { isGoing ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(if (isGoing) Icons.Outlined.CheckCircle else Icons.Outlined.AddCircle, null)
                        Spacer(Modifier.width(8.dp))
                        Text(SignupButton.label(isGoing))
                    }
                }
            }

            if (signupError != null) {
                Text(
                    text = signupError ?: "",
                    color = MaterialTheme.colorScheme.error
                )
            }
        }

        AnimatedVisibility(!isOnline) {
            Row(
                Modifier.fillMaxWidth().padding(top = 8.dp)
                    .background(MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.shapes.medium)
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Outlined.CloudOff, null, tint = MaterialTheme.colorScheme.onSecondaryContainer)
                Text(
                    "Offline. Showing the saved schedule.",
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            FilledTonalButton(onClick = onAnnouncementsClick, modifier = Modifier.weight(1f)) {
                Icon(Icons.Outlined.Campaign, null)
                Spacer(Modifier.width(6.dp))
                Text("News")
            }
            FilledTonalButton(
                onClick = onHelpClick,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer
                )
            ) {
                Icon(Icons.Outlined.PanTool, null)
                Spacer(Modifier.width(6.dp))
                Text("Need help")
            }
        }
        Text(
            "or shake your phone for help",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 4.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (isLoading) {
            Box(modifier = Modifier.weight(1f)) {
                CircularProgressIndicator()
            }
        } else if (errorMessage != null) {
            Text(
                text = errorMessage,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.weight(1f)
            )
        } else if (sessions.isEmpty()) {
            Text(
                text = "No sessions have been published yet.",
                modifier = Modifier.weight(1f)
            )
        } else {
            SessionListScreen(
                sessions = sessions,
                eventDate = event.date,
                onSessionClick = onSessionClick,
                modifier = Modifier.weight(1f)
            )
        }
    }
}
