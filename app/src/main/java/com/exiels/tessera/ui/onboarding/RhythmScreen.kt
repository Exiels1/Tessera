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
fun RhythmScreen(navController: NavController) {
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
                text = "What rhythm\nguides your day?",
                fontSize = 32.sp,
                fontFamily = FontFamily.Serif,
                color = colors.TextPrimary,
                lineHeight = 36.sp
            )

            Spacer(modifier = Modifier.height(48.dp))

            RhythmCard(
                title = "Structured",
                description = "Precise, deliberate, and high-contrast.",
                onClick = { navController.navigate("focus") }
            )

            Spacer(modifier = Modifier.height(24.dp))

            RhythmCard(
                title = "Fluid",
                description = "Organic, adaptive, and soft-edged.",
                onClick = { navController.navigate("focus") }
            )
        }
    }
}

@Composable
fun RhythmCard(
    title: String,
    description: String,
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
                text = title,
                fontSize = 20.sp,
                fontWeight = FontWeight.Medium,
                color = colors.Primary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = description,
                fontSize = 14.sp,
                color = colors.TextSecondary
            )
        }
    }
}
