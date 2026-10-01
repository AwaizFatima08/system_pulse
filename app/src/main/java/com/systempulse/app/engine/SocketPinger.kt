package com.systempulse.app.engine

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.ConnectException
import java.net.InetSocketAddress
import java.net.Socket
import kotlin.math.abs

class SocketPinger {

    data class PingResult(
        val avgLatencyMs: Double,
        val minLatencyMs: Double,
        val maxLatencyMs: Double,
        val jitterMs: Double,
        val successCount: Int,
        val totalCount: Int
    ) {
        val isReachable: Boolean get() = successCount > 0
    }

    /**
     * Measures TCP handshake RTT to [host]. Each sample tries [ports] in order and uses
     * the first one that answers (an RST from a closed port is a valid round trip too).
     */
    suspend fun ping(
        host: String,
        ports: List<Int> = listOf(443),
        samples: Int = 6,
        timeoutMs: Int = 1500
    ): PingResult = withContext(Dispatchers.IO) {
        val latencies = mutableListOf<Double>()

        repeat(samples) {
            for (port in ports) {
                val rtt = probeOnce(host, port, timeoutMs)
                if (rtt != null) {
                    latencies.add(rtt)
                    break
                }
            }
        }

        if (latencies.isEmpty()) {
            return@withContext PingResult(
                avgLatencyMs = 0.0,
                minLatencyMs = 0.0,
                maxLatencyMs = 0.0,
                jitterMs = 0.0,
                successCount = 0,
                totalCount = samples
            )
        }

        val avg = latencies.average()

        // Jitter: RFC 3550 / mean consecutive difference
        var jitterSum = 0.0
        if (latencies.size > 1) {
            for (i in 1 until latencies.size) {
                jitterSum += abs(latencies[i] - latencies[i - 1])
            }
            jitterSum /= (latencies.size - 1)
        }

        PingResult(
            avgLatencyMs = avg.roundTo(1),
            minLatencyMs = latencies.min().roundTo(1),
            maxLatencyMs = latencies.max().roundTo(1),
            jitterMs = jitterSum.roundTo(1),
            successCount = latencies.size,
            totalCount = samples
        )
    }

    companion object {
        /** Single TCP connect RTT in ms, or null if the host did not answer within [timeoutMs]. */
        fun probeOnce(host: String, port: Int, timeoutMs: Int): Double? {
            val start = System.nanoTime()
            return try {
                Socket().use { it.connect(InetSocketAddress(host, port), timeoutMs) }
                (System.nanoTime() - start) / 1_000_000.0
            } catch (e: ConnectException) {
                // "Connection refused" means the host replied with RST: still a full round trip.
                // Other ConnectExceptions (e.g. ENETUNREACH) fail locally and carry no RTT.
                val elapsed = (System.nanoTime() - start) / 1_000_000.0
                val refused = e.message?.contains("ECONNREFUSED") == true ||
                        e.message?.contains("Connection refused", ignoreCase = true) == true
                if (refused && elapsed < timeoutMs) elapsed else null
            } catch (_: Exception) {
                null
            }
        }
    }
}
