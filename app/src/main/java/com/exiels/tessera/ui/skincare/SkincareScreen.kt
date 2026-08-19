package com.exiels.tessera.ui.skincare

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Face6
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.exiels.tessera.data.model.RoutineStep
import com.exiels.tessera.ui.components.GlassCard
import com.exiels.tessera.ui.components.TesseraBottomBar
import com.exiels.tessera.ui.theme.LocalTesseraColors
import com.exiels.tessera.ui.theme.TesseraTypography

@Composable
fun SkincareScreen(
    navController: NavController,
    viewModel: SkincareViewModel
) {
    val colors = LocalTesseraColors.current
    val todaySteps by viewModel.todaySteps.collectAsState()
    val hydration by viewModel.hydrationLevel.collectAsState()
    val uvIndex by viewModel.uvIndex.collectAsState()
    val barrierStatus by viewModel.barrierStatus.collectAsState()

    val morningSteps = todaySteps.filter { it.timeOfDay == "Morning" }
    val eveningSteps = todaySteps.filter { it.timeOfDay == "Evening" }

    var isEveningExpanded by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = colors.Background,
        bottomBar = {
            TesseraBottomBar(navController = navController, activeRoute = "skincare")
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(24.dp))
                SkincareHeader(barrierStatus, colors)
            }

            item {
                SkinShieldModule(hydration, uvIndex, colors)
            }

            item {
                RitualSection(
                    title = "Morning Ritual",
                    steps = morningSteps,
                    metadata = "${morningSteps.size} Steps • 4m",
                    onToggleStep = { step -> viewModel.toggleStepCompletion(step.id, !step.isCompleted) },
                    colors = colors
                )
            }

            item {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { isEveningExpanded = !isEveningExpanded },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Evening Ritual",
                            style = TesseraTypography.displayLarge.copy(fontSize = 20.sp),
                            color = colors.TextPrimary
                        )
                        Text(
                            text = if (isEveningExpanded) "COLLAPSE" else "EXPAND",
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            color = colors.Primary
                        )
                    }
                    
                    if (isEveningExpanded) {
                        Spacer(modifier = Modifier.height(16.dp))
                        RitualSection(
                            title = "", // Title already shown above
                            steps = eveningSteps,
                            metadata = "${eveningSteps.size} Steps • 6m",
                            onToggleStep = { step -> viewModel.toggleStepCompletion(step.id, !step.isCompleted) },
                            colors = colors
                        )
                    }
                }
            }

            item {
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .clickable { /* TODO: Face Scan */ },
                    cornerRadius = 999.dp
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Face6,
                            null,
                            tint = colors.Primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Scan Face / Check Barrier Matrix",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.TextPrimary
                        )
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(100.dp))
            }
        }
    }
}

@Composable
fun SkincareHeader(barrierStatus: String, colors: com.exiels.tessera.ui.theme.TesseraColors) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "RESTORATION",
            style = TesseraTypography.displayLarge.copy(fontSize = 20.sp),
            color = colors.TextPrimary
        )
        
        Surface(
            color = colors.Surface,
            shape = RoundedCornerShape(999.dp),
            border = BorderStroke(1.dp, colors.Divider)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .background(Color(0xFF4CAF50), CircleShape)
                )
                Text(
                    text = "Barrier: $barrierStatus",
                    fontSize = 12.sp,
                    color = colors.TextSecondary
                )
            }
        }
    }
}

@Composable
fun SkinShieldModule(hydration: Int, uvIndex: Int, colors: com.exiels.tessera.ui.theme.TesseraColors) {
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 32.dp
    ) {
        Column(
            modifier = Modifier
                .padding(24.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier.size(120.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawArc(
                        color = colors.Divider,
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = colors.Primary,
                        startAngle = -90f,
                        sweepAngle = 360f * (hydration / 100f),
                        useCenter = false,
                        style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "$hydration%",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.TextPrimary
                    )
                    Text(
                        text = "MOISTURE RETENTION",
                        fontSize = 8.sp,
                        fontFamily = FontFamily.Monospace,
                        color = colors.TextSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Hydration High • UV Index $uvIndex",
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = colors.TextPrimary
            )
            
            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Your skin barrier is calm. Light protection recommended today.",
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
                color = colors.TextSecondary
            )
        }
    }
}

@Composable
fun RitualSection(
    title: String,
    steps: List<RoutineStep>,
    metadata: String,
    onToggleStep: (RoutineStep) -> Unit,
    colors: com.exiels.tessera.ui.theme.TesseraColors
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        if (title.isNotEmpty()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Text(
                    text = title,
                    style = TesseraTypography.displayLarge.copy(fontSize = 20.sp),
                    color = colors.TextPrimary
                )
                Text(
                    text = metadata,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    color = colors.TextSecondary
                )
            }
        }

        steps.forEachIndexed { index, step ->
            RitualStepCard(
                index = index + 1,
                step = step,
                onToggle = { onToggleStep(step) },
                colors = colors
            )
        }
    }
}

@Composable
fun RitualStepCard(
    index: Int,
    step: RoutineStep,
    onToggle: () -> Unit,
    colors: com.exiels.tessera.ui.theme.TesseraColors
) {
    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onToggle() },
        cornerRadius = 20.dp
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = index.toString().padStart(2, '0'),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = colors.Primary,
                modifier = Modifier.width(32.dp)
            )
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = step.productCategory.uppercase(),
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    color = colors.TextSecondary.copy(alpha = 0.6f)
                )
                Text(
                    text = step.productName,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.TextPrimary
                )
                Text(
                    text = getStepDescription(step.productCategory),
                    fontSize = 12.sp,
                    color = colors.TextSecondary
                )
            }

            if (step.isCompleted) {
                Icon(
                    Icons.Default.Check,
                    null,
                    tint = Color(0xFF4CAF50),
                    modifier = Modifier.size(24.dp)
                )
            } else {
                RadioButton(
                    selected = false,
                    onClick = onToggle,
                    colors = RadioButtonDefaults.colors(
                        unselectedColor = colors.Divider
                    )
                )
            }
        }
    }
}

fun getStepDescription(category: String): String {
    return when (category) {
        "Cleanser" -> "Preserves natural lipidic film"
        "Serum" -> "Applied on damp skin for 24°C humidity"
        "Sunscreen" -> "Matte finish for urban light exposure"
        "Moisturizer" -> "Locks in essential hydration"
        "Treatment" -> "Active correction for evening repair"
        else -> "Refined for your daily ritual"
    }
}
