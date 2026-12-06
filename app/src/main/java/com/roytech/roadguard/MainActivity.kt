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
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.rememberNavController
import com.roytech.roadguard.ui.navigation.RoadGuardNavGraph
import com.roytech.roadguard.ui.theme.RoadGuardTheme
import com.roytech.roadguard.ui.theme.RgBgPrimary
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

                // Launcher for VPN Permission
                val vpnPermissionLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.StartActivityForResult()
                ) { result ->
                    if (result.resultCode == Activity.RESULT_OK) {
                        // User granted permission, start the service
                        protectionEnabled = true
                        val intent = Intent(context, AdFilterVpnService::class.java).apply {
                            action = AdFilterVpnService.ACTION_START
                        }
                        context.startForegroundService(intent)
                    } else {
                        // User denied permission
                        protectionEnabled = false
                    }
                }

                val onToggleProtection: () -> Unit = {
                    if (protectionEnabled) {
                        // Stop VPN
                        protectionEnabled = false
                        val intent = Intent(context, AdFilterVpnService::class.java).apply {
                            action = AdFilterVpnService.ACTION_STOP
                        }
                        context.startService(intent)
                    } else {
                        // Request Permission & Start VPN
                        val prepareIntent = VpnService.prepare(context)
                        if (prepareIntent != null) {
                            vpnPermissionLauncher.launch(prepareIntent)
                        } else {
                            // Already granted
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
                        onRequestVpnPermission = {}, // Handled directly in onToggle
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