package com.exiels.tessera.ui.onboarding

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Flare
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.exiels.tessera.ui.components.GlassCard
import com.exiels.tessera.ui.theme.LocalTesseraColors
import com.exiels.tessera.ui.theme.TesseraTypography

@Composable
fun CalibrationScreen(navController: NavController) {
    val colors = LocalTesseraColors.current

    // Liquid sphere animation
    val infiniteTransition = rememberInfiniteTransition(label = "calibration")
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ), label = "rotation"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.Background)
    ) {
        // Ambient glow
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = (-50).dp)
                .size(500.dp)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            colors.Primary.copy(alpha = 0.15f),
                            Color.Transparent
                        )
                    ),
                    shape = CircleShape
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 32.dp)
                .padding(top = 48.dp, bottom = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "CALIBRATION COMPLETE",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 1.1.sp,
                    color = colors.Primary.copy(alpha = 0.8f),
                    fontFamily = FontFamily.Monospace
                )
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = colors.TextSecondary
                    )
                }
            }

            // Main content - pushed up
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(top = 40.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // Liquid sphere
                Box(
                    modifier = Modifier
                        .size(180.dp)
                        .graphicsLayer { rotationZ = rotation }
                        .background(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    colors.Primary.copy(alpha = 0.8f),
                                    colors.Primary.copy(alpha = 0.4f), // Aura placeholder
                                    colors.Background
                                )
                            ),
                            shape = CircleShape
                        )
                        .background(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.2f),
                                    Color.Transparent
                                ),
                                radius = 0.6f
                            ),
                            shape = CircleShape
                        )
                )

                Spacer(modifier = Modifier.height(32.dp))

                // Title
                Text(
                    text = "Your space is set.",
                    style = TesseraTypography.displayLarge.copy(fontSize = 32.sp),
                    color = colors.TextPrimary,
                    lineHeight = 36.sp,
                    letterSpacing = (-0.64).sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Subtitle
                Text(
                    text = "Quiet, organic focus. Unstructured layers for a cool morning.",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.W400,
                    color = colors.TextSecondary.copy(alpha = 0.6f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 24.dp)
                )

                Spacer(modifier = Modifier.height(40.dp))

                // Preview card
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp),
                    cornerRadius = 32.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "TODAY'S PREVIEW — PRESENCE",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.W500,
                                letterSpacing = 1.2.sp,
                                color = colors.Primary.copy(alpha = 0.8f),
                                fontFamily = FontFamily.Monospace
                            )
                            Icon(
                                imageVector = Icons.Default.Flare,
                                contentDescription = null,
                                tint = colors.Primary,
                                modifier = Modifier.size(16.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Placeholder image
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .background(
                                    colors.Primary.copy(alpha = 0.05f),
                                    RoundedCornerShape(16.dp)
                                )
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Fluid Linen Overshirt & Tapered Slate Trousers",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.W500,
                            color = colors.TextPrimary
                        )
                    }
                }
            }

            // Button at bottom - properly sized and pushed up
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Button(
                    onClick = {
                        navController.navigate("home") {
                            popUpTo("calibration") { inclusive = true }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(9999.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.Primary,
                        contentColor = colors.OnPrimary
                    ),
                    elevation = ButtonDefaults.buttonElevation(
                        defaultElevation = 0.dp
                    )
                ) {
                    Text(
                        text = "Enter Today's Story →",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.W500,
                        letterSpacing = 0.15.sp
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Progress indicator
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(3) { index ->
                        Box(
                            modifier = Modifier
                                .size(if (index == 2) 16.dp else 8.dp, 4.dp)
                                .background(
                                    if (index == 2) colors.Primary else colors.OutlineVariant.copy(alpha = 0.3f),
                                    RoundedCornerShape(2.dp)
                                )
                        )
                        if (index < 2) {
                            Spacer(modifier = Modifier.width(4.dp))
                        }
                    }
                }
            }
        }
    }
}
