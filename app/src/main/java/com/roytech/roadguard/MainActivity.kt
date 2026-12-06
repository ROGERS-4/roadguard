package com.roytech.roadguard

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.compose.rememberNavController
import com.roytech.roadguard.ui.navigation.RoadGuardNavGraph
import com.roytech.roadguard.ui.theme.RoadGuardTheme
import com.roytech.roadguard.ui.theme.RgBgPrimary

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            RoadGuardTheme {
                val navController = rememberNavController()
                var protectionEnabled by remember { mutableStateOf(false) }

                val onRequestVpnPermission: () -> Unit = {
                    // Phase 3 will call VpnService.prepare(this) here.
                }

                val onToggleProtection: () -> Unit = {
                    protectionEnabled = !protectionEnabled
                    if (protectionEnabled) onRequestVpnPermission()
                }

                // Scaffold automatically handles system bars (status/nav)
                Scaffold(
                    containerColor = RgBgPrimary,
                    contentWindowInsets = androidx.compose.foundation.layout.WindowInsets.systemBars
                ) { innerPadding ->
                    RoadGuardNavGraph(
                        navController = navController,
                        onRequestVpnPermission = onRequestVpnPermission,
                        protectionEnabled = protectionEnabled,
                        onToggleProtection = onToggleProtection,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding) // Applies the safe area padding
                    )
                }
            }
        }
    }
}