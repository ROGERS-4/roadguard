package com.roytech.roadguard

import android.app.Application
import com.roytech.roadguard.statistics.StatisticsManager

class RoadGuardApp : Application() {

    override fun onCreate() {
        super.onCreate()
        // Initialize stats when app starts
        StatisticsManager.init(this)
    }

    companion object {
        const val APP_NAME = "ROADGUARD"
        const val APP_TAGLINE = "YOUR GAME. YOUR CONTROL."
        const val FOOTER = "POWERED BY ROYTECH DEVS"
    }
}