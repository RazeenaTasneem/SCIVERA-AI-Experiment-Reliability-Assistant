package com.scivera.com.domain.sensor

import com.scivera.com.data.model.PhoneSensorData
import kotlinx.coroutines.flow.StateFlow

/**
 * Interface contract for managing phone accelerometer & gyroscope sensor collection.
 */
interface SensorCollector {
    val sensorData: StateFlow<PhoneSensorData>
    fun isAccelerometerAvailable(): Boolean
    fun isGyroscopeAvailable(): Boolean
    fun startCollection(samplingRateDelayUs: Int = 50000)
    fun stopCollection()
    fun clearReadings()
}
