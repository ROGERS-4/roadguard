package com.roytech.roadguard.settings

import android.content.Context
import android.content.SharedPreferences

object SettingsManager {
    private const val PREFS_NAME = "roadguard_settings"
    private const val KEY_DNS = "dns_provider"
    private const val KEY_BLOCKLIST_ENABLED = "blocklist_enabled"

    private lateinit var prefs: SharedPreferences

    var dnsProvider: String
        get() = prefs.getString(KEY_DNS, "1.1.1.1") ?: "1.1.1.1" // Default Cloudflare
        set(value) = prefs.edit().putString(KEY_DNS, value).apply()

    var blocklistEnabled: Boolean
        get() = prefs.getBoolean(KEY_BLOCKLIST_ENABLED, true)
        set(value) = prefs.edit().putBoolean(KEY_BLOCKLIST_ENABLED, value).apply()

    fun init(context: Context) {
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }
}