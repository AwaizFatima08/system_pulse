package com.systempulse.app.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.google.firebase.firestore.FirebaseFirestore
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.systempulse.app.data.model.SpeedTestResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext

class SpeedTestRepository(private val context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("system_pulse_data", Context.MODE_PRIVATE)
    private val gson = Gson()

    private val _historyFlow = MutableStateFlow<List<SpeedTestResult>>(emptyList())
    val historyFlow: Flow<List<SpeedTestResult>> = _historyFlow.asStateFlow()

    private val _communityTestsFlow = MutableStateFlow<List<SpeedTestResult>>(emptyList())
    val communityTestsFlow: Flow<List<SpeedTestResult>> = _communityTestsFlow.asStateFlow()

    init {
        loadHistory()
    }

    private fun loadHistory() {
        val json = prefs.getString(KEY_TEST_HISTORY, null)
        if (!json.isNullOrEmpty()) {
            val type = object : TypeToken<List<SpeedTestResult>>() {}.type
            try {
                val list: List<SpeedTestResult> = gson.fromJson(json, type)
                _historyFlow.value = list.sortedByDescending { it.timestamp }
                // Until the Firestore backend is live, the coverage map shows this device's own tests
                _communityTestsFlow.value = _historyFlow.value
            } catch (_: Exception) {}
        }
    }

    fun latest(): SpeedTestResult? = _historyFlow.value.firstOrNull()

    suspend fun saveTest(result: SpeedTestResult) = withContext(Dispatchers.IO) {
        val current = (listOf(result) + _historyFlow.value).take(MAX_HISTORY)
        _historyFlow.value = current

        // Save to SharedPreferences
        val json = gson.toJson(current)
        prefs.edit().putString(KEY_TEST_HISTORY, json).apply()

        // Sync to community flow
        _communityTestsFlow.value = (listOf(result) + _communityTestsFlow.value).take(MAX_HISTORY)

        // Sync to Firebase Firestore if available. Strip identifiers (public IP, SSID/BSSID)
        // so only coarse, geohashed performance data leaves the device.
        try {
            val firestore = FirebaseFirestore.getInstance()
            val anonymized = result.copy(
                ispInfo = result.ispInfo.copy(ipPublic = ""),
                wifiMetrics = result.wifiMetrics?.copy(ssid = "", bssid = "")
            )
            firestore.collection("speed_tests")
                .document(result.testId)
                .set(anonymized)
        } catch (_: Exception) {
            // Firebase not configured yet or offline; stored safely locally
        }
    }

    companion object {
        private const val KEY_TEST_HISTORY = "key_test_history_json"
        private const val MAX_HISTORY = 200
    }
}
