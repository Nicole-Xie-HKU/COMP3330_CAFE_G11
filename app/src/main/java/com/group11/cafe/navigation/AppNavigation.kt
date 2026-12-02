package com.group11.cafe.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import com.group11.cafe.ui.components.Motion
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.google.firebase.auth.FirebaseAuth
import com.group11.cafe.navigation.routes.*
import androidx.compose.runtime.DisposableEffect
import com.group11.cafe.ui.help.HelpListPage
import com.group11.cafe.ui.help.AskHelpPage
import androidx.compose.material3.CircularProgressIndicator
import com.group11.cafe.data.model.EventMember
import com.group11.cafe.data.model.UserRole
import com.group11.cafe.data.repository.EventMemberRepository
import com.group11.cafe.ui.dashboard.HomePage
import com.group11.cafe.ui.event.ParticipantEventsPage
import com.group11.cafe.ui.organizer.MembersPage
import com.group11.cafe.ui.components.SettingsPage
import com.group11.cafe.ui.task.MyTasksPage
import com.group11.cafe.ui.components.AppBackButton
import com.group11.cafe.ui.components.AppBottomNavigationBar

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun AppNavigation() {
    val navController = rememberNavController()
    val entry by navController.currentBackStackEntryAsState()
    val currentRoute = entry?.destination?.route
    val auth = FirebaseAuth.getInstance()
    var user by remember { mutableStateOf(auth.currentUser) }
    DisposableEffect(auth) {
        val listener = FirebaseAuth.AuthStateListener { user = it.currentUser }
        auth.addAuthStateListener(listener)
        onDispose { auth.removeAuthStateListener(listener) }
    }
    val uid = user?.uid
    var memberships by remember(uid) { mutableStateOf<List<EventMember>?>(null) }
    var membershipError by remember(uid) { mutableStateOf<String?>(null) }
    DisposableEffect(uid) {
        val listener = uid?.let {
            EventMemberRepository().listenMine(it, { memberships = it; membershipError = null }, {
                memberships = null
                membershipError = it.message
            })
        }
        onDispose { listener?.remove() }
    }
    val startRoute = remember { if (auth.currentUser == null) Screen.Login.route else Screen.Dashboard.route }
    val bottomNavigationItems = if (user?.isAnonymous == true) guestItems else accountItems
    val rootRoutes = bottomNavigationItems.map { it.route }

    Scaffold(
        topBar = {
            if (
                currentRoute != null &&
                currentRoute != Screen.Login.route &&
                currentRoute != Screen.Dashboard.route &&
                currentRoute !in rootRoutes
            ) {
                CenterAlignedTopAppBar(
                    title = { Text(screenTitle(currentRoute), style = MaterialTheme.typography.titleLarge) },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    ),
                    navigationIcon = {
                        AppBackButton(
                            onClick = {
                                navController.popBackStack()
                            }
                        )
                    }
                )
            }
        },
        bottomBar = {
            if (uid != null && currentRoute in rootRoutes) {
                AppBottomNavigationBar(
                    items = bottomNavigationItems,
                    currentRoute = currentRoute,
                    onItemClick = { destinationRoute ->
                        if (destinationRoute != currentRoute) {
                            navController.navigate(destinationRoute) {
                                popUpTo(bottomNavigationItems.first().route) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = startRoute,
            enterTransition = {
                if (initialState.destination.route in rootRoutes && targetState.destination.route in rootRoutes) {
                    fadeIn(tween(200))
                } else {
                    slideInHorizontally(tween(Motion.MEDIUM, easing = Motion.Emphasized)) { it / 10 } + fadeIn(tween(Motion.MEDIUM))
                }
            },
            exitTransition = { fadeOut(tween(Motion.SHORT)) },
            popEnterTransition = { fadeIn(tween(Motion.MEDIUM)) },
            popExitTransition = {
                slideOutHorizontally(tween(Motion.MEDIUM)) { it / 10 } + fadeOut(tween(Motion.SHORT))
            },
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            composable(Screen.Login.route) {
                LoginRoute(navController)
            }

            composable(Screen.Register.route) {
                RegisterRoute(navController)
            }

            composable(Screen.Dashboard.route) {
                if (membershipError != null) Text(membershipError.orEmpty())
                else HomePage(memberships, { navController.navigate(Screen.EventDetails.createRoute(it)) },
                    { navController.navigate(Screen.CreateEvent.route) })
            }
            composable(Screen.Discover.route) {
                if (user?.isAnonymous == false) ParticipantEventsPage { navController.navigate(Screen.EventDetails.createRoute(it.id)) }
            }
            composable(Screen.MyTasks.route) {
                if (membershipError != null) Text(membershipError.orEmpty())
                else if (user?.isAnonymous == false) MyTasksPage(memberships)
            }
            composable(Screen.Settings.route) { SettingsPage { logout(navController) } }
            composable(Screen.CreateEvent.route) { if (user?.isAnonymous == false) CreateEventRoute(navController) }

            val all = setOf(UserRole.PARTICIPANT, UserRole.CREW, UserRole.ORGANIZER)
            val staff = setOf(UserRole.CREW, UserRole.ORGANIZER)
            val organizers = setOf(UserRole.ORGANIZER)
            fun eventPage(screen: Screen, roles: Set<String?>,
                          page: @Composable (String, String?, EventMember?) -> Unit) {
                composable(screen.route) { backStack ->
                    val eventId = backStack.arguments?.getString("eventId").orEmpty()
                    val sessionId = backStack.arguments?.getString("sessionId")
                    val member = memberships?.find { it.eventId == eventId }
                    when {
                        membershipError != null -> Text(membershipError.orEmpty())
                        memberships == null -> CircularProgressIndicator()
                        member?.role in roles -> page(eventId, sessionId, member)
                        else -> Text("You no longer have access to this page.", modifier = Modifier.padding(20.dp))
                    }
                }
            }
            eventPage(Screen.EventDetails, if (user?.isAnonymous == true) all else all + null) { event, _, member ->
                EventDetailsRoute(navController, event, member)
            }
            eventPage(Screen.EditEvent, organizers) { event, _, _ -> EditEventRoute(navController, event) }
            eventPage(Screen.Members, organizers) { event, _, _ -> MembersPage(event) }
            eventPage(Screen.Announcements, all) { event, _, member -> AnnouncementsRoute(event, member!!.role) }
            eventPage(Screen.AskHelp, all) { event, _, member -> AskHelpPage(event, member!!.name) }
            eventPage(Screen.HelpList, staff) { event, _, member ->
                HelpListPage(event, member!!.name) { navController.navigate(Screen.AskHelp.createRoute(event)) }
            }
            eventPage(Screen.SessionList, all) { event, _, member ->
                if (member!!.role == UserRole.PARTICIPANT) ParticipantScheduleRoute(navController, event)
                else SessionListRoute(navController, event, member.role)
            }
            eventPage(Screen.CreateSession, organizers) { event, _, _ -> CreateSessionRoute(navController, event) }
            eventPage(Screen.SessionDetails, all) { _, session, member ->
                if (member!!.role == UserRole.PARTICIPANT) ParticipantSessionRoute(session)
                else SessionDetailsRoute(navController, session, member.role)
            }
            eventPage(Screen.EditSession, organizers) { _, session, _ -> EditSessionRoute(navController, session) }
            eventPage(Screen.ShiftSchedule, organizers) { _, session, _ -> ShiftScheduleRoute(session) }
            eventPage(Screen.SessionTasks, staff) { _, session, member -> SessionTasksRoute(session, member!!.role) }
            eventPage(Screen.AttendanceScanner, staff) { event, session, _ -> AttendanceScannerRoute(event, session) }
            eventPage(Screen.AttendanceList, staff) { event, session, _ -> AttendanceListRoute(event, session) }
        }
    }
}

private fun screenTitle(route: String?): String {
    return when (route) {
        Screen.Register.route -> "Sign up"
        Screen.CreateEvent.route -> "New event"
        Screen.EditEvent.route -> "Edit event"
        Screen.Members.route -> "Members & codes"
        Screen.EventDetails.route -> "Event"
        Screen.Announcements.route -> "Announcements"
        Screen.AskHelp.route -> "Ask for help"
        Screen.HelpList.route -> "Help requests"
        Screen.SessionList.route -> "Sessions"
        Screen.CreateSession.route -> "New session"
        Screen.EditSession.route -> "Edit session"
        Screen.SessionDetails.route -> "Session"
        Screen.SessionTasks.route -> "Session tasks"
        Screen.ShiftSchedule.route -> "Running late or early"
        Screen.AttendanceScanner.route -> "Scan check-ins"
        Screen.AttendanceList.route -> "Attendance"
        Screen.MyTasks.route -> "My tasks"
        else -> ""
    }
}
