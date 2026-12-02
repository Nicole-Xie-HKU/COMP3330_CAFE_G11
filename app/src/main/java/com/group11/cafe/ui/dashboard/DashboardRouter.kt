package com.group11.cafe.ui.dashboard

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer

import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.group11.cafe.navigation.Screen
import com.group11.cafe.viewmodel.DashboardViewModel


@Composable
fun DashboardRouter(
    navController: NavController
) {

    val viewModel =
        viewModel<DashboardViewModel>()

    LaunchedEffect(Unit) {

        viewModel.loadRole { role ->

            when(role.trim()) {

                "Organizer" -> {
                    navController.navigate(
                        Screen.OrganizerDashboard.route
                    ) {
                        popUpTo(Screen.Dashboard.route) {
                            inclusive = true
                        }
                    }
                }

                "Crew" -> {
                    navController.navigate(
                        Screen.CrewDashboard.route
                    ) {
                        popUpTo(Screen.Dashboard.route) {
                            inclusive = true
                        }
                    }
                }

                "Participant" -> {
                    navController.navigate(
                        Screen.ParticipantDashboard.route
                    ) {
                        popUpTo(Screen.Dashboard.route) {
                            inclusive = true
                        }
                    }
                }

                else -> {
                    navController.navigate(
                        Screen.ParticipantDashboard.route
                    ) {
                        popUpTo(Screen.Dashboard.route) {
                            inclusive = true
                        }
                    }
                }
            }
        }
    }

    val pulse = rememberInfiniteTransition(label = "pulse")
    val scale by pulse.animateFloat(1f, 1.04f, infiniteRepeatable(tween(900), RepeatMode.Reverse), label = "scale")
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(
            "CAFE",
            style = MaterialTheme.typography.displaySmall,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.graphicsLayer { scaleX = scale; scaleY = scale }
        )
    }
}