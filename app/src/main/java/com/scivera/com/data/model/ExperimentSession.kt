package com.scivera.com.data.model

import java.util.UUID

/**
 * Core shared data model representing an entire science experiment observation session.
 */
data class ExperimentSession(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val subject: ExperimentSubject,
    val startTimeMs: Long = System.currentTimeMillis(),
    val setupImages: List<ImageReference> = emptyList(),
    val instrumentImages: List<ImageReference> = emptyList(),
    val sensorData: PhoneSensorData = PhoneSensorData(),
    val manualMeasurements: List<ManualMeasurement> = emptyList(),
    val observations: List<String> = emptyList(),
    val locationNotes: String? = null,
    val assessment: ReliabilityAssessment? = null
)
