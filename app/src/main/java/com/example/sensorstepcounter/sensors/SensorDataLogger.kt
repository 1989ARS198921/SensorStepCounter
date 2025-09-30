// sensors/SensorDataLogger.kt

package com.example.sensorstepcounter.sensors

import android.content.Context
import java.io.File
import java.io.FileWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class SensorDataLogger(private val context: Context) {

    private val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())

    fun logData(sensorType: String,  data:String) {
        val fileName = "sensor_data.txt"
        val file = File(context.filesDir, fileName)
        val timestamp = dateFormat.format(Date())
        val logEntry = "$timestamp | $sensorType | $data\n"
        FileWriter(file, true).use {
            it.write(logEntry)
        }
    }
}