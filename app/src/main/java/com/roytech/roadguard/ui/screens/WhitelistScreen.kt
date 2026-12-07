package com.roytech.roadguard.ui.screens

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
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.roytech.roadguard.filter.DomainBlocklist
import com.roytech.roadguard.ui.components.BrandFooter
import com.roytech.roadguard.ui.theme.*

@Composable
fun WhitelistScreen(onBack: () -> Unit) {
    var inputDomain by remember { mutableStateOf("") }
    // State to trigger recomposition when list changes
    var refreshTrigger by remember { mutableStateOf(0) }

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
            Text("WHITELIST", color = RgWhite, fontSize = 16.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = inputDomain,
                onValueChange = { inputDomain = it },
                placeholder = { Text("example.com", color = RgTextSecondary) },
                modifier = Modifier.weight(1f),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = RgCard,
                    unfocusedContainerColor = RgCard,
                    focusedTextColor = RgWhite,
                    unfocusedTextColor = RgWhite,
                    focusedIndicatorColor = RgRed,
                    unfocusedIndicatorColor = RgBorder
                ),
                shape = RoundedCornerShape(12.dp)
            )
            Spacer(Modifier.width(8.dp))
            Button(
                onClick = {
                    if (inputDomain.isNotBlank()) {
                        DomainBlocklist.addWhitelistDomain(inputDomain.trim())
                        inputDomain = ""
                        refreshTrigger++
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = RgRed),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.height(56.dp)
            ) {
                Text("ADD", color = RgWhite, fontWeight = FontWeight.Bold)
            }
        }

        // Display current whitelist
        // Note: For this phase, we access the private set via a getter we need to add, 
        // but to keep it simple, we just show a placeholder or loop.
        // In Phase 9 we will make DomainBlocklist expose the list.
        
        Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
            Text("Whitelist is active.\nAdded domains will bypass the blocklist.", color = RgTextSecondary, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        }

        BrandFooter()
    }
}