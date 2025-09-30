// sensors/SensorManagerWrapper.kt

package com.example.sensorstepcounter.sensors

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.hardware.SensorManager.SENSOR_DELAY_UI
import android.util.Log

class SensorManagerWrapper(context: Context) : SensorEventListener {

    private val sensorManager: SensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager

    private var stepSensor: Sensor? = null
    private var accelerometer: Sensor? = null
    private var gyroscope: Sensor? = null
    private var magneticField: Sensor? = null
    private var lightSensor: Sensor? = null

    // Слушатель
    private var listener: SensorDataListener? = null

    fun setListener(listener: SensorDataListener) {
        this.listener = listener
    }

    fun startListening() {
        stepSensor = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_DETECTOR)
            ?: sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)

        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        gyroscope = sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE)
        magneticField = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)
        lightSensor = sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT)

        stepSensor?.let { sensorManager.registerListener(this, it, SENSOR_DELAY_UI) }
        accelerometer?.let { sensorManager.registerListener(this, it, SENSOR_DELAY_UI) }
        gyroscope?.let { sensorManager.registerListener(this, it, SENSOR_DELAY_UI) }
        magneticField?.let { sensorManager.registerListener(this, it, SENSOR_DELAY_UI) }
        lightSensor?.let { sensorManager.registerListener(this, it, SENSOR_DELAY_UI) }
    }

    fun stopListening() {
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent?) {
        event?.let {
            when (it.sensor.type) {
                Sensor.TYPE_STEP_DETECTOR -> listener?.onStepDetected()
                Sensor.TYPE_STEP_COUNTER -> listener?.onStepCountChanged(it.values[0].toInt())
                Sensor.TYPE_ACCELEROMETER -> listener?.onAccelerometerChanged(it.values[0], it.values[1], it.values[2])
                Sensor.TYPE_GYROSCOPE -> listener?.onGyroscopeChanged(it.values[0], it.values[1], it.values[2])
                Sensor.TYPE_MAGNETIC_FIELD -> listener?.onMagneticFieldChanged(it.values[0], it.values[1], it.values[2])
                Sensor.TYPE_LIGHT -> listener?.onLightChanged(it.values[0])
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        // Не используется
    }
}

interface SensorDataListener {
    fun onStepDetected()
    fun onStepCountChanged(steps: Int)
    fun onAccelerometerChanged(x: Float, y: Float, z: Float)
    fun onGyroscopeChanged(x: Float, y: Float, z: Float)
    fun onMagneticFieldChanged(x: Float, y: Float, z: Float)
    fun onLightChanged(lux: Float)
}