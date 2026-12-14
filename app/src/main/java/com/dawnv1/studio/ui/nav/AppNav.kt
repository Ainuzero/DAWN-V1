package com.dawnv1.studio.ui.nav

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.dawnv1.studio.ui.ai.AiDirectorScreen
import com.dawnv1.studio.ui.credits.CreditsScreen
import com.dawnv1.studio.ui.home.HomeScreen
import com.dawnv1.studio.ui.mixer.MixerScreen
import com.dawnv1.studio.ui.pianoroll.PianoRollScreen
import com.dawnv1.studio.ui.timeline.TimelineScreen

@Composable
fun AppNav() {
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route

    Scaffold(
        bottomBar = {
            NavigationBar {
                bottomDestinations.forEach { dest ->
                    NavigationBarItem(
                        selected = currentRoute == dest.route,
                        onClick = {
                            navController.navigate(dest.route) {
                                popUpTo(navController.graph.startDestinationId) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(dest.icon, contentDescription = dest.label) },
                        label = { Text(dest.label) },
                    )
                }
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Dest.Home.route,
            modifier = Modifier.padding(innerPadding),
        ) {
            composable(Dest.Home.route) {
                HomeScreen(onOpenCredits = { navController.navigate(Dest.Credits.route) })
            }
            composable(Dest.Timeline.route) { TimelineScreen() }
            composable(Dest.PianoRoll.route) { PianoRollScreen() }
            composable(Dest.Mixer.route) { MixerScreen() }
            composable(Dest.AiDirector.route) { AiDirectorScreen() }
            composable(Dest.Credits.route) {
                CreditsScreen(onBack = { navController.popBackStack() })
            }
        }
    }
}
