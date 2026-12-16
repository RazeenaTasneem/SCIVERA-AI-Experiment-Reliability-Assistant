package com.scivera.com

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.scivera.com.data.model.ExperimentSubject
import com.scivera.com.ui.screens.HomeScreen
import com.scivera.com.ui.sensors.SensorMonitorScreen
import com.scivera.com.ui.theme.SciVeraTheme

sealed interface Screen {
    data object Home : Screen
    data object SensorMonitor : Screen
    data class SubjectSelection(val subject: ExperimentSubject) : Screen
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SciVeraTheme {
                var currentScreen by remember { mutableStateOf<Screen>(Screen.Home) }

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    when (val screen = currentScreen) {
                        is Screen.Home -> {
                            HomeScreen(
                                onSubjectSelected = { subject ->
                                    currentScreen = Screen.SubjectSelection(subject)
                                },
                                onOpenSensorMonitor = {
                                    currentScreen = Screen.SensorMonitor
                                },
                                modifier = Modifier.padding(innerPadding)
                            )
                        }
                        is Screen.SensorMonitor -> {
                            SensorMonitorScreen(
                                modifier = Modifier.padding(innerPadding)
                            )
                        }
                        is Screen.SubjectSelection -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(innerPadding),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = "Selected Subject: ${screen.subject.displayName}\n(Phase 2: Experiment selection coming soon)")
                            }
                        }
                    }
                }
            }
        }
    }
}
