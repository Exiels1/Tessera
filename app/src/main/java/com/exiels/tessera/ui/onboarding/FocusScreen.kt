package com.exiels.tessera.ui.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.exiels.tessera.ui.components.GlassCard
import com.exiels.tessera.ui.theme.LocalTesseraColors

@Composable
fun FocusScreen(navController: NavController) {
    val colors = LocalTesseraColors.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.Background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp)
        ) {
            Spacer(modifier = Modifier.height(64.dp))
            
            Text(
                text = "Where should\nwe begin?",
                fontSize = 32.sp,
                fontFamily = FontFamily.Serif,
                color = colors.TextPrimary,
                lineHeight = 36.sp
            )

            Spacer(modifier = Modifier.height(48.dp))

            FocusCard(
                title = "Presence",
                subtitle = "WARDROBE & ATELIER",
                onClick = { navController.navigate("facial") }
            )

            Spacer(modifier = Modifier.height(16.dp))

            FocusCard(
                title = "Restoration",
                subtitle = "SKINCARE & RITUALS",
                onClick = { navController.navigate("facial") }
            )

            Spacer(modifier = Modifier.height(16.dp))

            FocusCard(
                title = "Refinement",
                subtitle = "GROOMING & HAIRCUT",
                onClick = { navController.navigate("facial") }
            )
        }
    }
}

@Composable
fun FocusCard(
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    val colors = LocalTesseraColors.current
    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Text(
                text = subtitle,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = colors.Primary,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = title,
                fontSize = 24.sp,
                fontWeight = FontWeight.Medium,
                color = colors.TextPrimary
            )
        }
    }
}
