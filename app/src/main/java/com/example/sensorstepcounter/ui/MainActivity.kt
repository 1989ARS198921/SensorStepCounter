// ui/MainActivity.kt

package com.example.sensorstepcounter.ui

import android.Manifest
import android.bluetooth.BluetoothAdapter
import android.content.Intent
import android.content.pm.PackageManager
import android.net.wifi.ScanResult
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.example.sensorstepcounter.R
import com.example.sensorstepcounter.bluetooth.BluetoothDataListener
import com.example.sensorstepcounter.bluetooth.BluetoothManager
import com.example.sensorstepcounter.sensors.SensorDataListener
import com.example.sensorstepcounter.sensors.SensorDataLogger
import com.example.sensorstepcounter.sensors.SensorManagerWrapper
import com.example.sensorstepcounter.utils.PermissionHelper
import com.example.sensorstepcounter.wifi.WifiDataListener
import com.example.sensorstepcounter.wifi.WifiManagerWrapper
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet

class MainActivity : AppCompatActivity(), SensorDataListener, BluetoothDataListener, WifiDataListener {

    private lateinit var sensorManager: SensorManagerWrapper
    private lateinit var sensorLogger: SensorDataLogger
    private lateinit var bluetoothManager: BluetoothManager
    private lateinit var wifiManager: WifiManagerWrapper
    private lateinit var permissionHelper: PermissionHelper

    // UI
    private lateinit var tvSteps: TextView
    private lateinit var tvAccelerometer: TextView
    private lateinit var tvGyroscope: TextView
    private lateinit var tvMagneticField: TextView
    private lateinit var tvLight: TextView
    private lateinit var tvBluetoothStatus: TextView
    private lateinit var tvWifiStatus: TextView
    private lateinit var tvBluetoothDevices: TextView
    private lateinit var tvWifiNetworks: TextView
    private lateinit var chart: LineChart
    private lateinit var btnEnableBluetooth: Button
    private lateinit var btnScanBluetooth: Button // ✅ Добавлено
    private lateinit var btnScanWifi: Button
    private lateinit var btnEnableWifi: Button

    private var stepCount = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        initManagers()
        initViews()
        setupClickListeners()
        setupPermissions()
        sensorManager.startListening()
        updateBluetoothStatus()
        updateWifiStatus()
    }

    private fun initManagers() {
        sensorManager = SensorManagerWrapper(this)
        sensorLogger = SensorDataLogger(this)
        bluetoothManager = BluetoothManager(this)
        wifiManager = WifiManagerWrapper(this)
        permissionHelper = PermissionHelper(this, this)
        sensorManager.setListener(this)
        bluetoothManager.setListener(this)
        wifiManager.setListener(this)
    }

    private fun initViews() {
        tvSteps = findViewById(R.id.tvSteps)
        tvAccelerometer = findViewById(R.id.tvAccelerometer)
        tvGyroscope = findViewById(R.id.tvGyroscope)
        tvMagneticField = findViewById(R.id.tvMagneticField)
        tvLight = findViewById(R.id.tvLight)
        tvBluetoothStatus = findViewById(R.id.tvBluetoothStatus)
        tvWifiStatus = findViewById(R.id.tvWifiStatus)
        tvBluetoothDevices = findViewById(R.id.tvBluetoothDevices)
        tvWifiNetworks = findViewById(R.id.tvWifiNetworks)
        chart = findViewById(R.id.chartAccelerometer)
        btnEnableBluetooth = findViewById(R.id.btnEnableBluetooth)
        btnScanBluetooth = findViewById(R.id.btnScanBluetooth) // ✅ Добавлено
        btnScanWifi = findViewById(R.id.btnScanWifi)
        btnEnableWifi = findViewById(R.id.btnEnableWifi)
    }

    private fun setupClickListeners() {
        btnEnableBluetooth.setOnClickListener {
            if (bluetoothManager.isSupported()) {
                if (bluetoothManager.isEnabled()) {
                    if (ContextCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_ADMIN) == PackageManager.PERMISSION_GRANTED) {
                        bluetoothManager.disable()
                        tvBluetoothStatus.text = "Bluetooth: выключен"
                    } else {
                        Toast.makeText(this, "Нет разрешения на отключение Bluetooth", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    val enableBtIntent = Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE)
                    startActivity(enableBtIntent)
                    tvBluetoothStatus.text = "Bluetooth: включается..."
                }
            } else {
                tvBluetoothStatus.text = "Bluetooth: не поддерживается"
            }
        }

        btnScanBluetooth.setOnClickListener { // ✅ Добавлено
            bluetoothManager.startDiscovery()
        }

        btnScanWifi.setOnClickListener {
            wifiManager.startScan()
        }

        btnEnableWifi.setOnClickListener {
            val isEnabled = wifiManager.isWifiEnabled()
            wifiManager.setWifiEnabled(!isEnabled)
            tvWifiStatus.text = if (isEnabled) "Wi-Fi: выключен" else "Wi-Fi: включается..."
        }
    }

    private fun setupPermissions() {
        permissionHelper.requestPermissions(100)
    }

    private fun updateBluetoothStatus() {
        if (bluetoothManager.isSupported()) {
            tvBluetoothStatus.text = if (bluetoothManager.isEnabled()) "Bluetooth: вкл" else "Bluetooth: выкл"
        } else {
            tvBluetoothStatus.text = "Bluetooth: не поддерживается"
        }
    }

    private fun updateWifiStatus() {
        tvWifiStatus.text = if (wifiManager.isWifiEnabled()) "Wi-Fi: вкл" else "Wi-Fi: выкл"
    }

    // BluetoothDataListener
    override fun onBluetoothDeviceFound(name: String, address: String) {
        val currentText = tvBluetoothDevices.text.toString()
        val newText = if (currentText == "Bluetooth: нет данных") {
            "$name ($address)"
        } else {
            "$currentText\n$name ($address)"
        }
        tvBluetoothDevices.text = newText
    }

    // WifiDataListener
    override fun onWifiNetworksFound(networks: List<ScanResult>) {
        val wifiList = networks.map { "${it.SSID} (${it.level} dBm)" }.joinToString("\n")
        tvWifiNetworks.text = if (wifiList.isEmpty()) "Wi-Fi: нет сетей" else wifiList
    }

    // SensorDataListener
    override fun onStepDetected() {
        stepCount++
        tvSteps.text = "Шаги: $stepCount"
        sensorLogger.logData("Step Detector", "Step: $stepCount")
    }

    override fun onStepCountChanged(steps: Int) {
        stepCount = steps
        tvSteps.text = "Шаги: $stepCount"
        sensorLogger.logData("Step Counter", "Total Steps: $stepCount")
    }

    override fun onAccelerometerChanged(x: Float, y: Float, z: Float) {
        tvAccelerometer.text = "Акселерометр: X:${x.toInt()}, Y:${y.toInt()}, Z:${z.toInt()}"
        sensorLogger.logData("Accelerometer", "X: $x, Y: $y, Z: $z")

        val entry = Entry(System.currentTimeMillis().toFloat(), x)
        val dataSet = LineDataSet(listOf(entry), "X")
        chart.data = LineData(dataSet)
        chart.notifyDataSetChanged()
        chart.invalidate()
    }

    override fun onGyroscopeChanged(x: Float, y: Float, z: Float) {
        tvGyroscope.text = "Гироскоп: X:${x.toInt()}, Y:${y.toInt()}, Z:${z.toInt()}"
        sensorLogger.logData("Gyroscope", "X: $x, Y: $y, Z: $z")
    }

    override fun onMagneticFieldChanged(x: Float, y: Float, z: Float) {
        tvMagneticField.text = "Магнитометр: X:${x.toInt()}, Y:${y.toInt()}, Z:${z.toInt()}"
        sensorLogger.logData("Magnetic Field", "X: $x, Y: $y, Z: $z")
    }

    override fun onLightChanged(lux: Float) {
        tvLight.text = "Свет: ${lux.toInt()} lux"
        sensorLogger.logData("Light", "Lux: $lux")
    }

    override fun onDestroy() {
        super.onDestroy()
        sensorManager.stopListening()
        bluetoothManager.stopDiscovery()
    }
}