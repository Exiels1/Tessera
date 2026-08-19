package com.exiels.tessera.ui.auth

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.exiels.tessera.ui.theme.LocalTesseraColors
import com.exiels.tessera.ui.theme.WordmarkStyle
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(navController: NavController) {
    val colors = LocalTesseraColors.current
    val infiniteTransition = rememberInfiniteTransition(label = "splash")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 0.8f,
        animationSpec = infiniteRepeatable(
            animation = tween(2500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ), label = "alpha"
    )

    LaunchedEffect(Unit) {
        delay(3000)
        navController.navigate("login") {
            popUpTo("splash") { inclusive = true }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.radialGradient(
                    colors = listOf(colors.Primary.copy(alpha = 0.1f * alpha), Color.Transparent)
                )
            )
            .background(colors.Background),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "TESSERA",
                style = WordmarkStyle.copy(
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 6.sp
                ),
                color = colors.TextPrimary
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "THE DAILY FIT ENGINE",
                style = WordmarkStyle.copy(
                    fontSize = 10.sp,
                    letterSpacing = 4.sp,
                    fontWeight = FontWeight.Medium
                ),
                color = colors.TextSecondary.copy(alpha = 0.6f)
            )
        }
    }
}
