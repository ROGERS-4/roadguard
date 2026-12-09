package com.roytech.roadguard.filter

import android.util.Log
import java.net.URL
import java.util.HashSet

object DomainBlocklist {
    private val blockedDomains = HashSet<String>(250000)
    private val whitelistedDomains = HashSet<String>()

    val blockedCount: Int get() = blockedDomains.size
    val whitelistCount: Int get() = whitelistedDomains.size

    // Combined Ad, Tracker, Telemetry, and Spyware lists
    private val blocklistUrls = listOf(
        "https://raw.githubusercontent.com/StevenBlack/hosts/master/hosts", // Ads & Malware
        "https://raw.githubusercontent.com/AdguardTeam/cname-trackers/master/data/combined_disguised_trackers_justdomains.txt", // Trackers
        "https://raw.githubusercontent.com/hagezi/dns-blocklists/main/hosts/pro.plus.txt", // Ultimate Ads
        "https://raw.githubusercontent.com/PolishFiltersTeam/KADhosts/master/KADhosts.txt", // Telemetry & Spyware
        "https://raw.githubusercontent.com/FadeMind/hosts.extras/master/add.Spam/hosts" // Spam & Scams
    )

    fun loadAllBlocklists() {
        blockedDomains.clear()
        blocklistUrls.forEach { url ->
            loadBlocklist(url)
        }
        Log.d("DomainBlocklist", "Total domains loaded: ${blockedDomains.size}")
    }

    fun loadBlocklist(urlString: String) {
        try {
            val url = URL(urlString)
            url.openStream().bufferedReader().useLines { lines ->
                lines.forEach { line ->
                    val trimmed = line.trim()
                    if (trimmed.isNotEmpty() && !trimmed.startsWith("#") && !trimmed.startsWith("!")) {
                        val parts = trimmed.split(Regex("\\s+"))
                        if (parts.size >= 2) {
                            val domain = parts[1].lowercase()
                            if (domain != "localhost" && domain != "localhost.localdomain" && domain != "0.0.0.0") {
                                blockedDomains.add(domain)
                            }
                        } else if (parts.size == 1) {
                            blockedDomains.add(parts[0].lowercase())
                        }
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun addWhitelistDomain(domain: String) {
        whitelistedDomains.add(domain.trim().lowercase())
    }

    fun removeWhitelistDomain(domain: String) {
        whitelistedDomains.remove(domain.trim().lowercase())
    }

    fun isBlocked(domain: String): Boolean {
        val lowerDomain = domain.lowercase()
        if (whitelistedDomains.contains(lowerDomain)) return false
        if (blockedDomains.contains(lowerDomain)) return true

        var parts = lowerDomain.split(".")
        while (parts.size > 2) {
            parts = parts.drop(1)
            val parentDomain = parts.joinToString(".")
            if (whitelistedDomains.contains(parentDomain)) return false
            if (blockedDomains.contains(parentDomain)) return true
        }
        return false
    }
}