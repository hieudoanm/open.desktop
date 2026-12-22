package org.open.desktop.data

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.display.DisplayManager
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.os.BatteryManager
import android.provider.Settings
import android.view.Display
import androidx.core.content.ContextCompat
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import org.open.desktop.core.NetworkStatus
import org.open.desktop.core.SystemStatus

class SystemStatusRepository(
    private val context: Context,
) {
    fun status(): Flow<SystemStatus> =
        callbackFlow {
            fun publish() {
                trySend(readStatus())
            }

            val batteryReceiver =
                object : BroadcastReceiver() {
                    override fun onReceive(
                        context: Context,
                        intent: Intent,
                    ) = publish()
                }
            ContextCompat.registerReceiver(
                context,
                batteryReceiver,
                IntentFilter(Intent.ACTION_BATTERY_CHANGED),
                ContextCompat.RECEIVER_NOT_EXPORTED,
            )

            val connectivityManager = context.getSystemService(ConnectivityManager::class.java)
            val networkCallback =
                object : ConnectivityManager.NetworkCallback() {
                    override fun onAvailable(network: Network) = publish()

                    override fun onLost(network: Network) = publish()

                    override fun onCapabilitiesChanged(
                        network: Network,
                        networkCapabilities: NetworkCapabilities,
                    ) = publish()
                }
            connectivityManager?.registerNetworkCallback(
                NetworkRequest.Builder().addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET).build(),
                networkCallback,
            )

            val displayManager = context.getSystemService(DisplayManager::class.java)
            val displayListener =
                object : DisplayManager.DisplayListener {
                    override fun onDisplayAdded(displayId: Int) = publish()

                    override fun onDisplayRemoved(displayId: Int) = publish()

                    override fun onDisplayChanged(displayId: Int) = publish()
                }
            displayManager?.registerDisplayListener(displayListener, null)

            val clockJob =
                launch {
                    while (isActive) {
                        publish()
                        delay(30_000)
                    }
                }

            publish()
            awaitClose {
                clockJob.cancel()
                runCatching { context.unregisterReceiver(batteryReceiver) }
                connectivityManager?.let { runCatching { it.unregisterNetworkCallback(networkCallback) } }
                displayManager?.unregisterDisplayListener(displayListener)
            }
        }

    fun readStatus(): SystemStatus {
        val batteryIntent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
        val percent = if (level >= 0 && scale > 0) (level * 100) / scale else null
        val plugState = batteryIntent?.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0) ?: 0
        val batteryStatus = batteryIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val connectivityManager = context.getSystemService(ConnectivityManager::class.java)
        val capabilities = connectivityManager?.activeNetwork?.let(connectivityManager::getNetworkCapabilities)
        val displayManager = context.getSystemService(DisplayManager::class.java)
        val hasExternalDisplay = displayManager?.displays?.any { it.displayId != Display.DEFAULT_DISPLAY } == true
        val enabledListeners = Settings.Secure.getString(context.contentResolver, "enabled_notification_listeners").orEmpty()

        return SystemStatus(
            batteryPercent = percent,
            charging =
                plugState != 0 || batteryStatus == BatteryManager.BATTERY_STATUS_CHARGING ||
                    batteryStatus == BatteryManager.BATTERY_STATUS_FULL,
            network =
                when {
                    capabilities == null -> NetworkStatus.OFFLINE
                    capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> NetworkStatus.WIFI
                    capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> NetworkStatus.CELLULAR
                    capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> NetworkStatus.ETHERNET
                    capabilities.hasTransport(NetworkCapabilities.TRANSPORT_VPN) -> NetworkStatus.VPN
                    else -> NetworkStatus.UNKNOWN
                },
            externalDisplayConnected = hasExternalDisplay,
            notificationAccessEnabled = enabledListeners.split(':').any { it.contains(context.packageName) },
        )
    }
}
