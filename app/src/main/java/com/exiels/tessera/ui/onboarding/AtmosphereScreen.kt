package com.exiels.tessera.ui.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.exiels.tessera.ui.theme.*

@Composable
fun AtmosphereScreen(
    navController: NavController,
    onThemeSelected: (TesseraThemeMode) -> Unit
) {
    val colors = LocalTesseraColors.current
    var selectedMode by remember { mutableStateOf(TesseraThemeMode.EMERALD_ECLIPSE) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.Background)
    ) {
        // Aura Glow
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .size(400.dp)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            colors.Primary.copy(alpha = 0.2f),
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
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "01 / 03",
                    style = TesseraTypography.labelMedium,
                    color = colors.TextSecondary
                )
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = colors.TextSecondary
                    )
                }
            }

            Column {
                Text(
                    text = "Which atmosphere\ngrounds you today?",
                    style = TesseraTypography.displayLarge.copy(fontSize = 32.sp),
                    color = colors.TextPrimary,
                    lineHeight = 36.sp
                )

                Spacer(modifier = Modifier.height(48.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    OnboardingThemeCard(
                        modifier = Modifier.weight(1f),
                        title = "Obsidian Rose",
                        subtitle = "Warm Glass &\nSoft Blush",
                        accentColor = ObsidianRose.Accent,
                        bgColor = ObsidianRose.Surface,
                        isSelected = selectedMode == TesseraThemeMode.OBSIDIAN_ROSE,
                        onClick = { 
                            selectedMode = TesseraThemeMode.OBSIDIAN_ROSE
                            onThemeSelected(TesseraThemeMode.OBSIDIAN_ROSE)
                        }
                    )

                    OnboardingThemeCard(
                        modifier = Modifier.weight(1f),
                        title = "Emerald Eclipse",
                        subtitle = "Slate, Mint &\nCool Moss",
                        accentColor = EmeraldEclipse.Accent,
                        bgColor = EmeraldEclipse.Surface,
                        isSelected = selectedMode == TesseraThemeMode.EMERALD_ECLIPSE,
                        onClick = { 
                            selectedMode = TesseraThemeMode.EMERALD_ECLIPSE
                            onThemeSelected(TesseraThemeMode.EMERALD_ECLIPSE)
                        }
                    )
                }
            }

            // Continue Button
            Button(
                onClick = { navController.navigate("rhythm") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent
                ),
                contentPadding = PaddingValues(0.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            brush = Brush.horizontalGradient(
                                colors = listOf(colors.Primary, colors.AccentStrong)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Continue",
                        style = TesseraTypography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                        color = colors.Background
                    )
                }
            }
        }
    }
}

@Composable
fun OnboardingThemeCard(
    modifier: Modifier = Modifier,
    title: String,
    subtitle: String,
    accentColor: Color,
    bgColor: Color,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }

    Column(
        modifier = modifier
            .aspectRatio(0.75f)
            .clip(RoundedCornerShape(28.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .background(bgColor)
            .then(
                if (isSelected) {
                    Modifier.border(
                        width = 2.dp,
                        color = accentColor,
                        shape = RoundedCornerShape(28.dp)
                    )
                } else Modifier.border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(28.dp))
            )
            .padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            accentColor.copy(alpha = 0.15f),
                            accentColor.copy(alpha = 0.02f)
                        )
                    ),
                    shape = RoundedCornerShape(16.dp)
                )
        )

        Column {
            Text(
                text = title,
                style = TesseraTypography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = accentColor
            )
            Text(
                text = subtitle,
                style = TesseraTypography.labelMedium.copy(fontSize = 10.sp, fontWeight = FontWeight.Medium),
                color = Color.White.copy(alpha = 0.4f),
                lineHeight = 12.sp
            )
        }

        if (isSelected) {
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .align(Alignment.End)
                    .background(accentColor, CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = bgColor,
                    modifier = Modifier
                        .size(12.dp)
                        .align(Alignment.Center)
                )
            }
        }
    }
}
