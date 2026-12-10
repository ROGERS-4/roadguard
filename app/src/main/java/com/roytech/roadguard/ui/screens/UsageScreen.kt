package com.roytech.roadguard.ui.screens

import android.content.Intent
import android.provider.Settings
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
import androidx.compose.material.icons.outlined.ArrowDownward
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.material.icons.outlined.DataUsage
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.roytech.roadguard.ui.components.BrandFooter
import com.roytech.roadguard.ui.theme.*
import com.roytech.roadguard.usage.AppUsage
import com.roytech.roadguard.usage.UsageStatsHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun UsageScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    var hasPermission by remember { mutableStateOf(UsageStatsHelper.hasUsagePermission(context)) }
    var usageList by remember { mutableStateOf<List<AppUsage>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(hasPermission) {
        if (hasPermission) {
            isLoading = true
            usageList = withContext(Dispatchers.IO) {
                UsageStatsHelper.getTodayUsage(context)
            }
            isLoading = false
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(RgBgPrimary)) {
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
            Text("DATA USAGE", color = RgWhite, fontSize = 16.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
        }

        if (!hasPermission) {
            // Permission Request Screen
            Column(
                modifier = Modifier.weight(1f).fillMaxWidth().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(Icons.Outlined.DataUsage, null, tint = RgRed, modifier = Modifier.size(64.dp))
                Spacer(Modifier.height(24.dp))
                Text("Usage Access Required", color = RgWhite, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Text(
                    "To monitor data usage, ROADGUARD needs permission to view app network statistics. This data stays on your device.",
                    color = RgTextSecondary,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(32.dp))
                Button(
                    onClick = {
                        val intent = Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)
                        context.startActivity(intent)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RgRed),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.height(56.dp)
                ) {
                    Text("GRANT PERMISSION", color = RgWhite, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(16.dp))
                TextButton(onClick = { hasPermission = UsageStatsHelper.hasUsagePermission(context) }) {
                    Text("CHECK AGAIN", color = RgTextSecondary)
                }
            }
        } else if (isLoading) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = RgRed)
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (usageList.isEmpty()) {
                    item {
                        Text("No data usage recorded in the last 24 hours.", color = RgTextSecondary, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
                    }
                } else {
                    items(usageList) { app ->
                        Row(
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(RgCard).border(1.dp, RgBorder, RoundedCornerShape(16.dp)).padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(app.name, color = RgWhite, fontSize = 14.sp, fontWeight = FontWeight.Medium, maxLines = 1)
                                Spacer(Modifier.height(4.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Outlined.ArrowDownward, null, tint = RgSuccess, modifier = Modifier.size(12.dp))
                                        Spacer(Modifier.width(2.dp))
                                        Text(UsageStatsHelper.formatBytes(app.rxBytes), color = RgTextSecondary, fontSize = 10.sp)
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Outlined.ArrowUpward, null, tint = RgRed, modifier = Modifier.size(12.dp))
                                        Spacer(Modifier.width(2.dp))
                                        Text(UsageStatsHelper.formatBytes(app.txBytes), color = RgTextSecondary, fontSize = 10.sp)
                                    }
                                }
                            }
                            Text(UsageStatsHelper.formatBytes(app.totalBytes), color = RgWhite, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
        BrandFooter()
    }
}