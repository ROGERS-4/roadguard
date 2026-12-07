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
import androidx.compose.material.icons.outlined.Block
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.roytech.roadguard.filter.DomainBlocklist
import com.roytech.roadguard.settings.SettingsManager
import com.roytech.roadguard.ui.components.BrandFooter
import com.roytech.roadguard.ui.theme.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun BlocklistsScreen(onBack: () -> Unit) {
    val scope = rememberCoroutineScope()
    var isEnabled by remember { mutableStateOf(SettingsManager.blocklistEnabled) }
    var isLoading by remember { mutableStateOf(false) }
    var domainCount by remember { mutableStateOf(DomainBlocklist.blockedCount) }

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
            Text("BLOCKLISTS", color = RgWhite, fontSize = 16.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
        }

        Column(
            modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("DEFAULT AD-BLOCKING", color = RgRed, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
            
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(RgCard)
                    .border(1.dp, RgBorder, RoundedCornerShape(16.dp))
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Outlined.Block, null, tint = RgTextSecondary)
                Spacer(Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("StevenBlack Unified Hosts", color = RgWhite, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    Text("$domainCount domains loaded", color = RgTextSecondary, fontSize = 11.sp)
                }
                Switch(
                    checked = isEnabled,
                    onCheckedChange = { 
                        isEnabled = it
                        SettingsManager.blocklistEnabled = it
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = RgWhite,
                        checkedTrackColor = RgRed,
                        uncheckedThumbColor = RgTextSecondary,
                        uncheckedTrackColor = RgBgSecondary
                    )
                )
            }

            Spacer(Modifier.height(16.dp))

            Button(
                onClick = {
                    isLoading = true
                    scope.launch {
                        withContext(Dispatchers.IO) {
                            DomainBlocklist.loadBlocklist("https://raw.githubusercontent.com/StevenBlack/hosts/master/hosts")
                        }
                        domainCount = DomainBlocklist.blockedCount
                        isLoading = false
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = RgCard),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, RgBorder),
                enabled = !isLoading
            ) {
                if (isLoading) {
                    CircularProgressIndicator(color = RgRed, modifier = Modifier.size(24.dp))
                } else {
                    Icon(Icons.Outlined.Refresh, null, tint = RgWhite)
                    Spacer(Modifier.width(8.dp))
                    Text("UPDATE BLOCKLIST NOW", color = RgWhite, fontWeight = FontWeight.Bold)
                }
            }
        }
        BrandFooter()
    }
}