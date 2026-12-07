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
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.compose.rememberNavController
import com.roytech.roadguard.ui.navigation.RoadGuardNavGraph
import com.roytech.roadguard.ui.theme.RgBgPrimary
import com.roytech.roadguard.ui.theme.RgBgSecondary
import com.roytech.roadguard.ui.theme.RgCard
import com.roytech.roadguard.ui.theme.RgRed
import com.roytech.roadguard.ui.theme.RgSuccess
import com.roytech.roadguard.ui.theme.RgTextSecondary
import com.roytech.roadguard.ui.theme.RgWhite
import com.roytech.roadguard.ui.theme.RoadGuardTheme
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
                var isDownloading by remember { mutableStateOf(false) }

                LaunchedEffect(Unit) {
                    updateInfo = UpdateManager.checkForUpdates(context)
                }

                if (updateInfo != null) {
                    AlertDialog(
                        onDismissRequest = { if (!isDownloading) updateInfo = null },
                        containerColor = RgCard,
                        shape = RoundedCornerShape(24.dp),
                        title = { 
                            Text("Update Available", color = RgWhite, fontWeight = FontWeight.Bold, fontSize = 20.sp) 
                        },
                        text = { 
                            Column {
                                Text("ROADGUARD ${updateInfo!!.version} is ready to install. This brings the latest security and performance updates.", color = RgTextSecondary)
                                if (isDownloading) {
                                    Spacer(Modifier.height(16.dp))
                                    LinearProgressIndicator(
                                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(4.dp)),
                                        color = RgRed,
                                        trackColor = RgBgSecondary
                                    )
                                    Spacer(Modifier.height(8.dp))
                                    Text("Downloading update...", color = RgSuccess, fontSize = 12.sp)
                                }
                            }
                        },
                        confirmButton = {
                            if (!isDownloading) {
                                Button(
                                    onClick = {
                                        isDownloading = true
                                        UpdateManager.downloadAndInstall(context, updateInfo!!.downloadUrl, updateInfo!!.version)
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = RgRed),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text("UPDATE NOW", color = RgWhite, fontWeight = FontWeight.Bold)
                                }
                            }
                        },
                        dismissButton = {
                            if (!isDownloading) {
                                TextButton(onClick = { updateInfo = null }) {
                                    Text("LATER", color = RgTextSecondary)
                                }
                            }
                        }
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