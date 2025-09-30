// wifi/WifiManager.kt

package com.example.sensorstepcounter.wifi

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.wifi.ScanResult
import android.net.wifi.WifiManager
import android.os.Build
import android.widget.Toast
import androidx.core.content.ContextCompat
import android.Manifest

class WifiManagerWrapper(private val context: Context) {

    private val wifiManager: WifiManager = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
    private var listener: WifiDataListener? = null

    fun setListener(listener: WifiDataListener) {
        this.listener = listener
    }

    fun isWifiEnabled(): Boolean = wifiManager.isWifiEnabled

    fun setWifiEnabled(enabled: Boolean) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            Toast.makeText(context, "Невозможно включить Wi-Fi программно на Android 10+", Toast.LENGTH_SHORT).show()
        } else {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.CHANGE_WIFI_STATE) == android.content.pm.PackageManager.PERMISSION_GRANTED) {
                wifiManager.setWifiEnabled(enabled)
            } else {
                Toast.makeText(context, "Нет разрешения на изменение состояния Wi-Fi", Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun startScan() {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == android.content.pm.PackageManager.PERMISSION_GRANTED) {
            // Регистрируем BroadcastReceiver
            val filter = IntentFilter(android.net.wifi.WifiManager.SCAN_RESULTS_AVAILABLE_ACTION)
            context.registerReceiver(wifiReceiver, filter)

            wifiManager.startScan()
            Toast.makeText(context, "Сканирование Wi-Fi запущено", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(context, "Нет разрешения на сканирование Wi-Fi", Toast.LENGTH_SHORT).show()
        }
    }

    private val wifiReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            val results: List<ScanResult> = wifiManager.scanResults
            listener?.onWifiNetworksFound(results)
        }
    }
}

interface WifiDataListener {
    fun onWifiNetworksFound(networks: List<ScanResult>)
}