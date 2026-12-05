package com.roytech.roadguard

import android.app.Application

/**
 * ROADGUARD Application class.
 * Holds app-wide singletons to be populated in later phases
 * (VPN controller, blocklist manager, statistics repository, etc.).
 */
class RoadGuardApp : Application() {

    override fun onCreate() {
        super.onCreate()
        // Phase 4+: initialize BlocklistManager
        // Phase 7+: initialize StatisticsRepository
        // Phase 8+: initialize SettingsManager
    }

    companion object {
        const val APP_NAME = "ROADGUARD"
        const val APP_TAGLINE = "YOUR GAME. YOUR CONTROL."
        const val FOOTER = "POWERED BY ROYTECH DEVS"
    }
}