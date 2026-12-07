package com.roytech.roadguard.ui.screens

import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.roytech.roadguard.statistics.StatisticsManager
import com.roytech.roadguard.ui.components.BrandFooter
import com.roytech.roadguard.ui.theme.*

@Composable
fun StatisticsScreen(onBack: () -> Unit) {
    val blocked = StatisticsManager.blockedCount
    val allowed = StatisticsManager.allowedCount
    val rate = StatisticsManager.protectionPercentage
    val uptime = StatisticsManager.formatUptime()
    
    // Observe the live graph data
    val graphData = StatisticsManager.liveGraphData.toList()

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
            Text("STATISTICS", color = RgWhite, fontSize = 16.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
        }

        Column(
            modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard("BLOCKED", blocked.toString(), RgRed, Modifier.weight(1f))
                StatCard("ALLOWED", allowed.toString(), RgSuccess, Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard("BLOCK RATE", "$rate%", RgWarning, Modifier.weight(1f))
                StatCard("UPTIME", uptime, RgTextSecondary, Modifier.weight(1f))
            }

            Spacer(Modifier.height(16.dp))
            Text("LIVE NETWORK ACTIVITY", color = RgTextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
            
            // The Live Graph
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(RgCard)
                    .border(1.dp, RgBorder, RoundedCornerShape(24.dp))
                    .padding(16.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    if (graphData.size < 2) return@Canvas

                    val width = size.width
                    val height = size.height
                    val spacing = width / (graphData.size - 1)

                    // Draw the gradient fill under the line
                    val fillPath = Path().apply {
                        moveTo(0f, height)
                        graphData.forEachIndexed { index, value ->
                            val x = index * spacing
                            val y = height - (value * height)
                            lineTo(x, y)
                        }
                        lineTo(width, height)
                        close()
                    }
                    drawPath(
                        path = fillPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(RgRed.copy(alpha = 0.4f), Color.Transparent)
                        )
                    )

                    // Draw the glowing line
                    val linePath = Path().apply {
                        graphData.forEachIndexed { index, value ->
                            val x = index * spacing
                            val y = height - (value * height)
                            if (index == 0) moveTo(x, y) else lineTo(x, y)
                        }
                    }

                    drawPath(
                        path = linePath,
                        color = RgRed,
                        style = Stroke(width = 4.dp.toPx())
                    )

                    // Draw the moving dot at the end
                    val lastX = width
                    val lastY = height - (graphData.last() * height)
                    drawCircle(
                        color = RgWhite,
                        radius = 6.dp.toPx(),
                        center = Offset(lastX, lastY)
                    )
                    drawCircle(
                        color = RgRed.copy(alpha = 0.5f),
                        radius = 12.dp.toPx(),
                        center = Offset(lastX, lastY)
                    )
                }
            }
            
            // Legend
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                LegendItem(RgSuccess, "WEAK")
                LegendItem(RgWarning, "MODERATE")
                LegendItem(RgRed, "STRONG")
            }

            Spacer(Modifier.height(16.dp))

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
private fun LegendItem(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(color))
        Spacer(Modifier.width(6.dp))
        Text(label, color = RgTextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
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