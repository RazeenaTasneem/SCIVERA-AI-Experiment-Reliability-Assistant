package com.scivera.com.domain.sensor

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import com.scivera.com.data.model.PhoneSensorData
import com.scivera.com.data.model.SensorReading
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Android SensorManager implementation for collecting hardware accelerometer and gyroscope readings.
 * Uses SensorEvent.timestamp (nanoseconds since boot) as primary hardware timestamp.
 */
class AndroidSensorCollector(context: Context) : SensorCollector, SensorEventListener {

    private val sensorManager: SensorManager? =
        context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager

    private val accelerometer: Sensor? =
        sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

    private val gyroscope: Sensor? =
        sensorManager?.getDefaultSensor(Sensor.TYPE_GYROSCOPE)

    private val _sensorData = MutableStateFlow(
        PhoneSensorData(
            isAccelerometerAvailable = accelerometer != null,
            isGyroscopeAvailable = gyroscope != null
        )
    )
    override val sensorData: StateFlow<PhoneSensorData> = _sensorData.asStateFlow()

    private var isListening = false

    override fun isAccelerometerAvailable(): Boolean = accelerometer != null

    override fun isGyroscopeAvailable(): Boolean = gyroscope != null

    override fun startCollection(samplingRateDelayUs: Int) {
        if (isListening || sensorManager == null) return

        accelerometer?.let {
            sensorManager.registerListener(this, it, samplingRateDelayUs)
        }
        gyroscope?.let {
            sensorManager.registerListener(this, it, samplingRateDelayUs)
        }
        isListening = true
        _sensorData.update { it.copy(isCollecting = true) }
    }

    override fun stopCollection() {
        if (!isListening || sensorManager == null) return

        sensorManager.unregisterListener(this)
        isListening = false
        _sensorData.update { it.copy(isCollecting = false) }
    }

    override fun clearReadings() {
        _sensorData.update {
            it.copy(
                accelerometerReadings = emptyList(),
                gyroscopeReadings = emptyList()
            )
        }
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event == null || !isListening) return

        val hardwareTimestampNs = event.timestamp
        val reading = SensorReading(
            x = event.values.getOrElse(0) { 0f },
            y = event.values.getOrElse(1) { 0f },
            z = event.values.getOrElse(2) { 0f },
            timestampNs = hardwareTimestampNs,
            timestampMs = hardwareTimestampNs / 1_000_000L,
            wallClockTimeMs = System.currentTimeMillis()
        )

        _sensorData.update { current ->
            when (event.sensor.type) {
                Sensor.TYPE_ACCELEROMETER -> {
                    current.copy(
                        accelerometerReadings = current.accelerometerReadings + reading
                    )
                }
                Sensor.TYPE_GYROSCOPE -> {
                    current.copy(
                        gyroscopeReadings = current.gyroscopeReadings + reading
                    )
                }
                else -> current
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        // No-op for general observation collection
    }
}
