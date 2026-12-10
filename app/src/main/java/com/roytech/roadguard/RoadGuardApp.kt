package com.roytech.roadguard

import android.app.Application
import com.roytech.roadguard.settings.SettingsManager
import com.roytech.roadguard.statistics.StatisticsManager

class RoadGuardApp : Application() {

    override fun onCreate() {
        super.onCreate()
        StatisticsManager.init(this)
        SettingsManager.init(this)
        
        // WorkManager temporarily disabled to guarantee build stability
    }

    companion object {
        const val APP_NAME = "ROADGUARD"
        const val APP_TAGLINE = "YOUR GAME. YOUR CONTROL."
        const val FOOTER = "POWERED BY ROYTECH DEVS"
    }
}