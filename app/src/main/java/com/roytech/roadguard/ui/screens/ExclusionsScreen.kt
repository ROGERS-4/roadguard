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
import com.roytech.roadguard.ui.components.BrandFooter
import com.roytech.roadguard.ui.theme.*
import com.roytech.roadguard.vpn.AdFilterVpnService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class AppInfo(
    val name: String,
    val packageName: String,
    val icon: Drawable?
)

@Composable
fun ExclusionsScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    var installedApps by remember { mutableStateOf<List<AppInfo>>(emptyList()) }
    
    // Two distinct sets for the new feature
    var bypassedApps by remember { mutableStateOf<Set<String>>(AdFilterVpnService.bypassedPackages.toSet()) }
    var blockedApps by remember { mutableStateOf<Set<String>>(AdFilterVpnService.blockedPackages.toSet()) }
    
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        val apps = withContext(Dispatchers.IO) {
            val pm = context.packageManager
            val intent = Intent(Intent.ACTION_MAIN, null).addCategory(Intent.CATEGORY_LAUNCHER)
            val resolveInfos = pm.queryIntentActivities(intent, 0)
            
            resolveInfos.map {
                AppInfo(
                    name = it.loadLabel(pm).toString(),
                    packageName = it.activityInfo.packageName,
                    icon = it.loadIcon(pm)
                )
            }.sortedBy { it.name.lowercase() }
        }
        installedApps = apps
        isLoading = false
    }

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
            Text("APP NETWORK CONTROL", color = RgWhite, fontSize = 16.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
        }

        // Helper text
        Text(
            "Toggle Bypass to let an app skip the VPN. Toggle Block to cut off its internet entirely.",
            color = RgTextSecondary,
            fontSize = 11.sp,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
        )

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
                items(installedApps) { app ->
                    val isBypassed = bypassedApps.contains(app.packageName)
                    val isBlocked = blockedApps.contains(app.packageName)
                    
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(RgCard)
                            .border(1.dp, RgBorder, RoundedCornerShape(16.dp))
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        app.icon?.let { drawable ->
                            Image(
                                bitmap = drawable.toBitmap(96, 96).asImageBitmap(),
                                contentDescription = null,
                                modifier = Modifier.size(40.dp).clip(RoundedCornerShape(8.dp))
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(app.name, color = RgWhite, fontSize = 14.sp, fontWeight = FontWeight.Medium, maxLines = 1)
                            Text(app.packageName, color = RgTextSecondary, fontSize = 10.sp, maxLines = 1)
                        }
                        
                        // Bypass Toggle (Internet works, skips VPN)
                        IconButton(
                            onClick = {
                                bypassedApps = if (isBypassed) {
                                    bypassedApps - app.packageName
                                } else {
                                    bypassedApps + app.packageName
                                }
                                blockedApps = blockedApps - app.packageName // Can't be both
                                updateVpnService(context, bypassedApps, blockedApps)
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Wifi,
                                contentDescription = "Bypass",
                                tint = if (isBypassed) RgSuccess else RgTextSecondary
                            )
                        }

                        // Block Toggle (No internet at all)
                        IconButton(
                            onClick = {
                                blockedApps = if (isBlocked) {
                                    blockedApps - app.packageName
                                } else {
                                    blockedApps + app.packageName
                                }
                                bypassedApps = bypassedApps - app.packageName // Can't be both
                                updateVpnService(context, bypassedApps, blockedApps)
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Block,
                                contentDescription = "Block",
                                tint = if (isBlocked) RgRed else RgTextSecondary
                            )
                        }
                    }
                }
            }
        }
        BrandFooter()
    }
}

private fun updateVpnService(context: android.content.Context, bypassed: Set<String>, blocked: Set<String>) {
    AdFilterVpnService.bypassedPackages.clear()
    AdFilterVpnService.bypassedPackages.addAll(bypassed)
    
    AdFilterVpnService.blockedPackages.clear()
    AdFilterVpnService.blockedPackages.addAll(blocked)
    
    val intent = Intent(context, AdFilterVpnService::class.java).apply {
        action = AdFilterVpnService.ACTION_START
    }
    context.startForegroundService(intent)
}