package com.roytech.roadguard.filter

import java.net.URL
import java.util.HashSet

object DomainBlocklist {
    // Using a HashSet because it has O(1) lookup time (extremely fast)
    private val blockedDomains = HashSet<String>()
    private val whitelistedDomains = HashSet<String>()

    val blockedCount: Int get() = blockedDomains.size
    val whitelistCount: Int get() = whitelistedDomains.size

    /**
     * Downloads a standard hosts-file blocklist.
     * Example format:
     * 0.0.0.0 ads.google.com
     * 0.0.0.0 doubleclick.net
     */
    fun loadBlocklist(urlString: String) {
        try {
            val url = URL(urlString)
            url.openStream().bufferedReader().useLines { lines ->
                lines.forEach { line ->
                    val trimmed = line.trim()
                    // Ignore comments and empty lines
                    if (trimmed.isNotEmpty() && !trimmed.startsWith("#")) {
                        val parts = trimmed.split(Regex("\\s+"))
                        if (parts.size >= 2) {
                            val domain = parts[1].lowercase()
                            if (domain != "localhost" && domain != "localhost.localdomain") {
                                blockedDomains.add(domain)
                            }
                        } else if (parts.size == 1) {
                            // Some lists just have the domain on a single line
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

    /**
     * Checks if a domain should be blocked.
     * Whitelist takes priority over blocklist!
     */
    fun isBlocked(domain: String): Boolean {
        val lowerDomain = domain.lowercase()

        // 1. Check whitelist first
        if (whitelistedDomains.contains(lowerDomain)) return false

        // 2. Check exact match
        if (blockedDomains.contains(lowerDomain)) return true

        // 3. Check subdomains (e.g., if "doubleclick.net" is blocked, "ads.doubleclick.net" is blocked)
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