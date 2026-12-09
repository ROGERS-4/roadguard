package com.roytech.roadguard.ui.screens

import android.content.Intent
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
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.roytech.roadguard.BuildConfig
import com.roytech.roadguard.statistics.StatisticsManager
import com.roytech.roadguard.ui.components.BrandFooter
import com.roytech.roadguard.ui.theme.*
import com.roytech.roadguard.vpn.AdFilterVpnService

@Composable
fun SettingsScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    var anonymityShield by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(RgBgPrimary)
    ) {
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

        Column(
            modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 🚀 THE NEW ANONYMITY FEATURE
            SettingsSectionTitle("ANONYMITY & PRIVACY")
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(RgCard)
                    .border(1.dp, if (anonymityShield) RgRed else RgBorder, RoundedCornerShape(16.dp))
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Outlined.Security, null, tint = if (anonymityShield) RgRed else RgTextSecondary)
                Spacer(Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Anonymity Shield", color = RgWhite, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    Text("Blocks trackers & hides your activity", color = RgTextSecondary, fontSize = 11.sp)
                }
                Switch(
                    checked = anonymityShield,
                    onCheckedChange = { 
                        anonymityShield = it
                        // In a real app, this would toggle encrypted DNS (DoH)
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = RgWhite,
                        checkedTrackColor = RgRed,
                        uncheckedThumbColor = RgTextSecondary,
                        uncheckedTrackColor = RgBgSecondary
                    )
                )
            }
            
            Spacer(Modifier.height(8.dp))

            SettingsSectionTitle("DATA & PRIVACY")
            SettingsItem(Icons.Outlined.Delete, "Clear Statistics", "Reset all filtering data", onClick = { StatisticsManager.reset() })
            SettingsItem(Icons.Outlined.Info, "Privacy Policy", "Read our policy", onClick = {})
            
            Spacer(Modifier.height(24.dp))
            
            Button(
                onClick = { 
                    val intent = Intent(context, AdFilterVpnService::class.java).apply {
                        action = AdFilterVpnService.ACTION_STOP
                    }
                    context.startService(intent)
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = RgRedDark),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Outlined.PowerSettingsNew, null, tint = RgWhite)
                Spacer(Modifier.width(8.dp))
                Text("EMERGENCY STOP", color = RgWhite, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            }

            Spacer(Modifier.height(32.dp))

            Text(
                text = "VERSION ${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE})",
                color = RgTextSecondary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.fillMaxWidth(),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }

        BrandFooter()
    }
}

@Composable
private fun SettingsSectionTitle(title: String) {
    Text(title, color = RgRed, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp, modifier = Modifier.padding(start = 8.dp))
}

@Composable
private fun SettingsItem(icon: ImageVector, title: String, subtitle: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(RgCard).border(1.dp, RgBorder, RoundedCornerShape(16.dp)).clickable { onClick() }.padding(16.dp),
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