package com.roytech.roadguard.ui.screens

import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.roytech.roadguard.statistics.StatisticsManager
import com.roytech.roadguard.ui.components.BrandFooter
import com.roytech.roadguard.ui.theme.*

@Composable
fun StatisticsScreen(onBack: () -> Unit) {
    // Accessing the live state variables makes this screen update automatically
    val blocked = StatisticsManager.blockedCount
    val allowed = StatisticsManager.allowedCount
    val rate = StatisticsManager.protectionPercentage
    val uptime = StatisticsManager.formatUptime()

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
            Text("STATISTICS", color = RgWhite, fontSize = 16.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
        }

        Column(
            modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Top Cards
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard("BLOCKED", blocked.toString(), RgRed, Modifier.weight(1f))
                StatCard("ALLOWED", allowed.toString(), RgSuccess, Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard("BLOCK RATE", "$rate%", RgWarning, Modifier.weight(1f))
                StatCard("UPTIME", uptime, RgTextSecondary, Modifier.weight(1f))
            }

            Spacer(Modifier.height(16.dp))
            Text("ACTIVITY (LAST 7 DAYS)", color = RgTextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
            
            // Custom Bar Chart
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(RgCard)
                    .border(1.dp, RgBorder, RoundedCornerShape(16.dp))
                    .padding(16.dp)
            ) {
                // Fake data for visual representation (Phase 8 will hook up real historical DB)
                val data = listOf(0.2f, 0.5f, 0.1f, 0.8f, 0.4f, 0.6f, 0.3f)
                val labels = listOf("M", "T", "W", "T", "F", "S", "S")
                
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val barWidth = size.width / (data.size * 2)
                    val spacing = barWidth
                    
                    data.forEachIndexed { index, value ->
                        val x = index * (barWidth + spacing) + spacing / 2
                        val barHeight = size.height * value
                        val y = size.height - barHeight
                        
                        drawRect(
                            color = RgRed,
                            topLeft = Offset(x, y),
                            size = Size(barWidth, barHeight)
                        )
                    }
                }
            }

            // Reset Button
            Button(
                onClick = { StatisticsManager.reset() },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = RgCard),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, RgBorder)
            ) {
                Icon(Icons.Outlined.Delete, null, tint = RgRed)
                Spacer(Modifier.width(8.dp))
                Text("CLEAR STATISTICS", color = RgRed, fontWeight = FontWeight.Bold)
            }
        }
        BrandFooter()
    }
}

@Composable
private fun StatCard(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(RgCard)
            .border(1.dp, RgBorder, RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        Text(label, color = RgTextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Medium, letterSpacing = 1.5.sp)
        Spacer(Modifier.height(4.dp))
        Text(value, color = color, fontSize = 24.sp, fontWeight = FontWeight.Black)
    }
}