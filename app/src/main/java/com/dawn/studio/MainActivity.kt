package com.dawn.studio

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                DawnStudioShell()
            }
        }
    }
}

@Composable
fun DawnStudioShell() {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Projects", "Timeline", "Piano Roll", "Vocal", "AI Director", "Mixer")

    Scaffold(
        topBar = {
            Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                Text("DAWN V1 — Studio", style = MaterialTheme.typography.titleLarge)
                Text("Offline MIDI-First DAW • Alpha", style = MaterialTheme.typography.bodySmall)
            }
        },
        bottomBar = {
            NavigationBar {
                tabs.forEachIndexed { index, title ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        icon = { Text(title.take(2)) },
                        label = { Text(title, maxLines = 1) }
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Module: ${tabs[selectedTab]} (Phase 3 MVP Scaffold)",
                style = MaterialTheme.typography.bodyLarge
            )
        }
    }
}
