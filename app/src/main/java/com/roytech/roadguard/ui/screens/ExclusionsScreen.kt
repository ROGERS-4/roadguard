package com.roytech.roadguard.ui.screens

import android.content.Intent
import android.graphics.drawable.Drawable
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.roytech.roadguard.ui.theme.RgBgPrimary
import com.roytech.roadguard.ui.theme.RgBgSecondary
import com.roytech.roadguard.ui.theme.RgBorder
import com.roytech.roadguard.ui.theme.RgCard
import com.roytech.roadguard.ui.theme.RgRed
import com.roytech.roadguard.ui.theme.RgTextSecondary
import com.roytech.roadguard.ui.theme.RgWhite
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
    var excludedApps by remember { mutableStateOf<Set<String>>(AdFilterVpnService.excludedPackages.toSet()) }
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
            Text("APP EXCLUSIONS", color = RgWhite, fontSize = 16.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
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
                items(installedApps) { app ->
                    val isExcluded = excludedApps.contains(app.packageName)
                    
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
                            Text(app.name, color = RgWhite, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                            Text(app.packageName, color = RgTextSecondary, fontSize = 10.sp, maxLines = 1)
                        }
                        Switch(
                            checked = isExcluded,
                            onCheckedChange = { isChecked ->
                                // 1. Update the local UI state
                                excludedApps = if (isChecked) {
                                    excludedApps + app.packageName
                                } else {
                                    excludedApps - app.packageName
                                }
                                
                                // 2. Push the new list to the VPN service memory
                                AdFilterVpnService.excludedPackages.clear()
                                AdFilterVpnService.excludedPackages.addAll(excludedApps)
                                
                                // 3. Restart the VPN so the new routing rules take effect
                                val intent = Intent(context, AdFilterVpnService::class.java).apply {
                                    action = AdFilterVpnService.ACTION_START
                                }
                                context.startForegroundService(intent)
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = RgWhite,
                                checkedTrackColor = RgRed,
                                uncheckedThumbColor = RgTextSecondary,
                                uncheckedTrackColor = RgBgSecondary
                            )
                        )
                    }
                }
            }
        }
        BrandFooter()
    }
}