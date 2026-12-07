package com.roytech.roadguard.statistics

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.roytech.roadguard.RoadGuardApp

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
        
        // Calculate uptime if service was running
        val startTime = prefs.getLong(KEY_START_TIME, 0L)
        if (startTime > 0) {
            uptimeSeconds = (System.currentTimeMillis() - startTime) / 1000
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

    fun reset() {
        blockedCount = 0
        allowedCount = 0
        uptimeSeconds = 0
        prefs.edit().clear().apply()
    }
}