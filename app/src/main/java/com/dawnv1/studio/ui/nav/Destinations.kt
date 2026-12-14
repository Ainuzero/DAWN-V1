package com.dawnv1.studio.ui.nav

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Piano
import androidx.compose.material.icons.outlined.SliderVertical
import androidx.compose.material.icons.outlined.Timeline
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Dest(
    val route: String,
    val label: String,
    val icon: ImageVector,
) {
    data object Home : Dest("home", "Home", Icons.Outlined.Home)
    data object Timeline : Dest("timeline", "Timeline", Icons.Outlined.Timeline)
    data object PianoRoll : Dest("piano_roll", "Piano Roll", Icons.Outlined.Piano)
    data object Mixer : Dest("mixer", "Mixer", Icons.Outlined.SliderVertical)
    data object AiDirector : Dest("ai", "AI Director", Icons.Outlined.MusicNote)
    data object Credits : Dest("credits", "Credits", Icons.Outlined.Info)
}

val bottomDestinations = listOf(Dest.Home, Dest.Timeline, Dest.PianoRoll, Dest.Mixer, Dest.AiDirector)
