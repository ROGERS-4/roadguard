package com.roytech.roadguard.settings

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit

object SettingsManager {
    private const val PREFS_NAME = "roadguard_settings"
    private const val KEY_DNS = "dns_provider"
    private const val KEY_BLOCKLIST_ENABLED = "blocklist_enabled"
    private const val KEY_BYPASSED_APPS = "bypassed_apps"
    private const val KEY_BLOCKED_APPS = "blocked_apps"
    private const val KEY_FIREWALL_ENABLED = "firewall_enabled"
    private const val KEY_FIREWALL_WIFI_ENABLED = "firewall_wifi_enabled"
    private const val KEY_FIREWALL_MOBILE_ENABLED = "firewall_mobile_enabled"

    private lateinit var prefs: SharedPreferences

    var dnsProvider: String
        get() = prefs.getString(KEY_DNS, "1.1.1.1") ?: "1.1.1.1"
        set(value) = prefs.edit { putString(KEY_DNS, value) }

    var blocklistEnabled: Boolean
        get() = prefs.getBoolean(KEY_BLOCKLIST_ENABLED, true)
        set(value) = prefs.edit { putBoolean(KEY_BLOCKLIST_ENABLED, value) }

    // Firewall Rules
    var bypassedApps: Set<String>
        get() = prefs.getStringSet(KEY_BYPASSED_APPS, emptySet()) ?: emptySet()
        set(value) = prefs.edit { putStringSet(KEY_BYPASSED_APPS, value) }

    var blockedApps: Set<String>
        get() = prefs.getStringSet(KEY_BLOCKED_APPS, emptySet()) ?: emptySet()
        set(value) = prefs.edit { putStringSet(KEY_BLOCKED_APPS, value) }

    // Global Firewall
    var firewallEnabled: Boolean
        get() = prefs.getBoolean(KEY_FIREWALL_ENABLED, true)
        set(value) = prefs.edit { putBoolean(KEY_FIREWALL_ENABLED, value) }

    // Wi-Fi and Mobile specific
    var firewallWifiEnabled: Boolean
        get() = prefs.getBoolean(KEY_FIREWALL_WIFI_ENABLED, true)
        set(value) = prefs.edit { putBoolean(KEY_FIREWALL_WIFI_ENABLED, value) }

    var firewallMobileEnabled: Boolean
        get() = prefs.getBoolean(KEY_FIREWALL_MOBILE_ENABLED, true)
        set(value) = prefs.edit { putBoolean(KEY_FIREWALL_MOBILE_ENABLED, value) }

    fun init(context: Context) {
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }
}