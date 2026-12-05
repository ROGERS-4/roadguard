package com.roytech.roadguard.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.Block
import androidx.compose.material.icons.outlined.Dns
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.roytech.roadguard.ui.components.BrandFooter
import com.roytech.roadguard.ui.components.RoadGuardLogo
import com.roytech.roadguard.ui.theme.RgBgPrimary
import com.roytech.roadguard.ui.theme.RgBgSecondary
import com.roytech.roadguard.ui.theme.RgBorder
import com.roytech.roadguard.ui.theme.RgCard
import com.roytech.roadguard.ui.theme.RgRed
import com.roytech.roadguard.ui.theme.RgRedDark
import com.roytech.roadguard.ui.theme.RgRedSoft
import com.roytech.roadguard.ui.theme.RgSuccess
import com.roytech.roadguard.ui.theme.RgTextSecondary
import com.roytech.roadguard.ui.theme.RgWhite

@Composable
fun DashboardScreen(
    protectionEnabled: Boolean,
    onToggleProtection: () -> Unit,
    onOpenGaming: () -> Unit,
    onOpenStatistics: () -> Unit,
    onOpenBlocklists: () -> Unit,
    onOpenWhitelist: () -> Unit,
    onOpenDns: () -> Unit,
    onOpenExclusions: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAbout: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(RgBgPrimary),
        contentPadding = PaddingValues(bottom = 24.dp)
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
            Shortcut("DNS", "Resolvers", Icons.Outlined.Dns, onOpenDns),
            Shortcut("Exclusions", "Bypassed apps", Icons.Outlined.Apps, onOpenExclusions),
            Shortcut("Settings", "All preferences", Icons.Outlined.Settings, onOpenSettings),
            Shortcut("About", "RoyTech Devs", Icons.Outlined.Info, onOpenAbout)
        )

        items(shortcuts.chunked(2)) { row ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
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
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            RoadGuardLogo(size = 46.dp)
            Spacer(Modifier.width(12.dp))
            Column {
                Text(
                    text = "ROADGUARD",
                    color = RgWhite,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 4.sp
                )
                Text(
                    text = "YOUR GAME. YOUR CONTROL.",
                    color = RgTextSecondary,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 2.sp
                )
            }
        }
    }
}

@Composable
private fun ShieldCard(
    protectionEnabled: Boolean,
    onToggleProtection: () -> Unit
) {
    val pulseAlpha by animateFloatAsState(
        targetValue = if (protectionEnabled) 0.35f else 0.10f,
        label = "shieldPulse"
    )
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.verticalGradient(
                    listOf(RgBgSecondary, RgBgPrimary)
                )
            )
            .border(1.dp, RgBorder, RoundedCornerShape(24.dp))
            .padding(22.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .size(140.dp)
                    .clip(CircleShape)
                    .background(RgRedSoft.copy(alpha = pulseAlpha)),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(96.dp)
                        .clip(CircleShape)
                        .background(
                            if (protectionEnabled)
                                Brush.radialGradient(listOf(RgRed, RgRedDark))
                            else
                                Brush.radialGradient(listOf(RgCard, RgBgSecondary))
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Security,
                        contentDescription = null,
                        tint = if (protectionEnabled) RgWhite else RgTextSecondary,
                        modifier = Modifier.size(46.dp)
                    )
                }
            }

            Spacer(Modifier.height(18.dp))

            Text(
                text = if (protectionEnabled) "PROTECTION ACTIVE" else "PROTECTION INACTIVE",
                color = if (protectionEnabled) RgRed else RgTextSecondary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 3.sp
            )

            Spacer(Modifier.height(6.dp))

            Text(
                text = if (protectionEnabled) "DNS filtering is running" else "Tap to enable DNS protection",
                color = RgTextSecondary,
                fontSize = 12.sp
            )

            Spacer(Modifier.height(18.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(RgCard)
                    .border(1.dp, RgBorder, RoundedCornerShape(50))
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text(
                    text = if (protectionEnabled) "ON" else "OFF",
                    color = if (protectionEnabled) RgSuccess else RgTextSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp
                )
                Spacer(Modifier.width(12.dp))
                Switch(
                    checked = protectionEnabled,
                    onCheckedChange = { onToggleProtection() },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = RgWhite,
                        checkedTrackColor = RgRed,
                        uncheckedThumbColor = RgTextSecondary,
                        uncheckedTrackColor = RgCard
                    )
                )
            }
        }
    }
}

@Composable
private fun StatusStrip(protectionEnabled: Boolean) {
    AnimatedVisibility(
        visible = true,
        enter = fadeIn(),
        exit = fadeOut()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            StatusTile(
                label = "BLOCKED",
                value = "0",
                accent = RgRed,
                modifier = Modifier.weight(1f)
            )
            StatusTile(
                label = "ALLOWED",
                value = "0",
                accent = RgSuccess,
                modifier = Modifier.weight(1f)
            )
            StatusTile(
                label = "UPTIME",
                value = "—",
                accent = if (protectionEnabled) RgSuccess else RgTextSecondary,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun StatusTile(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(RgCard)
            .border(1.dp, RgBorder, RoundedCornerShape(16.dp))
            .padding(14.dp)
    ) {
        Text(label, color = RgTextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Medium, letterSpacing = 1.5.sp)
        Spacer(Modifier.height(4.dp))
        Text(value, color = accent, fontSize = 20.sp, fontWeight = FontWeight.Black)
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        color = RgTextSecondary,
        fontSize = 11.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 2.sp,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
    )
}

@Composable
private fun ShortcutCard(shortcut: Shortcut, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(RgCard)
            .border(1.dp, RgBorder, RoundedCornerShape(18.dp))
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
        ) {
            Icon(
                imageVector = shortcut.icon,
                contentDescription = null,
                tint = RgRed,
                modifier = Modifier.size(22.dp)
            )
            Spacer(Modifier.height(10.dp))
            Text(shortcut.title, color = RgWhite, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(2.dp))
            Text(shortcut.subtitle, color = RgTextSecondary, fontSize = 11.sp, modifier = Modifier.alpha(0.9f))
        }
    }
}