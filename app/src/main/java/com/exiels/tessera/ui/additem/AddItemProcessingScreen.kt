package com.exiels.tessera.ui.additem

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.exiels.tessera.ui.theme.LocalTesseraColors

/**
 * Vision AI — Processing screen (stage 2 of 3).
 * Shows the garment with a high-fidelity scanline animation and stepwise status.
 */
@Composable
fun AddItemProcessingScreen(
    navController: NavController,
    viewModel: AddItemViewModel
) {
    val colors = LocalTesseraColors.current
    val uiState by viewModel.uiState.collectAsState()

    // Trigger simulation
    LaunchedEffect(Unit) {
        viewModel.startProcessing()
    }

    // Auto-navigate when processing hits the end state
    LaunchedEffect(uiState.isProcessing, uiState.error) {
        if (!uiState.isProcessing && uiState.processingStep == 3 && uiState.error == null) {
            // delay(500) // brief hold on 100%
            navController.navigate("add_item_confirmation") {
                popUpTo("add_item_capture") { inclusive = true }
            }
        }
    }

    // Scanline animation
    val scanTransition = rememberInfiniteTransition(label = "scan")
    val scanPos by scanTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ), label = "scan_position"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.Background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(48.dp))

            Text(
                text = "ISOLATING PIECE",
                fontSize = 12.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                color = colors.Primary,
                letterSpacing = 2.sp
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Garment Container with Scanline
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(0.8f)
                    .clip(RoundedCornerShape(28.dp))
                    .background(colors.Surface)
                    .border(1.dp, colors.Divider, RoundedCornerShape(28.dp))
            ) {
                if (uiState.capturedImageUri != null) {
                    AsyncImage(
                        model = uiState.capturedImageUri,
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop,
                        alpha = 0.7f
                    )
                }

                // Animated Scanline
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val y = size.height * scanPos
                    drawLine(
                        brush = Brush.verticalGradient(
                            listOf(Color.Transparent, colors.Primary, Color.Transparent)
                        ),
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 4.dp.toPx()
                    )
                }
                
                // Corner accents (reusing bracket logic)
                Canvas(modifier = Modifier.fillMaxSize().padding(24.dp)) {
                    val bracket = 24.dp.toPx()
                    val stroke = Stroke(width = 1.dp.toPx())
                    val color = colors.Primary.copy(alpha = 0.5f)
                    
                    // TL
                    drawLine(color, Offset(0f, bracket), Offset(0f, 0f), stroke.width)
                    drawLine(color, Offset(0f, 0f), Offset(bracket, 0f), stroke.width)
                    // TR
                    drawLine(color, Offset(size.width - bracket, 0f), Offset(size.width, 0f), stroke.width)
                    drawLine(color, Offset(size.width, 0f), Offset(size.width, bracket), stroke.width)
                    // BL
                    drawLine(color, Offset(0f, size.height - bracket), Offset(0f, size.height), stroke.width)
                    drawLine(color, Offset(0f, size.height), Offset(bracket, size.height), stroke.width)
                    // BR
                    drawLine(color, Offset(size.width - bracket, size.height), Offset(size.width, size.height), stroke.width)
                    drawLine(color, Offset(size.width, size.height - bracket), Offset(size.width, size.height), stroke.width)
                }
            }

            Spacer(modifier = Modifier.height(48.dp))

            // Stepwise indicators
            ProcessingStep(
                label = "Background removed",
                status = if (uiState.processingStep >= 1) StepStatus.COMPLETE else StepStatus.PENDING,
                colors = colors
            )
            ProcessingStep(
                label = "Analyzing silhouette & material",
                status = when {
                    uiState.processingStep == 2 -> StepStatus.ACTIVE
                    uiState.processingStep > 2 -> StepStatus.COMPLETE
                    else -> StepStatus.PENDING
                },
                colors = colors
            )
            ProcessingStep(
                label = "Generating tags & category",
                status = when {
                    uiState.processingStep == 3 -> StepStatus.ACTIVE
                    uiState.processingStep > 3 -> StepStatus.COMPLETE
                    else -> StepStatus.PENDING
                },
                colors = colors
            )

            Spacer(modifier = Modifier.weight(1f))

            // Progress bar with glow effect
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .shadow(
                        elevation = 12.dp,
                        shape = CircleShape,
                        spotColor = colors.Primary.copy(alpha = 0.8f),
                        ambientColor = colors.Primary.copy(alpha = 0.8f)
                    )
            ) {
                LinearProgressIndicator(
                    progress = { 
                        when(uiState.processingStep) {
                            1 -> 0.35f
                            2 -> 0.65f // Design requested 65% visually in prompt
                            3 -> 1.0f
                            else -> 0.1f
                        }
                    },
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape),
                    color = colors.Primary,
                    trackColor = colors.SurfaceAlt
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            if (uiState.error != null) {
                Text(
                    text = uiState.error!!,
                    color = colors.Error,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = { viewModel.startProcessing() },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.Primary)
                ) {
                    Text("Retry Analysis", color = colors.OnPrimary)
                }
            } else {
                Text(
                    text = "Almost ready...",
                    fontSize = 14.sp,
                    color = colors.TextSecondary,
                    fontWeight = FontWeight.Medium
                )
            }
            
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

private enum class StepStatus { PENDING, ACTIVE, COMPLETE }

@Composable
private fun ProcessingStep(
    label: String,
    status: StepStatus,
    colors: com.exiels.tessera.ui.theme.TesseraColors
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        when (status) {
            StepStatus.COMPLETE -> {
                Icon(
                    Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = colors.Primary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
            }
            StepStatus.ACTIVE -> {
                val infiniteTransition = rememberInfiniteTransition(label = "pulse")
                val alpha by infiniteTransition.animateFloat(
                    initialValue = 1f,
                    targetValue = 0.3f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(600, easing = LinearEasing),
                        repeatMode = RepeatMode.Reverse
                    ), label = "pulse_alpha"
                )
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .background(colors.Primary.copy(alpha = alpha), CircleShape)
                )
                Spacer(modifier = Modifier.width(22.dp))
            }
            StepStatus.PENDING -> {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .border(1.2.dp, colors.TextSecondary.copy(alpha = 0.3f), CircleShape)
                )
                Spacer(modifier = Modifier.width(22.dp))
            }
        }
        
        Text(
            text = label,
            fontSize = 14.sp,
            color = if (status == StepStatus.PENDING) colors.TextSecondary.copy(alpha = 0.5f) else colors.TextPrimary,
            fontWeight = if (status == StepStatus.ACTIVE) FontWeight.Bold else FontWeight.Normal
        )
    }
}
