package com.roytech.roadguard.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.roytech.roadguard.ui.components.BrandFooter
import com.roytech.roadguard.ui.theme.*

@Composable
fun SettingsScreen(onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(RgBgPrimary)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier.size(40.dp).clip(CircleShape).background(RgCard).border(1.dp, RgBorder, CircleShape).clickable { onBack() },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.AutoMirrored.Outlined.ArrowBack, "Back", tint = RgWhite)
            }
            Text("SETTINGS", color = RgWhite, fontSize = 16.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
        }

        // Content
        Column(
            modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            SettingsSectionTitle("GENERAL")
            SettingsItem(Icons.Outlined.Security, "Protection Mode", "Standard DNS filtering")
            SettingsItem(Icons.Outlined.Dns, "DNS Provider", "Cloudflare (1.1.1.1)")
            SettingsItem(Icons.Outlined.SportsEsports, "Gaming Mode", "Floating controller enabled")
            
            Spacer(Modifier.height(8.dp))
            
            SettingsSectionTitle("SYSTEM")
            SettingsItem(Icons.Outlined.Notifications, "Notifications", "Show active VPN status")
            SettingsItem(Icons.Outlined.BatterySaver, "Battery Optimization", "Exempt from system limits")
            
            Spacer(Modifier.height(8.dp))
            
            SettingsSectionTitle("DATA & PRIVACY")
            SettingsItem(Icons.Outlined.Delete, "Clear Statistics", "Reset all filtering data")
            SettingsItem(Icons.Outlined.Info, "Privacy Policy", "Read our policy")
            
            Spacer(Modifier.height(24.dp))
            
            // Emergency Stop Button
            Button(
                onClick = { /* Phase 8 will implement emergency stop */ },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = RgRedDark),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Outlined.PowerSettingsNew, null, tint = RgWhite)
                Spacer(Modifier.width(8.dp))
                Text("EMERGENCY STOP", color = RgWhite, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            }
        }

        BrandFooter()
    }
}

@Composable
private fun SettingsSectionTitle(title: String) {
    Text(title, color = RgRed, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp, modifier = Modifier.padding(start = 8.dp))
}

@Composable
private fun SettingsItem(icon: ImageVector, title: String, subtitle: String) {
    Row(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(RgCard).border(1.dp, RgBorder, RoundedCornerShape(16.dp)).padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = RgTextSecondary)
        Spacer(Modifier.width(16.dp))
        Column {
            Text(title, color = RgWhite, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            Text(subtitle, color = RgTextSecondary, fontSize = 11.sp)
        }
    }
}