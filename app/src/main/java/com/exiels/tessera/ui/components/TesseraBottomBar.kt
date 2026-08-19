package com.exiels.tessera.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.exiels.tessera.ui.theme.LocalTesseraColors

@Composable
fun TesseraBottomBar(
    navController: NavController,
    activeRoute: String
) {
    val colors = LocalTesseraColors.current
    
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 24.dp)
            .height(72.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(colors.Surface)
            .border(1.dp, colors.Divider, RoundedCornerShape(24.dp)),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BottomNavItem(
                icon = Icons.Default.AutoAwesome,
                label = "Explore",
                isActive = activeRoute == "home",
                onClick = { if (activeRoute != "home") navController.navigate("home") }
            )
            BottomNavItem(
                icon = Icons.Default.Checkroom,
                label = "Style",
                isActive = activeRoute == "wardrobe",
                onClick = { if (activeRoute != "wardrobe") navController.navigate("wardrobe") }
            )
            BottomNavItem(
                icon = Icons.Default.Face6,
                label = "Skin",
                isActive = activeRoute == "skincare",
                onClick = { if (activeRoute != "skincare") navController.navigate("skincare") }
            )
            BottomNavItem(
                icon = Icons.Default.Person,
                label = "Profile",
                isActive = activeRoute == "settings",
                onClick = { if (activeRoute != "settings") navController.navigate("settings") }
            )
        }
    }
}

@Composable
private fun BottomNavItem(
    icon: ImageVector,
    label: String,
    isActive: Boolean,
    onClick: () -> Unit
) {
    val colors = LocalTesseraColors.current
    
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (isActive) colors.Primary else colors.TextSecondary.copy(alpha = 0.4f),
            modifier = Modifier.size(24.dp)
        )
        if (isActive) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = label,
                fontSize = 10.sp,
                color = colors.Primary,
                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
            )
        }
    }
}
