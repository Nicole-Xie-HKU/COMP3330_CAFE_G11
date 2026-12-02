package com.group11.cafe.navigation.routes

import com.group11.cafe.utils.TimeUtils

import com.group11.cafe.utils.EventIntents

import com.group11.cafe.data.repository.SessionRepository

import androidx.compose.ui.platform.LocalContext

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
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.google.firebase.auth.FirebaseAuth
import com.group11.cafe.data.model.Event
import com.group11.cafe.data.model.EventMember
import com.group11.cafe.data.repository.EventMemberRepository
import com.group11.cafe.data.repository.UserRepository
import com.group11.cafe.data.model.Session
import com.group11.cafe.data.model.UserRole
import com.group11.cafe.navigation.Screen
import com.group11.cafe.ui.event.AnnouncementsPage
import com.group11.cafe.ui.event.CreateEventScreen
import com.group11.cafe.ui.event.EventDetailsScreen
import com.group11.cafe.ui.event.ParticipantScheduleScreen
import com.group11.cafe.utils.EventValidator
import com.group11.cafe.viewmodel.EventViewModel
import com.group11.cafe.viewmodel.SessionViewModel
import java.util.UUID

@Composable
fun ParticipantScheduleRoute(navController: NavHostController, eventId: String?) {
    if (eventId == null) {
        return
    }
    val sessionViewModel: SessionViewModel = viewModel()
    val eventViewModel: EventViewModel = viewModel()
    var event by remember { mutableStateOf(Event()) }
    var sessions by remember { mutableStateOf<List<Session>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(eventId) {
        eventViewModel.getEventById(
            eventId,
            onSuccess = { event = it },
            onFailure = { errorMessage = it.message }
        )
    }

    DisposableEffect(eventId) {
        val listener = sessionViewModel.listenToSessions(
            eventId,
            onChange = {
                sessions = it
                isLoading = false
            },
            onFailure = {
                errorMessage = it.message ?: "Could not load the schedule."
                isLoading = false
            }
        )

        onDispose {
            listener.remove()
        }
    }

    ParticipantScheduleScreen(
        event = event,
        sessions = sessions,
        isLoading = isLoading,
        errorMessage = errorMessage,
        onAnnouncementsClick = {
            navController.navigate(
                Screen.Announcements.createRoute(eventId)
            )
        },
        onHelpClick = {
            navController.navigate(
                Screen.AskHelp.createRoute(eventId)
            )
        },
        onSessionClick = {
            navController.navigate(
                Screen.SessionDetails.createRoute(eventId, it.id)
            )
        }
    )
}

@Composable
fun CreateEventRoute(navController: NavHostController) {
    val eventViewModel: EventViewModel = viewModel()

    var errorMessage by remember { mutableStateOf<String?>(null) }

    var saving by remember { mutableStateOf(false) }
    CreateEventScreen(
        saving = saving,
        errorMessage = errorMessage,
        onCreateEvent = { name, description, date ->
            val problem = EventValidator.check(name, description, date)
            if (problem != null) {
                errorMessage = problem
                return@CreateEventScreen
            }

            val organizerId = FirebaseAuth
                .getInstance()
                .currentUser
                ?.uid
                ?: return@CreateEventScreen

            val event = Event(
                id = UUID.randomUUID().toString(),
                name = name.trim(),
                description = description.trim(),
                date = date.trim(),
                organizerId = organizerId,
                createdAt = System.currentTimeMillis()
            )

            if (saving) return@CreateEventScreen
            saving = true
            eventViewModel.createEvent(
                event,
                onSuccess = {
                    navController.navigate(Screen.EventDetails.createRoute(event.id)) {
                        popUpTo(Screen.CreateEvent.route) { inclusive = true }
                    }
                },
                onFailure = {
                    saving = false
                    errorMessage = it.message ?: "Could not create the event."
                }
            )
        }
    )
}

@Composable
fun EditEventRoute(navController: NavHostController, eventId: String?) {
    if (eventId == null) {
        return
    }
    val eventViewModel: EventViewModel = viewModel()
    var event by remember { mutableStateOf<Event?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var loaded by remember { mutableStateOf(false) }

    LaunchedEffect(eventId) {
        eventViewModel.getEventById(
            eventId,
            onSuccess = {
                event = it
                loaded = true
            },
            onFailure = {
                errorMessage = it.message ?: "Event not found."
                loaded = true
            }
        )
    }

    val currentEvent = event
    if (!loaded) {
        CircularProgressIndicator()
    } else if (currentEvent == null) {
        Text(
            text = errorMessage ?: "Event not found.",
            color = MaterialTheme.colorScheme.error
        )
    } else {
        CreateEventScreen(
            screenTitle = "Update the details",
            buttonText = "Save Changes",
            initialName = currentEvent.name,
            initialDescription = currentEvent.description,
            initialDate = currentEvent.date,
            errorMessage = errorMessage,
            onCreateEvent = { name, description, date ->
                val problem = EventValidator.check(name, description, date)
                if (problem != null) {
                    errorMessage = problem
                    return@CreateEventScreen
                }

                eventViewModel.updateEvent(
                    currentEvent.copy(
                        name = name.trim(),
                        description = description.trim(),
                        date = date.trim()
                    ),
                    onSuccess = { navController.popBackStack() },
                    onFailure = {
                        errorMessage = it.message ?: "Could not save the event."
                    }
                )
            }
        )
    }
}

@Composable
fun EventDetailsRoute(
    navController: NavHostController,
    eventId: String?,
    member: EventMember?
) {
    if (eventId == null) {
        return
    }
    val eventViewModel: EventViewModel = viewModel()
    var event by remember { mutableStateOf<Event?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var received by remember { mutableStateOf(false) }
    var sessions by remember { mutableStateOf<List<Session>>(emptyList()) }
    val context = LocalContext.current

    LaunchedEffect(eventId, member?.role) {
        if (eventId != null && member != null) {
            SessionRepository().getAllSessionsForEvent(eventId, { sessions = it }, {})
        }
    }

    DisposableEffect(eventId) {
        val listener = eventViewModel.listenToEvent(
            eventId,
            onChange = { updated ->
                event = updated
                received = true
            },
            onFailure = {
                errorMessage = it.message ?: "Could not load the event."
            }
        )

        onDispose {
            listener.remove()
        }
    }

    if (!received && errorMessage == null) {
        CircularProgressIndicator()
    } else {
        val currentEvent = event

        if (currentEvent == null) {
            Text(
                text = errorMessage ?: "Event not found.",
                color = MaterialTheme.colorScheme.error
            )
        } else {
            EventDetailsScreen(
                event = currentEvent,
                role = member?.role,
                owner = currentEvent.organizerId == FirebaseAuth.getInstance().currentUser?.uid,
                onShare = {
                    val first = sessions.minByOrNull { TimeUtils.toMinutes(it.startTime) ?: 0 }
                    EventIntents.share(context, currentEvent, first?.startTime)
                },
                onCalendar = {
                    val first = sessions.minByOrNull { TimeUtils.toMinutes(it.startTime) ?: 0 }
                    val last = sessions.maxByOrNull { TimeUtils.toMinutes(it.endTime) ?: 0 }
                    EventIntents.addToCalendar(context, currentEvent, first?.startTime, last?.endTime)
                },
                onJoin = {
                    UserRepository().getCurrentUser({ user ->
                        EventMemberRepository().join(eventId, user.name, UserRole.PARTICIPANT, "", {}, { errorMessage = it.message })
                    }, { errorMessage = it.message })
                },
                onLeave = {
                    if (member != null) EventMemberRepository().remove(member, { navController.popBackStack() }, { errorMessage = it.message })
                },
                onMembers = { navController.navigate(Screen.Members.createRoute(eventId)) },
                onAsk = { navController.navigate(Screen.AskHelp.createRoute(eventId)) },
                errorMessage = errorMessage,
                onAnnouncementsClick = {
                    navController.navigate(
                        Screen.Announcements.createRoute(currentEvent.id)
                    )
                },
                onHelpClick = {
                    navController.navigate(
                        Screen.HelpList.createRoute(currentEvent.id)
                    )
                },
                onViewSessionsClick = {
                    navController.navigate(
                        Screen.SessionList.createRoute(currentEvent.id)
                    )
                },
                onEditClick = {
                    navController.navigate(
                        Screen.EditEvent.createRoute(currentEvent.id)
                    )
                },
                onDeleteClick = {
                    errorMessage = null
                    eventViewModel.deleteEvent(
                        currentEvent.id,
                        onSuccess = { navController.popBackStack() },
                        onFailure = {
                            errorMessage =
                                it.message ?: "Could not delete the event."
                        }
                    )
                }
            )
        }
    }
}

@Composable
fun AnnouncementsRoute(eventId: String?, currentUserRole: String) {
    AnnouncementsPage(
        eventId = eventId.orEmpty(),
        canPost = currentUserRole == UserRole.ORGANIZER
    )
}
