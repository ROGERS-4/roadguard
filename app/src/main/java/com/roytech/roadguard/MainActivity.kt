package com.roytech.roadguard

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.compose.rememberNavController
import com.roytech.roadguard.ui.navigation.RoadGuardNavGraph
import com.roytech.roadguard.ui.theme.RoadGuardTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            RoadGuardTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color(0xFF090A0E)
                ) {
                    val navController = rememberNavController()

                    // Phase 1: UI-only state. Phase 3: bound to VpnController.
                    var protectionEnabled by remember { mutableStateOf(false) }

                    val onRequestVpnPermission: () -> Unit = {
                        // Phase 3 will call VpnService.prepare(this) here.
                    }

                    val onToggleProtection: () -> Unit = {
                        // Phase 1: flips the UI toggle.
                        // Phase 3: will call VpnController.start/stop and reflect real state.
                        protectionEnabled = !protectionEnabled
                        if (protectionEnabled) onRequestVpnPermission()
                    }

                    Box(Modifier.fillMaxSize()) {
                        RoadGuardNavGraph(
                            navController = navController,
                            onRequestVpnPermission = onRequestVpnPermission,
                            protectionEnabled = protectionEnabled,
                            onToggleProtection = onToggleProtection
                        )
                    }
                }
            }
        }
    }
}