package com.scivera.com.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.scivera.com.data.model.ExperimentSession
import com.scivera.com.data.model.ExperimentSubject
import com.scivera.com.data.model.IssueSeverity
import com.scivera.com.data.model.ReliabilityAssessment
import com.scivera.com.data.model.ReliabilityVerdict
import com.scivera.com.domain.validation.RuleBasedValidationEngine

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportScreen(
    session: ExperimentSession?,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val validationEngine = remember { RuleBasedValidationEngine() }
    val currentSession = session ?: ExperimentSession(
        name = "Sample Experiment",
        subject = ExperimentSubject.PHYSICS
    )
    val assessment = remember(currentSession) {
        currentSession.assessment ?: validationEngine.validateSession(currentSession)
    }

    val verdictColor = when (assessment.verdict) {
        ReliabilityVerdict.VALID -> MaterialTheme.colorScheme.primaryContainer
        ReliabilityVerdict.REPEAT -> MaterialTheme.colorScheme.tertiaryContainer
        ReliabilityVerdict.INCONCLUSIVE -> MaterialTheme.colorScheme.errorContainer
    }

    val verdictTextColor = when (assessment.verdict) {
        ReliabilityVerdict.VALID -> MaterialTheme.colorScheme.onPrimaryContainer
        ReliabilityVerdict.REPEAT -> MaterialTheme.colorScheme.onTertiaryContainer
        ReliabilityVerdict.INCONCLUSIVE -> MaterialTheme.colorScheme.onErrorContainer
    }

    val verdictIcon = when (assessment.verdict) {
        ReliabilityVerdict.VALID -> Icons.Default.CheckCircle
        ReliabilityVerdict.REPEAT -> Icons.Default.Warning
        ReliabilityVerdict.INCONCLUSIVE -> Icons.Default.Error
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("Reliability Report") },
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
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(16.dp)
        ) {
            // Experiment Header Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = currentSession.name,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Subject: ${currentSession.subject.displayName}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Verdict Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = verdictColor)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = verdictIcon,
                                contentDescription = null,
                                tint = verdictTextColor,
                                modifier = Modifier.padding(end = 4.dp)
                            )
                            Column {
                                Text(
                                    text = "Verdict: ${assessment.verdict.displayName}",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = verdictTextColor
                                )
                                Text(
                                    text = "Confidence Score: ${assessment.scorePercentage}%",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = verdictTextColor
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = assessment.summaryExplanation,
                            style = MaterialTheme.typography.bodyMedium,
                            color = verdictTextColor
                        )
                    }
                }
            }

            // Issues Identified Section
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Issues Identified (${assessment.issues.size})",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        if (assessment.issues.isEmpty()) {
                            Text(
                                text = "No experimental issues detected. Great measurement reliability!",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            assessment.issues.forEach { issue ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "• ${issue.description}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Surface(
                                        color = if (issue.severity == IssueSeverity.ERROR) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.tertiaryContainer,
                                        shape = MaterialTheme.shapes.small
                                    ) {
                                        Text(
                                            text = issue.severity.name,
                                            style = MaterialTheme.typography.labelSmall,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Recommendations Section
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Recommendations",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        if (assessment.recommendations.isEmpty()) {
                            Text(
                                text = "Follow standard laboratory procedures and maintain apparatus stability.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            assessment.recommendations.forEach { rec ->
                                Text(
                                    text = "• $rec",
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.padding(vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Session Summary Metrics Section
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Session Data Summary",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(text = "• Setup Photographs: ${currentSession.setupImages.size}")
                        Text(text = "• Manual Measurements: ${currentSession.manualMeasurements.size}")
                        Text(text = "• Observations Recorded: ${currentSession.observations.size}")
                        Text(text = "• Motion Sensor Samples: ${currentSession.sensorData.sampleCount}")
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}
