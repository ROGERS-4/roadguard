package com.roytech.roadguard.floating

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.OpenInNew
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.roytech.roadguard.statistics.StatisticsManager
import com.roytech.roadguard.ui.theme.*

@Composable
fun FloatingBubble(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(56.dp)
            .clip(CircleShape)
            .background(RgRed)
            .border(2.dp, RgWhite, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Outlined.Security,
            contentDescription = "ROADGUARD",
            tint = RgWhite,
            modifier = Modifier.size(32.dp).clickable { onClick() }
        )
    }
}

@Composable
fun ExpandedPanel(
    isProtectionActive: Boolean,
    onToggleProtection: () -> Unit,
    onOpenApp: () -> Unit,
    onClose: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(280.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(RgBgPrimary)
            .border(1.dp, RgBorder, RoundedCornerShape(24.dp))
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("ROADGUARD", color = RgWhite, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
            Icon(
                imageVector = Icons.Outlined.Close,
                contentDescription = "Close",
                tint = RgTextSecondary,
                modifier = Modifier.clickable { onClose() }
            )
        }

        Spacer(Modifier.height(16.dp))
        
        Text(
            text = if (isProtectionActive) "PROTECTION ACTIVE" else "PROTECTION INACTIVE",
            color = if (isProtectionActive) RgSuccess else RgRed,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp
        )

        Spacer(Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(RgCard).padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Blocked Requests", color = RgTextSecondary, fontSize = 12.sp)
            Text(StatisticsManager.blockedCount.toString(), color = RgRed, fontWeight = FontWeight.Bold)
        }

        Spacer(Modifier.height(16.dp))

        Button(
            onClick = onToggleProtection,
            modifier = Modifier.fillMaxWidth().height(40.dp),
            colors = ButtonDefaults.buttonColors(containerColor = if (isProtectionActive) RgCard else RgRed),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(if (isProtectionActive) "DISABLE" else "ENABLE", color = RgWhite, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(Modifier.height(8.dp))

        OutlinedButton(
            onClick = onOpenApp,
            modifier = Modifier.fillMaxWidth().height(40.dp),
            shape = RoundedCornerShape(12.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, RgBorder)
        ) {
            Icon(Icons.Outlined.OpenInNew, null, tint = RgWhite, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text("OPEN DASHBOARD", color = RgWhite, fontSize = 12.sp)
        }
    }
}