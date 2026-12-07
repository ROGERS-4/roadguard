package com.roytech.roadguard.update

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.roytech.roadguard.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.URL

object UpdateManager {
    // Change this to your actual GitHub username and repo
    private const val GITHUB_REPO = "ROGERS-4/roadguard"
    private const val API_URL = "https://api.github.com/repos/$GITHUB_REPO/releases/latest"

    suspend fun checkForUpdates(): UpdateInfo? = withContext(Dispatchers.IO) {
        try {
            val response = URL(API_URL).readText()
            val json = JSONObject(response)
            
            val latestVersion = json.getString("tag_name").replace("v", "") // e.g., "1.0.1"
            val currentVersion = BuildConfig.VERSION_NAME.replace("-debug", "")
            
            if (isNewerVersion(latestVersion, currentVersion)) {
                val assets = json.getJSONArray("assets")
                if (assets.length() > 0) {
                    val apkUrl = assets.getJSONObject(0).getString("browser_download_url")
                    return@withContext UpdateInfo(latestVersion, apkUrl)
                }
            }
            return@withContext null
        } catch (e: Exception) {
            return@withContext null
        }
    }

    private fun isNewerVersion(latest: String, current: String): Boolean {
        val latestParts = latest.split(".").map { it.toIntOrNull() ?: 0 }
        val currentParts = current.split(".").map { it.toIntOrNull() ?: 0 }
        
        for (i in 0 until maxOf(latestParts.size, currentParts.size)) {
            val l = latestParts.getOrElse(i) { 0 }
            val c = currentParts.getOrElse(i) { 0 }
            if (l > c) return true
            if (l < c) return false
        }
        return false
    }

    fun downloadAndInstall(context: Context, apkUrl: String) {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(apkUrl))
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }
}

data class UpdateInfo(
    val version: String,
    val downloadUrl: String
)