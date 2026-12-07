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
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.roytech.roadguard.settings.SettingsManager
import com.roytech.roadguard.ui.components.BrandFooter
import com.roytech.roadguard.ui.theme.*

@Composable
fun DnsScreen(onBack: () -> Unit) {
    var selectedDns by remember { mutableStateOf(SettingsManager.dnsProvider) }

    val dnsOptions = listOf(
        Pair("Cloudflare", "1.1.1.1"),
        Pair("Google DNS", "8.8.8.8"),
        Pair("Quad9", "9.9.9.9")
    )

    Column(
        modifier = Modifier.fillMaxSize().background(RgBgPrimary)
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
            Text("DNS SETTINGS", color = RgWhite, fontSize = 16.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
        }

        Column(
            modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("UPSTREAM RESOLVER", color = RgRed, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
            
            dnsOptions.forEach { (name, ip) ->
                val isSelected = selectedDns == ip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(RgCard)
                        .border(1.dp, if (isSelected) RgRed else RgBorder, RoundedCornerShape(16.dp))
                        .clickable {
                            selectedDns = ip
                            SettingsManager.dnsProvider = ip
                            // Restart VPN to apply new DNS
                            // (Handled by UI in MainActivity, but for now we just save it)
                        }
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (isSelected) Icons.Outlined.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                        contentDescription = null,
                        tint = if (isSelected) RgRed else RgTextSecondary
                    )
                    Spacer(Modifier.width(16.dp))
                    Column {
                        Text(name, color = RgWhite, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                        Text(ip, color = RgTextSecondary, fontSize = 12.sp)
                    }
                }
            }
        }
        BrandFooter()
    }
}