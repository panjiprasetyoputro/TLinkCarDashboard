package com.toyota.tlinkdashboard.util

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.BatteryManager
import android.telephony.TelephonyManager
import com.toyota.tlinkdashboard.data.model.DeviceStatus
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

class DeviceStatusMonitor(private val context: Context) {

    fun observeDeviceStatus(): Flow<DeviceStatus> = callbackFlow {
        fun readCurrent(): DeviceStatus {
            val batteryIntent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
            val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
            val scale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
            val pct = if (level >= 0 && scale > 0) ((level * 100f) / scale).toInt() else 100
            val status = batteryIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
            val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                status == BatteryManager.BATTERY_STATUS_FULL

            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            val network = cm?.activeNetwork
            val caps = network?.let { cm.getNetworkCapabilities(it) }
            val isWifi = caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true
            val isCellular = caps?.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) == true

            val tm = context.getSystemService(Context.TELEPHONY_SERVICE) as? TelephonyManager
            val signalLevel = runCatching {
                tm?.signalStrength?.level ?: if (isCellular || isWifi) 3 else 0
            }.getOrDefault(if (isCellular || isWifi) 3 else 0)

            val networkLabel = when {
                isWifi -> "Wi-Fi"
                isCellular -> "4G"
                else -> "Offline"
            }

            return DeviceStatus(
                batteryPercent = pct.coerceIn(0, 100),
                isCharging = isCharging,
                signalLevel = signalLevel.coerceIn(0, 4),
                networkLabel = networkLabel,
                isWifiConnected = isWifi
            )
        }

        trySend(readCurrent())

        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                trySend(readCurrent())
            }
        }

        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_BATTERY_CHANGED)
            addAction(Intent.ACTION_POWER_CONNECTED)
            addAction(Intent.ACTION_POWER_DISCONNECTED)
            @Suppress("DEPRECATION")
            addAction(ConnectivityManager.CONNECTIVITY_ACTION)
        }

        context.registerReceiver(receiver, filter)
        awaitClose {
            runCatching { context.unregisterReceiver(receiver) }
        }
    }
}
