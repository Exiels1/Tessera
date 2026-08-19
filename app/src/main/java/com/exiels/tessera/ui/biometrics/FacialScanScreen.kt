package com.exiels.tessera.ui.biometrics

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Face
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.exiels.tessera.ui.components.GlassCard
import com.exiels.tessera.ui.theme.LocalTesseraColors
import com.exiels.tessera.ui.theme.TesseraTypography
import kotlinx.coroutines.delay

/**
 * Facial Topography — Biometric scan (Phase 4).
 * High-fidelity placeholder for the face scanning flow.
 * Aligns with Kester's Vision AI design language.
 */
@Composable
fun FacialScanScreen(navController: NavController) {
    val colors = LocalTesseraColors.current
    var isAnalyzing by remember { mutableStateOf(false) }
    var scanComplete by remember { mutableStateOf(false) }

    // Scan line animation
    val infiniteTransition = rememberInfiniteTransition(label = "scan")
    val scanPos by infiniteTransition.animateFloat(
        initialValue = 0.2f,
        targetValue = 0.8f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ), label = "scan_pos"
    )

    LaunchedEffect(Unit) {
        delay(4000)
        isAnalyzing = true
        delay(3000)
        scanComplete = true
        delay(1000)
        navController.navigate("calibration")
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.Background)
    ) {
        // Viewfinder Area
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = colors.TextSecondary)
                }
                
                Text(
                    text = "FACIAL TOPOGRAPHY",
                    fontSize = 12.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = colors.Primary,
                    letterSpacing = 2.sp
                )
                
                Spacer(modifier = Modifier.size(40.dp)) // Balance
            }

            Spacer(modifier = Modifier.height(48.dp))

            // Instruction
            Text(
                text = if (isAnalyzing) "ANALYZING BIOMETRICS" else "ALIGN FACE WITHIN FRAME",
                style = TesseraTypography.labelMedium,
                color = if (isAnalyzing) colors.Primary else colors.TextSecondary,
                letterSpacing = 1.sp
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Viewfinder
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(32.dp))
                    .background(colors.Surface)
                    .border(1.dp, colors.Divider, RoundedCornerShape(32.dp)),
                contentAlignment = Alignment.Center
            ) {
                // Mock Camera Feed
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(colors.SurfaceAlt.copy(alpha = 0.4f))
                )

                // Face Oval Guide
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val ovalWidth = size.width * 0.6f
                    val ovalHeight = size.height * 0.6f
                    val left = (size.width - ovalWidth) / 2
                    val top = (size.height - ovalHeight) / 2
                    
                    drawOval(
                        color = if (isAnalyzing) colors.Primary.copy(alpha = 0.4f) else colors.Divider,
                        topLeft = Offset(left, top),
                        size = Size(ovalWidth, ovalHeight),
                        style = Stroke(width = 2.dp.toPx())
                    )

                    if (!scanComplete) {
                        val y = top + (ovalHeight * scanPos)
                        drawLine(
                            brush = Brush.horizontalGradient(
                                listOf(Color.Transparent, colors.Primary, Color.Transparent)
                            ),
                            start = Offset(left, y),
                            end = Offset(left + ovalWidth, y),
                            strokeWidth = 3.dp.toPx()
                        )
                    }
                }

                // Corner Brackets
                BiometricBrackets(colors.Primary.copy(alpha = 0.3f))
                
                if (isAnalyzing) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(colors.Primary.copy(alpha = 0.05f))
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Biometric Data Card
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp),
                cornerRadius = 24.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        BiometricNode("NODE_X", if (isAnalyzing) "128.4" else "---", colors)
                        BiometricNode("NODE_Y", if (isAnalyzing) "94.2" else "---", colors)
                        BiometricNode("DEPTH", if (isAnalyzing) "0.82m" else "---", colors)
                        BiometricNode("SYMMETRY", if (isAnalyzing) "98%" else "---", colors)
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        LinearProgressIndicator(
                            progress = { if (scanComplete) 1f else if (isAnalyzing) 0.7f else 0.3f },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                                .clip(CircleShape),
                            color = colors.Primary,
                            trackColor = colors.SurfaceAlt
                        )
                        Text(
                            text = if (scanComplete) "SCAN COMPLETE" else if (isAnalyzing) "MAPPING MESH..." else "WAITING FOR ALIGNMENT",
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            color = colors.TextSecondary,
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun BiometricNode(label: String, value: String, colors: com.exiels.tessera.ui.theme.TesseraColors) {
    Column {
        Text(
            text = label,
            fontSize = 9.sp,
            fontFamily = FontFamily.Monospace,
            color = colors.TextSecondary.copy(alpha = 0.6f)
        )
        Text(
            text = value,
            fontSize = 14.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            color = colors.TextPrimary
        )
    }
}

@Composable
fun BiometricBrackets(color: Color) {
    Canvas(modifier = Modifier.fillMaxSize().padding(32.dp)) {
        val b = 24.dp.toPx()
        val s = 1.5.dp.toPx()
        
        // TL
        drawLine(color, Offset(0f, b), Offset(0f, 0f), s)
        drawLine(color, Offset(0f, 0f), Offset(b, 0f), s)
        // TR
        drawLine(color, Offset(size.width - b, 0f), Offset(size.width, 0f), s)
        drawLine(color, Offset(size.width, 0f), Offset(size.width, b), s)
        // BL
        drawLine(color, Offset(0f, size.height - b), Offset(0f, size.height), s)
        drawLine(color, Offset(0f, size.height), Offset(b, size.height), s)
        // BR
        drawLine(color, Offset(size.width - b, size.height), Offset(size.width, size.height), s)
        drawLine(color, Offset(size.width, size.height - b), Offset(size.width, size.height), s)
    }
}
