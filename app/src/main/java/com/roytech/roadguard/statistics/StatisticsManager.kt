package com.roytech.roadguard.statistics

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateListOf

object StatisticsManager {
    private const val PREFS_NAME = "roadguard_stats"
    private const val KEY_BLOCKED = "blocked_count"
    private const val KEY_ALLOWED = "allowed_count"
    private const val KEY_START_TIME = "start_time"

    private lateinit var prefs: SharedPreferences

    var blockedCount by mutableStateOf(0)
        private set
    var allowedCount by mutableStateOf(0)
        private set
    var uptimeSeconds by mutableStateOf(0L)
        private set

    // Live graph data (holds the last 20 data points)
    val liveGraphData = mutableStateListOf<Float>()

    val protectionPercentage: Int
        get() {
            val total = blockedCount + allowedCount
            if (total == 0) return 0
            return ((blockedCount.toFloat() / total.toFloat()) * 100).toInt()
        }

    fun init(context: Context) {
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        blockedCount = prefs.getInt(KEY_BLOCKED, 0)
        allowedCount = prefs.getInt(KEY_ALLOWED, 0)
        
        val startTime = prefs.getLong(KEY_START_TIME, 0L)
        if (startTime > 0) {
            uptimeSeconds = (System.currentTimeMillis() - startTime) / 1000
        }

        // Pre-fill graph with a base line
        if (liveGraphData.isEmpty()) {
            repeat(20) { liveGraphData.add(0.1f) }
        }
    }

    fun incrementBlocked() {
        blockedCount++
        prefs.edit().putInt(KEY_BLOCKED, blockedCount).apply()
    }

    fun incrementAllowed() {
        allowedCount++
        prefs.edit().putInt(KEY_ALLOWED, allowedCount).apply()
    }

    fun setServiceStarted() {
        val startTime = System.currentTimeMillis()
        prefs.edit().putLong(KEY_START_TIME, startTime).apply()
        uptimeSeconds = 0
    }

    fun updateUptime() {
        val startTime = prefs.getLong(KEY_START_TIME, 0L)
        if (startTime > 0) {
            uptimeSeconds = (System.currentTimeMillis() - startTime) / 1000
        }
    }

    fun formatUptime(): String {
        val hours = uptimeSeconds / 3600
        val minutes = (uptimeSeconds % 3600) / 60
        val seconds = uptimeSeconds % 60
        return String.format("%02d:%02d:%02d", hours, minutes, seconds)
    }

    // Call this to push a new point to the graph
    fun pushGraphPoint(intensity: Float) {
        if (liveGraphData.size >= 20) {
            liveGraphData.removeAt(0)
        }
        liveGraphData.add(intensity.coerceIn(0.1f, 1f))
    }

    fun reset() {
        blockedCount = 0
        allowedCount = 0
        uptimeSeconds = 0
        liveGraphData.clear()
        repeat(20) { liveGraphData.add(0.1f) }
        prefs.edit().clear().apply()
    }
}