// bluetooth/BluetoothManager.kt

package com.example.sensorstepcounter.bluetooth

import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.widget.Toast
import androidx.core.content.ContextCompat
import android.Manifest

class BluetoothManager(private val context: Context) {

    private val bluetoothAdapter: BluetoothAdapter? = BluetoothAdapter.getDefaultAdapter()
    private var listener: BluetoothDataListener? = null

    fun setListener(listener: BluetoothDataListener) {
        this.listener = listener
    }

    fun isSupported(): Boolean = bluetoothAdapter != null

    fun isEnabled(): Boolean = bluetoothAdapter?.isEnabled == true

    fun enable() {
        // Вызов Intent теперь в MainActivity
    }

    fun disable() {
        if (bluetoothAdapter != null && bluetoothAdapter.isEnabled) {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_ADMIN) == android.content.pm.PackageManager.PERMISSION_GRANTED) {
                bluetoothAdapter.disable()
            } else {
                Toast.makeText(context, "Нет разрешения на отключение Bluetooth", Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun startDiscovery() {
        if (bluetoothAdapter != null && bluetoothAdapter.isEnabled) {
            val permission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                Manifest.permission.BLUETOOTH_SCAN
            } else {
                Manifest.permission.ACCESS_FINE_LOCATION
            }

            if (ContextCompat.checkSelfPermission(context, permission) == android.content.pm.PackageManager.PERMISSION_GRANTED) {
                // Регистрируем BroadcastReceiver
                val filter = IntentFilter(BluetoothDevice.ACTION_FOUND)
                context.registerReceiver(bluetoothReceiver, filter)

                bluetoothAdapter.startDiscovery()
                Toast.makeText(context, "Поиск Bluetooth устройств запущен", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(context, "Нет разрешения на поиск Bluetooth устройств", Toast.LENGTH_SHORT).show()
            }
        } else {
            Toast.makeText(context, "Bluetooth выключен", Toast.LENGTH_SHORT).show()
        }
    }

    private val bluetoothReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            val action = intent.action
            if (BluetoothDevice.ACTION_FOUND == action) {
                val device: BluetoothDevice? = intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE)
                val deviceName = device?.name ?: "Неизвестное устройство"
                val deviceAddress = device?.address ?: "Неизвестный адрес"
                listener?.onBluetoothDeviceFound(deviceName, deviceAddress)
            }
        }
    }

    fun stopDiscovery() {
        bluetoothAdapter?.cancelDiscovery()
        try {
            context.unregisterReceiver(bluetoothReceiver)
        } catch (e: IllegalArgumentException) {
            // Receiver не был зарегистрирован
        }
    }
}

interface BluetoothDataListener {
    fun onBluetoothDeviceFound(name: String, address: String)
}