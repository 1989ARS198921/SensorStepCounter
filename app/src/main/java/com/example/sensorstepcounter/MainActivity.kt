package com.example.sensorstepcounter

import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import java.io.File
import java.io.FileWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity(), SensorEventListener {

    private lateinit var sensorManager: SensorManager

    // Датчики
    private var stepSensor: Sensor? = null
    private var accelerometer: Sensor? = null
    private var gyroscope: Sensor? = null
    private var magneticField: Sensor? = null
    private var lightSensor: Sensor? = null

    // Счётчики и значения
    private var stepCount = 0

    // UI
    private lateinit var tvSteps: TextView
    private lateinit var tvSensorStatus: TextView
    private lateinit var tvAccelerometer: TextView
    private lateinit var tvGyroscope: TextView
    private lateinit var tvMagneticField: TextView
    private lateinit var tvLight: TextView
    private lateinit var tvCompass: TextView
    private lateinit var chart: LineChart
    private lateinit var btnCalibrate: Button

    // Для компаса
    private val accelerometerReading = FloatArray(3)
    private val magnetometerReading = FloatArray(3)
    private val rotationMatrix = FloatArray(9)
    private val orientationValues = FloatArray(3)

    // Для графика
    private var chartEntries = mutableListOf<Entry>()
    private var entryIndex = 0f

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvSteps = findViewById(R.id.tvSteps)
        tvSensorStatus = findViewById(R.id.tvSensorStatus)
        tvAccelerometer = findViewById(R.id.tvAccelerometer)
        tvGyroscope = findViewById(R.id.tvGyroscope)
        tvMagneticField = findViewById(R.id.tvMagneticField)
        tvLight = findViewById(R.id.tvLight)
        tvCompass = findViewById(R.id.tvCompass)
        chart = findViewById(R.id.chartAccelerometer)
        btnCalibrate = findViewById(R.id.btnCalibrate)

        sensorManager = getSystemService(SENSOR_SERVICE) as SensorManager

        // Инициализация датчиков
        stepSensor = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_DETECTOR)
            ?: sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)

        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        gyroscope = sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE)
        magneticField = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)
        lightSensor = sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT)

        // Регистрация слушателей
        if (stepSensor != null) {
            sensorManager.registerListener(this, stepSensor, SensorManager.SENSOR_DELAY_UI)
            tvSensorStatus.text = if (stepSensor?.type == Sensor.TYPE_STEP_DETECTOR) "TYPE_STEP_DETECTOR" else "TYPE_STEP_COUNTER"
        } else {
            tvSensorStatus.text = "Шаги: датчик не найден"
        }

        accelerometer?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
        }

        gyroscope?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
        }

        magneticField?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
        }

        lightSensor?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
        }

        // Кнопка калибровки
        btnCalibrate.setOnClickListener {
            accelerometerReading.fill(0f)
            magnetometerReading.fill(0f)
            chartEntries.clear()
            chart.clear()
            chart.invalidate()
        }
    }

    override fun onSensorChanged(event: SensorEvent?) {
        event?.let {
            when (it.sensor.type) {
                Sensor.TYPE_STEP_DETECTOR -> {
                    stepCount++
                    tvSteps.text = "Шаги: $stepCount"
                    logSensorData("Step Detector", "Step: $stepCount")
                }
                Sensor.TYPE_STEP_COUNTER -> {
                    stepCount = it.values[0].toInt()
                    tvSteps.text = "Шаги: $stepCount"
                    logSensorData("Step Counter", "Total Steps: $stepCount")
                }
                Sensor.TYPE_ACCELEROMETER -> {
                    System.arraycopy(it.values, 0, accelerometerReading, 0, accelerometerReading.size)
                    val x = it.values[0]
                    val y = it.values[1]
                    val z = it.values[2]
                    tvAccelerometer.text = "Акселерометр: X:${x.toInt()}, Y:${y.toInt()}, Z:${z.toInt()}"
                    logSensorData("Accelerometer", "X: $x, Y: $y, Z: $z")

                    // Обновляем график
                    chartEntries.add(Entry(entryIndex++, x))
                    if (chartEntries.size > 100) chartEntries.removeAt(0)

                    val dataSet = LineDataSet(chartEntries, "X")
                    dataSet.color = android.R.color.holo_blue_light
                    dataSet.setCircleColor(android.R.color.holo_blue_dark)
                    chart.data = LineData(dataSet)
                    chart.notifyDataSetChanged()
                    chart.invalidate()
                }
                Sensor.TYPE_GYROSCOPE -> {
                    val x = it.values[0]
                    val y = it.values[1]
                    val z = it.values[2]
                    tvGyroscope.text = "Гироскоп: X:${x.toInt()}, Y:${y.toInt()}, Z:${z.toInt()}"
                    logSensorData("Gyroscope", "X: $x, Y: $y, Z: $z")
                }
                Sensor.TYPE_MAGNETIC_FIELD -> {
                    System.arraycopy(it.values, 0, magnetometerReading, 0, magnetometerReading.size)
                    val x = it.values[0]
                    val y = it.values[1]
                    val z = it.values[2]
                    tvMagneticField.text = "Магнитометр: X:${x.toInt()}, Y:${y.toInt()}, Z:${z.toInt()}"
                    logSensorData("Magnetic Field", "X: $x, Y: $y, Z: $z")
                }
                Sensor.TYPE_LIGHT -> {
                    val lux = it.values[0]
                    tvLight.text = "Свет: ${lux.toInt()} lux"
                    logSensorData("Light", "Lux: $lux")
                }
            }
            updateCompass()
        }
    }

    private fun updateCompass() {
        if (SensorManager.getRotationMatrix(rotationMatrix, null, accelerometerReading, magnetometerReading)) {
            SensorManager.getOrientation(rotationMatrix, orientationValues)
            val azimuthInRadians = orientationValues[0]
            val azimuthInDegrees = ((Math.toDegrees(azimuthInRadians.toDouble()) + 360) % 360).toFloat()
            tvCompass.text = "Компас: ${azimuthInDegrees.toInt()}°"
        }
    }

    private fun logSensorData(sensorType: String, data: String) {
        val fileName = "sensor_data.txt"
        val file = File(filesDir, fileName)
        val timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
        val logEntry = "$timestamp | $sensorType | $data\n"
        FileWriter(file, true).apply {
            write(logEntry)
            flush()
            close()
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        // Не используется
    }

    override fun onDestroy() {
        super.onDestroy()
        sensorManager.unregisterListener(this)
    }
}