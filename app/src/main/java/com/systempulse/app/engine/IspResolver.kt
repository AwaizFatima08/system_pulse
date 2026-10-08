package com.systempulse.app.engine

import com.google.gson.JsonParser
import com.systempulse.app.data.model.IspInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

class IspResolver(
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(5, TimeUnit.SECONDS)
        .readTimeout(5, TimeUnit.SECONDS)
        .build()
) {

    suspend fun resolve(): IspInfo = withContext(Dispatchers.IO) {
        // Primary: ipwho.is (HTTPS, no key, free for commercial use)
        try {
            val request = Request.Builder()
                .url("https://ipwho.is/?fields=success,ip,city,country,connection")
                .build()

            client.newCall(request).execute().use { response ->
                if (response.isSuccessful) {
                    val body = response.body?.string() ?: ""
                    val json = JsonParser.parseString(body).asJsonObject
                    if (json.get("success")?.asBoolean == true) {
                        val conn = json.getAsJsonObject("connection")
                        val isp = conn?.get("isp")?.asString?.takeIf { it.isNotBlank() }
                            ?: conn?.get("org")?.asString?.takeIf { it.isNotBlank() }
                            ?: "Unknown ISP"
                        val asnNum = conn?.get("asn")?.takeIf { !it.isJsonNull }?.asInt ?: 0
                        val query = json.get("ip")?.asString ?: "0.0.0.0"
                        val city = json.get("city")?.asString ?: ""
                        val country = json.get("country")?.asString ?: ""

                        return@withContext IspInfo(
                            asn = if (asnNum > 0) "AS$asnNum" else "AS—",
                            ispName = isp,
                            ipPublic = query,
                            city = city,
                            country = country
                        )
                    }
                }
            }
        } catch (_: Exception) {
            // Fallback to Cloudflare trace
        }

        // Fallback: Cloudflare trace
        try {
            val cfRequest = Request.Builder()
                .url("https://1.1.1.1/cdn-cgi/trace")
                .build()

            client.newCall(cfRequest).execute().use { response ->
                if (response.isSuccessful) {
                    val body = response.body?.string() ?: ""
                    val map = body.lines().associate { line ->
                        val parts = line.split("=", limit = 2)
                        if (parts.size == 2) parts[0].trim() to parts[1].trim() else "" to ""
                    }
                    val ip = map["ip"] ?: "0.0.0.0"
                    val loc = map["loc"] ?: ""
                    return@withContext IspInfo(
                        asn = "AS—",
                        ispName = "Unknown ISP",
                        ipPublic = ip,
                        city = "",
                        country = loc
                    )
                }
            }
        } catch (_: Exception) {}

        IspInfo(
            asn = "AS—",
            ispName = "ISP unavailable (offline?)",
            ipPublic = "—",
            city = "",
            country = ""
        )
    }
}
