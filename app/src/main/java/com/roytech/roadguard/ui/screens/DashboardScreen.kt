package com.roytech.roadguard.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.roytech.roadguard.statistics.StatisticsManager
import com.roytech.roadguard.ui.components.BrandFooter
import com.roytech.roadguard.ui.components.RoadGuardLogo
import com.roytech.roadguard.ui.theme.*

@Composable
fun DashboardScreen(
    protectionEnabled: Boolean,
    onToggleProtection: () -> Unit,
    onOpenGaming: () -> Unit,
    onOpenStatistics: () -> Unit,
    onOpenBlocklists: () -> Unit,
    onOpenWhitelist: () -> Unit,
    onOpenDns: () -> Unit,
    onOpenUsage: () -> Unit,
    onOpenNetwork: () -> Unit,
    onOpenExclusions: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAbout: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(RgBgPrimary),
        contentPadding = PaddingValues(top = 24.dp, bottom = 24.dp)
    ) {
        item { Header() }
        item { ShieldCard(protectionEnabled, onToggleProtection) }
        item { StatusStrip(protectionEnabled) }
        item { Spacer(Modifier.height(22.dp)) }
        item { SectionLabel("QUICK ACCESS") }
        item { Spacer(Modifier.height(8.dp)) }

        val shortcuts = listOf(
            Shortcut("Gaming", "Floating controller", Icons.Outlined.SportsEsports, onOpenGaming),
            Shortcut("Statistics", "Real filtering data", Icons.Outlined.Insights, onOpenStatistics),
            Shortcut("Blocklists", "Domain sources", Icons.Outlined.Block, onOpenBlocklists),
            Shortcut("Whitelist", "Trusted domains", Icons.Outlined.Security, onOpenWhitelist),
            Shortcut("Data Usage", "Monitor consumption", Icons.Outlined.DataUsage, onOpenUsage),
            Shortcut("Firewall", "App network control", Icons.Outlined.Shield, onOpenExclusions),
            Shortcut("Live Network", "Real-time monitor", Icons.Outlined.NetworkCheck, onOpenNetwork),
            Shortcut("DNS", "Resolvers", Icons.Outlined.Dns, onOpenDns)
        )

        items(shortcuts.chunked(2)) { row ->
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                row.forEach { shortcut ->
                    ShortcutCard(shortcut, Modifier.weight(1f))
                }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }

        item { Spacer(Modifier.height(24.dp)) }
        item { BrandFooter() }
    }
}

private data class Shortcut(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val onClick: () -> Unit
)

@Composable
private fun Header() {
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            RoadGuardLogo(size = 46.dp)
            Spacer(Modifier.width(12.dp))
            Column {
                Text("ROADGUARD", color = RgWhite, fontSize = 22.sp, fontWeight = FontWeight.Black, letterSpacing = 4.sp)
                Text("YOUR GAME. YOUR CONTROL.", color = RgTextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Medium, letterSpacing = 2.sp)
            }
        }
    }
}

@Composable
private fun ShieldCard(protectionEnabled: Boolean, onToggleProtection: () -> Unit) {
    val pulseAlpha by animateFloatAsState(targetValue = if (protectionEnabled) 0.35f else 0.10f, label = "shieldPulse")
    Box(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).clip(RoundedCornerShape(24.dp)).background(Brush.verticalGradient(listOf(RgBgSecondary, RgBgPrimary))).border(1.dp, RgBorder, RoundedCornerShape(24.dp)).padding(22.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier.size(140.dp).clip(CircleShape).background(RgRedSoft.copy(alpha = pulseAlpha)),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier.size(96.dp).clip(CircleShape).background(if (protectionEnabled) Brush.radialGradient(listOf(RgRed, RgRedDark)) else Brush.radialGradient(listOf(RgCard, RgBgSecondary))),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Outlined.Security, null, tint = if (protectionEnabled) RgWhite else RgTextSecondary, modifier = Modifier.size(46.dp))
                }
            }
            Spacer(Modifier.height(18.dp))
            Text(if (protectionEnabled) "PROTECTION ACTIVE" else "PROTECTION INACTIVE", color = if (protectionEnabled) RgRed else RgTextSecondary, fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 3.sp)
            Spacer(Modifier.height(6.dp))
            Text(if (protectionEnabled) "DNS filtering is running" else "Tap to enable DNS protection", color = RgTextSecondary, fontSize = 12.sp)
            Spacer(Modifier.height(18.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clip(RoundedCornerShape(50)).background(RgCard).border(1.dp, RgBorder, RoundedCornerShape(50)).padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text(if (protectionEnabled) "ON" else "OFF", color = if (protectionEnabled) RgSuccess else RgTextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                Spacer(Modifier.width(12.dp))
                Switch(
                    checked = protectionEnabled,
                    onCheckedChange = { onToggleProtection() },
                    colors = SwitchDefaults.colors(checkedThumbColor = RgWhite, checkedTrackColor = RgRed, uncheckedThumbColor = RgTextSecondary, uncheckedTrackColor = RgCard)
                )
            }
        }
    }
}

@Composable
private fun StatusStrip(protectionEnabled: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        StatusTile("BLOCKED", StatisticsManager.blockedCount.toString(), RgRed, Modifier.weight(1f))
        StatusTile("ALLOWED", StatisticsManager.allowedCount.toString(), RgSuccess, Modifier.weight(1f))
        StatusTile("UPTIME", StatisticsManager.formatUptime(), if (protectionEnabled) RgSuccess else RgTextSecondary, Modifier.weight(1f))
    }
}

@Composable
private fun StatusTile(label: String, value: String, accent: Color, modifier: Modifier = Modifier) {
    Column(modifier = modifier.clip(RoundedCornerShape(16.dp)).background(RgCard).border(1.dp, RgBorder, RoundedCornerShape(16.dp)).padding(14.dp)) {
        Text(label, color = RgTextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Medium, letterSpacing = 1.5.sp)
        Spacer(Modifier.height(4.dp))
        Text(value, color = accent, fontSize = 20.sp, fontWeight = FontWeight.Black)
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(text, color = RgTextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Medium, letterSpacing = 2.sp, modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp))
}

@Composable
private fun ShortcutCard(shortcut: Shortcut, modifier: Modifier = Modifier) {
    Box(modifier = modifier.clip(RoundedCornerShape(18.dp)).background(RgCard).border(1.dp, RgBorder, RoundedCornerShape(18.dp)).clickable { shortcut.onClick() }) {
        Column(modifier = Modifier.padding(16.dp)) {
            Icon(shortcut.icon, null, tint = RgRed, modifier = Modifier.size(22.dp))
            Spacer(Modifier.height(10.dp))
            Text(shortcut.title, color = RgWhite, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(2.dp))
            Text(shortcut.subtitle, color = RgTextSecondary, fontSize = 11.sp)
        }
    }
}