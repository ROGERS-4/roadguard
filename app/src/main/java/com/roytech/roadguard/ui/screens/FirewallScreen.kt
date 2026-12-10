package com.roytech.roadguard.ui.screens

import android.content.Intent
import android.graphics.drawable.Drawable
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Block
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import com.roytech.roadguard.settings.SettingsManager
import com.roytech.roadguard.ui.components.BrandFooter
import com.roytech.roadguard.ui.theme.*
import com.roytech.roadguard.vpn.AdFilterVpnService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class AppInfo(val name: String, val packageName: String, val icon: Drawable?)

@Composable
fun FirewallScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    var installedApps by remember { mutableStateOf<List<AppInfo>>(emptyList()) }
    
    // Load from persistent settings
    var bypassedApps by remember { mutableStateOf(SettingsManager.bypassedApps) }
    var blockedApps by remember { mutableStateOf(SettingsManager.blockedApps) }
    
    var isLoading by remember { mutableStateOf(true) }
    var searchQuery by remember { mutableStateOf("") }
    
    // Global toggles
    var firewallEnabled by remember { mutableStateOf(SettingsManager.firewallEnabled) }
    var wifiEnabled by remember { mutableStateOf(SettingsManager.firewallWifiEnabled) }
    var mobileEnabled by remember { mutableStateOf(SettingsManager.firewallMobileEnabled) }

    LaunchedEffect(Unit) {
        val apps = withContext(Dispatchers.IO) {
            val pm = context.packageManager
            val intent = Intent(Intent.ACTION_MAIN, null).addCategory(Intent.CATEGORY_LAUNCHER)
            val resolveInfos = pm.queryIntentActivities(intent, 0)
            resolveInfos.map {
                AppInfo(it.loadLabel(pm).toString(), it.activityInfo.packageName, it.loadIcon(pm))
            }.sortedBy { it.name.lowercase() }
        }
        installedApps = apps
        isLoading = false
    }

    Column(modifier = Modifier.fillMaxSize().background(RgBgPrimary)) {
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
            Text("FIREWALL SYSTEM", color = RgWhite, fontSize = 16.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
        }

        // Global Kill-Switch
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Global Firewall", color = RgWhite, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            Switch(
                checked = firewallEnabled,
                onCheckedChange = { 
                    firewallEnabled = it
                    SettingsManager.firewallEnabled = it
                    if (it) {
                        val intent = Intent(context, AdFilterVpnService::class.java).apply { action = AdFilterVpnService.ACTION_START }
                        context.startForegroundService(intent)
                    } else {
                        val intent = Intent(context, AdFilterVpnService::class.java).apply { action = AdFilterVpnService.ACTION_STOP }
                        context.startService(intent)
                    }
                },
                colors = SwitchDefaults.colors(checkedThumbColor = RgWhite, checkedTrackColor = RgRed, uncheckedThumbColor = RgTextSecondary, uncheckedTrackColor = RgBgSecondary)
            )
        }

        // Wi-Fi and Mobile Toggles
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.Wifi, null, tint = RgTextSecondary, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Switch(
                    checked = wifiEnabled,
                    onCheckedChange = { 
                        wifiEnabled = it
                        SettingsManager.firewallWifiEnabled = it
                        // Restart VPN to apply network rules immediately
                        val intent = Intent(context, AdFilterVpnService::class.java).apply { action = AdFilterVpnService.ACTION_RESTART }
                        context.startForegroundService(intent)
                    },
                    colors = SwitchDefaults.colors(checkedThumbColor = RgWhite, checkedTrackColor = RgRed, uncheckedThumbColor = RgTextSecondary, uncheckedTrackColor = RgBgSecondary)
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.Block, null, tint = RgTextSecondary, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Switch(
                    checked = mobileEnabled,
                    onCheckedChange = { 
                        mobileEnabled = it
                        SettingsManager.firewallMobileEnabled = it
                        // Restart VPN to apply network rules immediately
                        val intent = Intent(context, AdFilterVpnService::class.java).apply { action = AdFilterVpnService.ACTION_RESTART }
                        context.startForegroundService(intent)
                    },
                    colors = SwitchDefaults.colors(checkedThumbColor = RgWhite, checkedTrackColor = RgRed, uncheckedThumbColor = RgTextSecondary, uncheckedTrackColor = RgBgSecondary)
                )
            }
        }

        // Search Bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(top = 8.dp),
            placeholder = { Text("Search apps...", color = RgTextSecondary) },
            leadingIcon = { Icon(Icons.Outlined.Search, null, tint = RgTextSecondary) },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = RgCard,
                unfocusedContainerColor = RgCard,
                focusedTextColor = RgWhite,
                unfocusedTextColor = RgWhite,
                focusedIndicatorColor = RgRed,
                unfocusedIndicatorColor = RgBorder
            )
        )

        // Filtered List
        val filteredApps = installedApps.filter { 
            it.name.contains(searchQuery, ignoreCase = true) || 
            it.packageName.contains(searchQuery, ignoreCase = true) 
        }

        if (isLoading) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = RgRed)
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filteredApps) { app ->
                    val isBypassed = bypassedApps.contains(app.packageName)
                    val isBlocked = blockedApps.contains(app.packageName)
                    
                    Row(
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(RgCard).border(1.dp, RgBorder, RoundedCornerShape(16.dp)).padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        app.icon?.let {
                            Image(
                                bitmap = it.toBitmap(96, 96).asImageBitmap(),
                                contentDescription = null,
                                modifier = Modifier.size(40.dp).clip(RoundedCornerShape(8.dp))
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(app.name, color = RgWhite, fontSize = 14.sp, fontWeight = FontWeight.Medium, maxLines = 1)
                            Text(app.packageName, color = RgTextSecondary, fontSize = 10.sp, maxLines = 1)
                        }
                        
                        IconButton(
                            onClick = {
                                bypassedApps = if (isBypassed) bypassedApps - app.packageName else bypassedApps + app.packageName
                                blockedApps = blockedApps - app.packageName
                                SettingsManager.bypassedApps = bypassedApps
                                SettingsManager.blockedApps = blockedApps
                                val intent = Intent(context, AdFilterVpnService::class.java).apply { action = AdFilterVpnService.ACTION_RESTART }
                                context.startForegroundService(intent)
                            }
                        ) {
                            Icon(Icons.Outlined.Wifi, "Bypass", tint = if (isBypassed) RgSuccess else RgTextSecondary)
                        }

                        IconButton(
                            onClick = {
                                blockedApps = if (isBlocked) blockedApps - app.packageName else blockedApps + app.packageName
                                bypassedApps = bypassedApps - app.packageName
                                SettingsManager.bypassedApps = bypassedApps
                                SettingsManager.blockedApps = blockedApps
                                val intent = Intent(context, AdFilterVpnService::class.java).apply { action = AdFilterVpnService.ACTION_RESTART }
                                context.startForegroundService(intent)
                            }
                        ) {
                            Icon(Icons.Outlined.Block, "Block", tint = if (isBlocked) RgRed else RgTextSecondary)
                        }
                    }
                }
            }
        }
        BrandFooter()
    }
}