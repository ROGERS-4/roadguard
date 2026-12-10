package com.roytech.roadguard

import android.app.Application
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.roytech.roadguard.settings.SettingsManager
import com.roytech.roadguard.statistics.StatisticsManager
import com.roytech.roadguard.update.BlocklistUpdateWorker
import java.util.concurrent.TimeUnit

class RoadGuardApp : Application() {

    override fun onCreate() {
        super.onCreate()
        StatisticsManager.init(this)
        SettingsManager.init(this)
        
        // Schedule background blocklist update every 24 hours
        val workRequest = PeriodicWorkRequestBuilder<BlocklistUpdateWorker>(24, TimeUnit.HOURS).build()
        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "BlocklistUpdate",
            ExistingPeriodicWorkPolicy.KEEP,
            workRequest
        )
    }

    companion object {
        const val APP_NAME = "ROADGUARD"
        const val APP_TAGLINE = "YOUR GAME. YOUR CONTROL."
        const val FOOTER = "POWERED BY ROYTECH DEVS"
    }
}