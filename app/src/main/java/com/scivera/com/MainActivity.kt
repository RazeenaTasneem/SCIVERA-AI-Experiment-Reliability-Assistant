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
import com.scivera.com.data.model.ExperimentSession
import com.scivera.com.data.model.ExperimentSubject
import com.scivera.com.data.model.ImageReference
import com.scivera.com.domain.validation.RuleBasedValidationEngine
import com.scivera.com.ui.screens.CameraCaptureScreen
import com.scivera.com.ui.screens.ExperimentDetailScreen
import com.scivera.com.ui.screens.HomeScreen
import com.scivera.com.ui.screens.ManualEntryScreen
import com.scivera.com.ui.screens.PhotoPreviewScreen
import com.scivera.com.ui.screens.ReportScreen
import com.scivera.com.ui.screens.SubjectExperimentsScreen
import com.scivera.com.ui.sensors.SensorMonitorScreen
import com.scivera.com.ui.theme.SciVeraTheme

sealed interface Screen {
    data object Home : Screen
    data class SensorMonitor(val experiment: ExperimentItem? = null) : Screen
    data class SubjectSelection(val subject: ExperimentSubject) : Screen
    data class ExperimentDetails(val experiment: ExperimentItem) : Screen
    data class CameraCapture(val experiment: ExperimentItem) : Screen
    data class PhotoPreview(val experiment: ExperimentItem, val imageUri: String) : Screen
    data class ManualEntry(val experiment: ExperimentItem) : Screen
    data class Report(val experiment: ExperimentItem) : Screen
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SciVeraTheme {
                var currentScreen by remember { mutableStateOf<Screen>(Screen.Home) }
                var activeSession by remember { mutableStateOf<ExperimentSession?>(null) }

                // Handle system back press hierarchy
                androidx.activity.compose.BackHandler(enabled = currentScreen != Screen.Home) {
                    currentScreen = when (val screen = currentScreen) {
                        is Screen.SensorMonitor -> {
                            if (screen.experiment != null) {
                                Screen.ExperimentDetails(screen.experiment)
                            } else {
                                Screen.Home
                            }
                        }
                        is Screen.SubjectSelection -> Screen.Home
                        is Screen.ExperimentDetails -> Screen.SubjectSelection(screen.experiment.subject)
                        is Screen.CameraCapture -> Screen.ExperimentDetails(screen.experiment)
                        is Screen.PhotoPreview -> Screen.CameraCapture(screen.experiment)
                        is Screen.ManualEntry -> Screen.ExperimentDetails(screen.experiment)
                        is Screen.Report -> Screen.ExperimentDetails(screen.experiment)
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
                                    if (activeSession == null || activeSession?.name != "Live Sensor Monitor") {
                                        activeSession = ExperimentSession(
                                            name = "Live Sensor Monitor",
                                            subject = ExperimentSubject.PHYSICS
                                        )
                                    }
                                    currentScreen = Screen.SensorMonitor()
                                },
                                modifier = Modifier.padding(innerPadding)
                            )
                        }
                        is Screen.SensorMonitor -> {
                            SensorMonitorScreen(
                                session = activeSession,
                                onSessionUpdated = { updatedSession ->
                                    activeSession = updatedSession
                                },
                                onBackClick = {
                                    currentScreen = if (screen.experiment != null) {
                                        Screen.ExperimentDetails(screen.experiment)
                                    } else {
                                        Screen.Home
                                    }
                                },
                                modifier = Modifier.padding(innerPadding)
                            )
                        }
                        is Screen.SubjectSelection -> {
                            SubjectExperimentsScreen(
                                subject = screen.subject,
                                onBackClick = { currentScreen = Screen.Home },
                                onExperimentSelected = { experiment ->
                                    activeSession = ExperimentSession(
                                        name = experiment.title,
                                        subject = experiment.subject
                                    )
                                    currentScreen = Screen.ExperimentDetails(experiment)
                                },
                                modifier = Modifier.padding(innerPadding)
                            )
                        }
                        is Screen.ExperimentDetails -> {
                            ExperimentDetailScreen(
                                experiment = screen.experiment,
                                session = activeSession,
                                onBackClick = {
                                    currentScreen = Screen.SubjectSelection(screen.experiment.subject)
                                },
                                onContinueToCapture = {
                                    currentScreen = Screen.CameraCapture(screen.experiment)
                                },
                                onOpenSensorMonitor = {
                                    currentScreen = Screen.SensorMonitor(screen.experiment)
                                },
                                onOpenManualEntry = {
                                    currentScreen = Screen.ManualEntry(screen.experiment)
                                },
                                onRunValidation = {
                                    val engine = RuleBasedValidationEngine()
                                    val sessionToValidate = activeSession ?: ExperimentSession(
                                        name = screen.experiment.title,
                                        subject = screen.experiment.subject
                                    )
                                    val assessment = engine.validateSession(sessionToValidate)
                                    activeSession = sessionToValidate.copy(assessment = assessment)
                                    currentScreen = Screen.Report(screen.experiment)
                                },
                                modifier = Modifier.padding(innerPadding)
                            )
                        }
                        is Screen.CameraCapture -> {
                            CameraCaptureScreen(
                                experiment = screen.experiment,
                                onBackClick = {
                                    currentScreen = Screen.ExperimentDetails(screen.experiment)
                                },
                                onPhotoCaptured = { uri ->
                                    currentScreen = Screen.PhotoPreview(screen.experiment, uri)
                                },
                                modifier = Modifier.padding(innerPadding)
                            )
                        }
                        is Screen.PhotoPreview -> {
                            PhotoPreviewScreen(
                                experiment = screen.experiment,
                                imageUri = screen.imageUri,
                                onRetake = {
                                    currentScreen = Screen.CameraCapture(screen.experiment)
                                },
                                onAccept = {
                                    val imageRef = ImageReference(
                                        uriString = screen.imageUri,
                                        label = "Setup Photo"
                                    )
                                    val current = activeSession ?: ExperimentSession(
                                        name = screen.experiment.title,
                                        subject = screen.experiment.subject
                                    )
                                    activeSession = current.copy(setupImages = current.setupImages + imageRef)
                                    currentScreen = Screen.ExperimentDetails(screen.experiment)
                                },
                                modifier = Modifier.padding(innerPadding)
                            )
                        }
                        is Screen.ManualEntry -> {
                            ManualEntryScreen(
                                experiment = screen.experiment,
                                session = activeSession,
                                onSessionUpdated = { updatedSession ->
                                    activeSession = updatedSession
                                },
                                onBackClick = {
                                    currentScreen = Screen.ExperimentDetails(screen.experiment)
                                },
                                modifier = Modifier.padding(innerPadding)
                            )
                        }
                        is Screen.Report -> {
                            ReportScreen(
                                session = activeSession,
                                onBackClick = {
                                    currentScreen = Screen.ExperimentDetails(screen.experiment)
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
