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
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.roytech.roadguard.network.LiveNetworkHelper
import com.roytech.roadguard.ui.components.BrandFooter
import com.roytech.roadguard.ui.theme.*
import kotlinx.coroutines.flow.collectLatest

@Composable
fun NetworkMonitorScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val downloadSpeed by LiveNetworkHelper.downloadSpeed.collectAsState()
    val uploadSpeed by LiveNetworkHelper.uploadSpeed.collectAsState()
    val networkType = remember { LiveNetworkHelper.getNetworkType(context) }

    // Start monitoring when the screen opens
    LaunchedEffect(Unit) {
        LiveNetworkHelper.startMonitoring()
    }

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
            Text("LIVE NETWORK", color = RgWhite, fontSize = 16.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
        }

        Column(
            modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Connection Status Card
            Row(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(Brush.verticalGradient(listOf(RgBgSecondary, RgBgPrimary))).border(1.dp, RgBorder, RoundedCornerShape(24.dp)).padding(24.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (networkType == "Wi-Fi") Icons.Outlined.Wifi else Icons.Outlined.SignalCellular4Bar,
                    contentDescription = null,
                    tint = RgRed,
                    modifier = Modifier.size(48.dp)
                )
                Spacer(Modifier.width(16.dp))
                Column {
                    Text("CONNECTED VIA", color = RgTextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                    Text(networkType, color = RgWhite, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                }
            }

            // Real-time Speeds
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                SpeedCard(
                    title = "DOWNLOAD",
                    value = LiveNetworkHelper.formatSpeed(downloadSpeed),
                    icon = Icons.Outlined.ArrowDownward,
                    color = RgSuccess,
                    modifier = Modifier.weight(1f)
                )
                SpeedCard(
                    title = "UPLOAD",
                    value = LiveNetworkHelper.formatSpeed(uploadSpeed),
                    icon = Icons.Outlined.ArrowUpward,
                    color = RgRed,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        BrandFooter()
    }
}

@Composable
private fun SpeedCard(title: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector, color: Color, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.clip(RoundedCornerShape(24.dp)).background(RgCard).border(1.dp, RgBorder, RoundedCornerShape(24.dp)).padding(24.dp)
    ) {
        Icon(icon, null, tint = color, modifier = Modifier.size(24.dp))
        Spacer(Modifier.height(12.dp))
        Text(title, color = RgTextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
        Spacer(Modifier.height(4.dp))
        Text(value, color = RgWhite, fontSize = 20.sp, fontWeight = FontWeight.Black)
    }
}