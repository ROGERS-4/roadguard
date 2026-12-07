package com.roytech.roadguard.update

import android.app.DownloadManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.Uri
import android.os.Build
import android.os.Environment
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.net.URL

object UpdateManager {
    private const val GITHUB_REPO = "ROGERS-4/roadguard"
    private const val API_URL = "https://api.github.com/repos/$GITHUB_REPO/releases/latest"
    private const val PREFS_NAME = "roadguard_update_prefs"
    private const val KEY_LAST_VERSION = "last_installed_version"

    suspend fun checkForUpdates(context: Context): UpdateInfo? = withContext(Dispatchers.IO) {
        try {
            val response = URL(API_URL).readText()
            val json = JSONObject(response)
            
            val latestVersionTag = json.getString("tag_name").trim() // e.g., "v1.0.66"
            
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val lastInstalledVersion = prefs.getString(KEY_LAST_VERSION, null)

            // If this is the very first time installing the app, 
            // we just save the current version and don't show a popup.
            if (lastInstalledVersion == null) {
                prefs.edit().putString(KEY_LAST_VERSION, latestVersionTag).apply()
                return@withContext null
            }

            // If the version on GitHub is different from the last one we installed, prompt!
            if (latestVersionTag != lastInstalledVersion) {
                val assets = json.getJSONArray("assets")
                if (assets.length() > 0) {
                    val apkUrl = assets.getJSONObject(0).getString("browser_download_url")
                    return@withContext UpdateInfo(latestVersionTag, apkUrl)
                }
            }
            return@withContext null
        } catch (e: Exception) {
            return@withContext null
        }
    }

    fun downloadAndInstall(context: Context, apkUrl: String, versionTag: String) {
        // Save the version tag so the popup never shows for this release again
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_LAST_VERSION, versionTag).apply()

        val request = DownloadManager.Request(Uri.parse(apkUrl))
            .setTitle("ROADGUARD Update")
            .setDescription("Downloading latest protection engine...")
            .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
            .setDestinationInExternalFilesDir(context, Environment.DIRECTORY_DOWNLOADS, "ROADGUARD_Update.apk")

        val downloadManager = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
        val downloadId = downloadManager.enqueue(request)

        val onComplete = object : BroadcastReceiver() {
            override fun onReceive(ctxt: Context, intent: Intent) {
                val id = intent.getLongExtra(DownloadManager.EXTRA_DOWNLOAD_ID, -1)
                if (id == downloadId) {
                    ctxt.unregisterReceiver(this)
                    installApk(ctxt)
                }
            }
        }
        
        // Fix for newer Android versions requiring explicit receiver registration
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.registerReceiver(onComplete, IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE), Context.RECEIVER_EXPORTED)
        } else {
            context.registerReceiver(onComplete, IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE))
        }
    }

    private fun installApk(context: Context) {
        val file = File(context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS), "ROADGUARD_Update.apk")
        if (!file.exists()) return

        val uri = FileProvider.getUriForFile(context, "${context.packageName}.provider", file)
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }
}

data class UpdateInfo(
    val version: String,
    val downloadUrl: String
)