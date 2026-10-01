package com.systempulse.app.engine

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.wifi.WifiInfo
import android.net.wifi.WifiManager
import com.systempulse.app.data.model.WifiMetrics
import java.net.Inet4Address

class GatewayDetector(private val context: Context) {

    data class GatewayInfo(
        val gatewayIp: String?,
        val isWifi: Boolean,
        val isCellular: Boolean,
        val wifiMetrics: WifiMetrics?
    )

    fun detect(): GatewayInfo {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        val activeNetwork = cm?.activeNetwork
        val caps = cm?.getNetworkCapabilities(activeNetwork)

        val isWifi = caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true
        val isCellular = caps?.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) == true

        var gatewayIp: String? = null

        // 1. Try resolving gateway from LinkProperties (prefer IPv4: IPv6 link-local
        //    gateways carry a %scope suffix and often don't accept TCP)
        if (activeNetwork != null && cm != null) {
            val gateways = cm.getLinkProperties(activeNetwork)?.routes.orEmpty()
                .filter { it.isDefaultRoute }
                .mapNotNull { it.gateway }
                .filter { !it.isAnyLocalAddress }
            val gateway = gateways.firstOrNull { it is Inet4Address } ?: gateways.firstOrNull()
            gatewayIp = gateway?.hostAddress?.substringBefore('%')
        }

        // 2. Fallback to WifiManager DHCP info if Wi-Fi
        var wifiMetrics: WifiMetrics? = null
        if (isWifi) {
            val wm = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
            if (wm != null) {
                if (gatewayIp == null) {
                    val dhcp = wm.dhcpInfo
                    if (dhcp != null && dhcp.gateway != 0) {
                        gatewayIp = intToIp(dhcp.gateway)
                    }
                }

                val connInfo: WifiInfo? = wm.connectionInfo
                if (connInfo != null) {
                    val freq = connInfo.frequency
                    val band = when {
                        freq in 2400..2495 -> "2.4 GHz"
                        freq in 5150..5895 -> "5 GHz"
                        freq in 5925..7125 -> "6 GHz (Wi-Fi 6E/7)"
                        else -> "Wi-Fi"
                    }
                    val ssid = connInfo.ssid?.replace("\"", "") ?: "Connected Wi-Fi"

                    wifiMetrics = WifiMetrics(
                        ssid = if (ssid != "<unknown ssid>") ssid else "Wi-Fi Network",
                        bssid = connInfo.bssid ?: "",
                        rssiDbm = connInfo.rssi,
                        frequencyMhz = freq,
                        frequencyBand = band,
                        linkSpeedMbps = connInfo.linkSpeed
                    )
                }
            }
        }

        return GatewayInfo(
            // Only a Wi-Fi/Ethernet router is a meaningful "local hop"; on cellular the
            // carrier gateway isn't reachable over TCP and would read as a timeout.
            gatewayIp = if (isCellular && !isWifi) null else gatewayIp,
            isWifi = isWifi,
            isCellular = isCellular,
            wifiMetrics = wifiMetrics
        )
    }

    private fun intToIp(i: Int): String {
        return (i and 0xFF).toString() + "." +
                (i shr 8 and 0xFF) + "." +
                (i shr 16 and 0xFF) + "." +
                (i shr 24 and 0xFF)
    }
}
