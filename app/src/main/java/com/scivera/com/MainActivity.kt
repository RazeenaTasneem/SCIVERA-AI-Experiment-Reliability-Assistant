package com.scivera.com

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.scivera.com.data.model.ExperimentItem
import com.scivera.com.data.model.ExperimentSubject
import com.scivera.com.ui.screens.ExperimentDetailScreen
import com.scivera.com.ui.screens.HomeScreen
import com.scivera.com.ui.screens.SubjectExperimentsScreen
import com.scivera.com.ui.sensors.SensorMonitorScreen
import com.scivera.com.ui.theme.SciVeraTheme

sealed interface Screen {
    data object Home : Screen
    data object SensorMonitor : Screen
    data class SubjectSelection(val subject: ExperimentSubject) : Screen
    data class ExperimentDetails(val experiment: ExperimentItem) : Screen
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SciVeraTheme {
                var currentScreen by remember { mutableStateOf<Screen>(Screen.Home) }

                // Handle system back press hierarchy
                androidx.activity.compose.BackHandler(enabled = currentScreen != Screen.Home) {
                    currentScreen = when (val screen = currentScreen) {
                        is Screen.SensorMonitor -> Screen.Home
                        is Screen.SubjectSelection -> Screen.Home
                        is Screen.ExperimentDetails -> Screen.SubjectSelection(screen.experiment.subject)
                        is Screen.Home -> Screen.Home
                    }
                }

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
                            SubjectExperimentsScreen(
                                subject = screen.subject,
                                onBackClick = { currentScreen = Screen.Home },
                                onExperimentSelected = { experiment ->
                                    currentScreen = Screen.ExperimentDetails(experiment)
                                },
                                modifier = Modifier.padding(innerPadding)
                            )
                        }
                        is Screen.ExperimentDetails -> {
                            ExperimentDetailScreen(
                                experiment = screen.experiment,
                                onBackClick = {
                                    currentScreen = Screen.SubjectSelection(screen.experiment.subject)
                                },
                                modifier = Modifier.padding(innerPadding)
                            )
                        }
                    }
                }
            }
        }
    }
}
