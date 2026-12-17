package com.scivera.com.ui.sensors

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.scivera.com.data.model.ExperimentSession
import com.scivera.com.data.model.ExperimentSubject
import com.scivera.com.data.model.ManualMeasurement
import com.scivera.com.data.model.PhoneSensorData
import com.scivera.com.data.model.ReliabilityAssessment
import com.scivera.com.data.model.ReliabilityVerdict
import com.scivera.com.domain.sensor.AndroidSensorCollector
import com.scivera.com.domain.sensor.SensorCollector
import com.scivera.com.domain.validation.RuleBasedValidationEngine

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SensorMonitorScreen(
    session: ExperimentSession?,
    onSessionUpdated: (ExperimentSession) -> Unit,
    onBackClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val sensorCollector: SensorCollector = remember { AndroidSensorCollector(context) }
    val validationEngine = remember { RuleBasedValidationEngine() }

    val sensorData by sensorCollector.sensorData.collectAsState()
    val latestSession by rememberUpdatedState(session)

    var selectedSubject by remember(session?.id) { mutableStateOf(session?.subject ?: ExperimentSubject.PHYSICS) }
    var manualMeasurements by remember(session?.id) { mutableStateOf(session?.manualMeasurements ?: emptyList()) }
    var assessment by remember(session?.id) { mutableStateOf<ReliabilityAssessment?>(session?.assessment) }
    val scrollState = rememberScrollState()

    // Sync sensorData into active session immutably when readings update
    LaunchedEffect(sensorData) {
        val currentSession = latestSession
        if (currentSession != null && sensorData.sampleCount > 0) {
            onSessionUpdated(currentSession.copy(sensorData = sensorData))
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            sensorCollector.stopCollection()
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(session?.name ?: "Sensor Monitor") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            color = MaterialTheme.colorScheme.background
        ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .verticalScroll(scrollState)
        ) {
            Text(
                text = "SciVera Architecture & Sensor Monitor",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Team Leader Foundation — Motion Sensors & Rule-Based Engine",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Hardware Availability Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(text = "Sensor Hardware Status", style = MaterialTheme.typography.titleMedium)
                    Text(text = "Accelerometer: ${if (sensorData.isAccelerometerAvailable) "Available ✓" else "Not Available ✗"}")
                    Text(text = "Gyroscope: ${if (sensorData.isGyroscopeAvailable) "Available ✓" else "Not Available ✗"}")
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Control Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (sensorData.isCollecting) {
                    Button(
                        onClick = { sensorCollector.stopCollection() },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Stop Sensors")
                    }
                } else {
                    Button(
                        onClick = { sensorCollector.startCollection() },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Start Sensors")
                    }
                }

                OutlinedButton(
                    onClick = {
                        val clearedSensorData = PhoneSensorData(
                            isAccelerometerAvailable = sensorCollector.isAccelerometerAvailable(),
                            isGyroscopeAvailable = sensorCollector.isGyroscopeAvailable(),
                            isCollecting = sensorData.isCollecting
                        )
                        sensorCollector.clearReadings()
                        manualMeasurements = emptyList()
                        assessment = null
                        if (session != null) {
                            onSessionUpdated(
                                session.copy(
                                    sensorData = clearedSensorData,
                                    manualMeasurements = emptyList(),
                                    assessment = null
                                )
                            )
                        }
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Clear Data")
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Live Motion Sensor Data
            val displayedSensorData = if (sensorData.sampleCount > 0) {
                sensorData
            } else {
                session?.sensorData ?: sensorData
            }
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(text = "Live Motion Readings", style = MaterialTheme.typography.titleMedium)
                    Text(text = "Accel Samples: ${displayedSensorData.accelerometerReadings.size}")
                    val latestAccel = displayedSensorData.accelerometerReadings.lastOrNull()
                    if (latestAccel != null) {
                        Text(
                            text = "Latest Accel (m/s²): X=%.2f, Y=%.2f, Z=%.2f".format(
                                latestAccel.x, latestAccel.y, latestAccel.z
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(text = "Gyro Samples: ${displayedSensorData.gyroscopeReadings.size}")
                    val latestGyro = displayedSensorData.gyroscopeReadings.lastOrNull()
                    if (latestGyro != null) {
                        Text(
                            text = "Latest Gyro (rad/s): X=%.2f, Y=%.2f, Z=%.2f".format(
                                latestGyro.x, latestGyro.y, latestGyro.z
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Subject Selector & Test Data Simulation
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(text = "Experiment Subject: ${selectedSubject.displayName}", style = MaterialTheme.typography.titleMedium)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        ExperimentSubject.entries.forEach { sub ->
                            if (sub == selectedSubject) {
                                Button(
                                    onClick = { selectedSubject = sub },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(sub.displayName, style = MaterialTheme.typography.labelSmall)
                                }
                            } else {
                                OutlinedButton(
                                    onClick = { selectedSubject = sub },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(sub.displayName, style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = {
                                val newValue = (10..100).random().toDouble() / 10.0
                                val unit = when (selectedSubject) {
                                    ExperimentSubject.PHYSICS -> "s"
                                    ExperimentSubject.CHEMISTRY -> "°C"
                                    ExperimentSubject.BIOLOGY -> "mm"
                                }
                                val newMeas = ManualMeasurement(
                                    parameterName = "${selectedSubject.displayName} Trial ${manualMeasurements.size + 1}",
                                    value = newValue,
                                    unit = unit
                                )
                                manualMeasurements = manualMeasurements + newMeas
                                if (session != null) {
                                    onSessionUpdated(session.copy(manualMeasurements = manualMeasurements))
                                }
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("+ Reading (${manualMeasurements.size})")
                        }

                        Button(
                            onClick = {
                                val currentSession = session ?: ExperimentSession(
                                    name = "Quick Sensor Test",
                                    subject = selectedSubject
                                )
                                val effectiveSensorData = if (sensorData.sampleCount > 0) {
                                    sensorData
                                } else {
                                    currentSession.sensorData
                                }
                                val sessionToValidate = currentSession.copy(
                                    subject = selectedSubject,
                                    sensorData = effectiveSensorData,
                                    manualMeasurements = manualMeasurements
                                )
                                val result = validationEngine.validateSession(sessionToValidate)
                                assessment = result
                                onSessionUpdated(sessionToValidate.copy(assessment = result))
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Validate")
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Validation Results Display
            assessment?.let { res ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = when (res.verdict) {
                            ReliabilityVerdict.VALID -> MaterialTheme.colorScheme.primaryContainer
                            ReliabilityVerdict.REPEAT -> MaterialTheme.colorScheme.tertiaryContainer
                            ReliabilityVerdict.INCONCLUSIVE -> MaterialTheme.colorScheme.errorContainer
                        }
                    )
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "Verdict: ${res.verdict.displayName} (${res.scorePercentage}%)",
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(text = res.summaryExplanation, style = MaterialTheme.typography.bodyMedium)

                        if (res.issues.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(text = "Detected Issues:", style = MaterialTheme.typography.labelLarge)
                            res.issues.forEach { issue ->
                                Text(text = "• [${issue.severity}] ${issue.description}", style = MaterialTheme.typography.bodySmall)
                            }
                        }

                        if (res.recommendations.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(text = "Recommendations:", style = MaterialTheme.typography.labelLarge)
                            res.recommendations.forEach { rec ->
                                Text(text = "• $rec", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }
        }
        }
    }
}
