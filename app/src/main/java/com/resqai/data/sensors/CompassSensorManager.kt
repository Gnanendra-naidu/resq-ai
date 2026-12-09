package com.resqai.data.sensors

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.sqrt

enum class CompassCalibrationState(val label: String) {
    UNAVAILABLE("Sensor Unavailable"),
    NEEDS_CALIBRATION("Low Accuracy — Move phone in figure-8"),
    MEDIUM("Medium Accuracy"),
    HIGH("Calibrated (High Accuracy)")
}

data class CompassSensorState(
    val isSensorAvailable: Boolean = false,
    val azimuthDegrees: Float? = null,
    val calibrationState: CompassCalibrationState = CompassCalibrationState.UNAVAILABLE,
    val magneticFieldMicroTesla: Float? = null,
    val magneticInterferenceWarning: Boolean = false,
    val sensorSource: String = "None"
)

/**
 * Native Android digital compass using Orientation / RotationVector / Accelerometer + Magnetometer.
 * Never generates synthetic or random compass headings when hardware sensors are unavailable.
 */
class CompassSensorManager(context: Context) : SensorEventListener {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val rotationSensor: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
    private val accelerometer: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    private val magnetometer: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

    private val _state = MutableStateFlow(inspectAvailability())
    val state: StateFlow<CompassSensorState> = _state.asStateFlow()

    private val gravity = FloatArray(3)
    private val geomagnetic = FloatArray(3)
    private var hasGravity = false
    private var hasGeomagnetic = false
    private var smoothedAzimuth: Float? = null

    private fun inspectAvailability(): CompassSensorState {
        val available = rotationSensor != null || (accelerometer != null && magnetometer != null)
        return CompassSensorState(
            isSensorAvailable = available,
            calibrationState = if (available) CompassCalibrationState.MEDIUM else CompassCalibrationState.UNAVAILABLE,
            sensorSource = when {
                rotationSensor != null -> "Rotation Vector Sensor"
                accelerometer != null && magnetometer != null -> "Accelerometer + Magnetometer"
                else -> "Hardware Compass Sensor Unavailable"
            }
        )
    }

    fun start() {
        if (rotationSensor != null) {
            sensorManager.registerListener(this, rotationSensor, SensorManager.SENSOR_DELAY_UI)
        } else if (accelerometer != null && magnetometer != null) {
            sensorManager.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_UI)
            sensorManager.registerListener(this, magnetometer, SensorManager.SENSOR_DELAY_UI)
        }
        if (magnetometer != null && rotationSensor != null) {
            // Also observe magnetic field magnitude to detect metallic/electromagnetic interference
            sensorManager.registerListener(this, magnetometer, SensorManager.SENSOR_DELAY_UI)
        }
    }

    fun stop() {
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent) {
        when (event.sensor.type) {
            Sensor.TYPE_ROTATION_VECTOR -> {
                val rotationMatrix = FloatArray(9)
                val orientation = FloatArray(3)
                SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
                SensorManager.getOrientation(rotationMatrix, orientation)
                val deg = ((Math.toDegrees(orientation[0].toDouble()).toFloat()) + 360f) % 360f
                publishAzimuth(deg)
            }
            Sensor.TYPE_ACCELEROMETER -> {
                lowPassFilter(event.values, gravity)
                hasGravity = true
                if (rotationSensor == null && hasGeomagnetic) {
                    computeFallbackOrientation()
                }
            }
            Sensor.TYPE_MAGNETIC_FIELD -> {
                lowPassFilter(event.values, geomagnetic)
                hasGeomagnetic = true
                val mag = sqrt(
                    event.values[0] * event.values[0] +
                        event.values[1] * event.values[1] +
                        event.values[2] * event.values[2]
                )
                val interference = mag < 20f || mag > 68f
                _state.value = _state.value.copy(
                    magneticFieldMicroTesla = mag,
                    magneticInterferenceWarning = interference
                )
                if (rotationSensor == null && hasGravity) {
                    computeFallbackOrientation()
                }
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor, accuracy: Int) {
        if (sensor.type == Sensor.TYPE_MAGNETIC_FIELD || sensor.type == Sensor.TYPE_ROTATION_VECTOR) {
            val cal = when (accuracy) {
                SensorManager.SENSOR_STATUS_ACCURACY_HIGH -> CompassCalibrationState.HIGH
                SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM -> CompassCalibrationState.MEDIUM
                else -> CompassCalibrationState.NEEDS_CALIBRATION
            }
            _state.value = _state.value.copy(calibrationState = cal)
        }
    }

    private fun computeFallbackOrientation() {
        val r = FloatArray(9)
        val i = FloatArray(9)
        if (SensorManager.getRotationMatrix(r, i, gravity, geomagnetic)) {
            val orientation = FloatArray(3)
            SensorManager.getOrientation(r, orientation)
            val deg = ((Math.toDegrees(orientation[0].toDouble()).toFloat()) + 360f) % 360f
            publishAzimuth(deg)
        }
    }

    private fun publishAzimuth(rawDeg: Float) {
        val prev = smoothedAzimuth
        val filtered = if (prev == null) {
            rawDeg
        } else {
            // Shortest angular delta interpolation to avoid 359->0 wrap jitter
            var delta = rawDeg - prev
            if (delta > 180f) delta -= 360f
            if (delta < -180f) delta += 360f
            ((prev + 0.22f * delta) + 360f) % 360f
        }
        smoothedAzimuth = filtered
        _state.value = _state.value.copy(
            isSensorAvailable = true,
            azimuthDegrees = filtered
        )
    }

    private fun lowPassFilter(input: FloatArray, output: FloatArray) {
        val alpha = 0.25f
        for (idx in 0..2) {
            output[idx] = output[idx] + alpha * (input[idx] - output[idx])
        }
    }
}
