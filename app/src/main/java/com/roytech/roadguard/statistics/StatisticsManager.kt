package com.roytech.roadguard.statistics

import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

object StatisticsManager {
    var blockedCount by mutableStateOf(0)
        private set
    var allowedCount by mutableStateOf(0)
        private set

    val protectionPercentage: Int
        get() {
            val total = blockedCount + allowedCount
            if (total == 0) return 0
            return ((blockedCount.toFloat() / total.toFloat()) * 100).toInt()
        }

    fun incrementBlocked() {
        blockedCount++
    }

    fun incrementAllowed() {
        allowedCount++
    }

    fun reset() {
        blockedCount = 0
        allowedCount = 0
    }
}