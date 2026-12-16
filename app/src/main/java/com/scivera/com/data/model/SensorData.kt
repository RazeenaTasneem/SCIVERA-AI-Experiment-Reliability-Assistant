package com.scivera.com.data.model

import kotlin.math.sqrt

/**
 * Represents a single 3-axis reading from a motion sensor.
 * Acceleration is measured in m/s²; Angular velocity is measured in rad/s.
 * [timestampNs] is the primary hardware timestamp from SensorEvent.timestamp (nanoseconds since boot).
 * [timestampMs] is the converted millisecond timestamp for sampling interval calculations.
 * [wallClockTimeMs] is System.currentTimeMillis() stored separately for reporting.
 */
data class SensorReading(
    val x: Float,
    val y: Float,
    val z: Float,
    val timestampNs: Long = 0L,
    val timestampMs: Long = timestampNs / 1_000_000L,
    val wallClockTimeMs: Long = System.currentTimeMillis()
)

/**
 * Aggregated motion sensor snapshot collected during an experiment session.
 */
data class PhoneSensorData(
    val accelerometerReadings: List<SensorReading> = emptyList(),
    val gyroscopeReadings: List<SensorReading> = emptyList(),
    val isAccelerometerAvailable: Boolean = true,
    val isGyroscopeAvailable: Boolean = true,
    val isCollecting: Boolean = false
) {
    val sampleCount: Int
        get() = accelerometerReadings.size + gyroscopeReadings.size

    val maxAccelerometerMagnitude: Float
        get() = accelerometerReadings.maxOfOrNull { r ->
            sqrt(r.x * r.x + r.y * r.y + r.z * r.z)
        } ?: 0f

    val maxGyroscopeMagnitude: Float
        get() = gyroscopeReadings.maxOfOrNull { r ->
            sqrt(r.x * r.x + r.y * r.y + r.z * r.z)
        } ?: 0f
}
