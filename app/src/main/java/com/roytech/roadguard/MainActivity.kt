package com.roytech.roadguard

import android.app.Activity
import android.content.Intent
import android.net.VpnService
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.navigation.compose.rememberNavController
import com.roytech.roadguard.ui.navigation.RoadGuardNavGraph
import com.roytech.roadguard.ui.theme.RoadGuardTheme
import com.roytech.roadguard.ui.theme.RgBgPrimary
import com.roytech.roadguard.ui.theme.RgRed
import com.roytech.roadguard.ui.theme.RgWhite
import com.roytech.roadguard.update.UpdateInfo
import com.roytech.roadguard.update.UpdateManager
import com.roytech.roadguard.vpn.AdFilterVpnService

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            RoadGuardTheme {
                val navController = rememberNavController()
                val context = LocalContext.current
                
                var protectionEnabled by remember { mutableStateOf(false) }
                var updateInfo by remember { mutableStateOf<UpdateInfo?>(null) }

                // Check for updates on launch
                LaunchedEffect(Unit) {
                    updateInfo = UpdateManager.checkForUpdates()
                }

                if (updateInfo != null) {
                    AlertDialog(
                        onDismissRequest = { updateInfo = null },
                        title = { Text("Update Available", color = RgWhite, fontWeight = FontWeight.Bold) },
                        text = { Text("ROADGUARD version ${updateInfo!!.version} is available. Update now for the latest features and protection.", color = com.roytech.roadguard.ui.theme.RgTextSecondary) },
                        confirmButton = {
                            Button(
                                onClick = {
                                    UpdateManager.downloadAndInstall(context, updateInfo!!.downloadUrl)
                                    updateInfo = null
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = RgRed)
                            ) {
                                Text("UPDATE NOW", color = RgWhite)
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = { updateInfo = null }) {
                                Text("LATER", color = com.roytech.roadguard.ui.theme.RgTextSecondary)
                            }
                        },
                        containerColor = com.roytech.roadguard.ui.theme.RgCard
                    )
                }

                val vpnPermissionLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.StartActivityForResult()
                ) { result ->
                    if (result.resultCode == Activity.RESULT_OK) {
                        protectionEnabled = true
                        val intent = Intent(context, AdFilterVpnService::class.java).apply {
                            action = AdFilterVpnService.ACTION_START
                        }
                        context.startForegroundService(intent)
                    } else {
                        protectionEnabled = false
                    }
                }

                val onToggleProtection: () -> Unit = {
                    if (protectionEnabled) {
                        protectionEnabled = false
                        val intent = Intent(context, AdFilterVpnService::class.java).apply {
                            action = AdFilterVpnService.ACTION_STOP
                        }
                        context.startService(intent)
                    } else {
                        val prepareIntent = VpnService.prepare(context)
                        if (prepareIntent != null) {
                            vpnPermissionLauncher.launch(prepareIntent)
                        } else {
                            protectionEnabled = true
                            val intent = Intent(context, AdFilterVpnService::class.java).apply {
                                action = AdFilterVpnService.ACTION_START
                            }
                            context.startForegroundService(intent)
                        }
                    }
                }

                Scaffold(
                    containerColor = RgBgPrimary,
                    contentWindowInsets = WindowInsets.systemBars
                ) { innerPadding ->
                    RoadGuardNavGraph(
                        navController = navController,
                        onRequestVpnPermission = {},
                        protectionEnabled = protectionEnabled,
                        onToggleProtection = onToggleProtection,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    )
                }
            }
        }
    }
}