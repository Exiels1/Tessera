package com.exiels.tessera.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.exiels.tessera.ui.components.TesseraBottomBar
import com.exiels.tessera.ui.theme.LocalTesseraColors
import com.exiels.tessera.ui.theme.TesseraThemeMode
import com.exiels.tessera.ui.theme.TesseraTypography

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    navController: NavController,
    currentThemeMode: TesseraThemeMode,
    onThemeChange: (TesseraThemeMode) -> Unit
) {
    val colors = LocalTesseraColors.current
    val scrollState = rememberScrollState()

    Scaffold(
        containerColor = colors.Background,
        topBar = {
            CenterAlignedTopAppBar(
                title = { 
                    Text(
                        "Control Center", 
                        style = TesseraTypography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = colors.TextPrimary
                    ) 
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = colors.TextSecondary)
                    }
                },
                actions = {
                    IconButton(onClick = { }) {
                        Icon(Icons.Default.MoreVert, null, tint = colors.TextSecondary)
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = colors.Background
                )
            )
        },
        bottomBar = {
            TesseraBottomBar(navController = navController, activeRoute = "settings")
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(scrollState)
                .padding(horizontal = 24.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Profile Section
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(colors.SurfaceAlt)
                        .border(2.dp, colors.Accent, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Person, null, tint = colors.Accent)
                }
                Column {
                    Text("Kester", style = TesseraTypography.bodyLarge.copy(fontWeight = FontWeight.Bold), color = colors.TextPrimary)
                    Text("Edit profile", style = TesseraTypography.labelMedium, color = colors.TextSecondary)
                }
            }

            // Appearance Section
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    "APPEARANCE", 
                    style = TesseraTypography.labelMedium.copy(letterSpacing = 2.sp, fontWeight = FontWeight.Bold),
                    color = colors.TextSecondary
                )
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    ThemeCard(
                        name = "Obsidian Rose",
                        isActive = currentThemeMode == TesseraThemeMode.OBSIDIAN_ROSE,
                        gradient = Brush.linearGradient(listOf(Color(0xFF0B0A0C), Color(0xFFE8B4C8))),
                        onClick = { onThemeChange(TesseraThemeMode.OBSIDIAN_ROSE) },
                        modifier = Modifier.weight(1f)
                    )
                    ThemeCard(
                        name = "Emerald Eclipse",
                        isActive = currentThemeMode == TesseraThemeMode.EMERALD_ECLIPSE,
                        gradient = Brush.linearGradient(listOf(Color(0xFF060B08), Color(0xFF2ED9A0))),
                        onClick = { onThemeChange(TesseraThemeMode.EMERALD_ECLIPSE) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // List Groups
            SettingsGroup {
                SettingsItem(label = "Head shape", value = "Oval")
                HorizontalDivider(color = colors.Divider, thickness = 1.dp)
                SettingsItem(label = "Current hairstyle", value = "Textured crop")
            }

            SettingsGroup {
                SettingsItem(label = "Mark everything available", icon = Icons.Default.Cached)
                HorizontalDivider(color = colors.Divider, thickness = 1.dp)
                SettingsItem(label = "Weather location", value = "Auto")
            }

            SettingsGroup {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(colors.SurfaceAlt.copy(alpha = 0.5f))
                        .padding(16.dp)
                ) {
                    Text(
                        "Your closet is private. Nothing here is shared or visible to anyone else.",
                        style = TesseraTypography.labelMedium,
                        color = colors.TextSecondary,
                        lineHeight = 16.sp
                    )
                }
                HorizontalDivider(color = colors.Divider, thickness = 1.dp)
                SettingsItem(label = "Export my data", icon = Icons.Default.FileDownload)
                HorizontalDivider(color = colors.Divider, thickness = 1.dp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Notifications", style = TesseraTypography.bodyLarge, color = colors.TextPrimary)
                    Switch(
                        checked = true,
                        onCheckedChange = { },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = colors.Accent,
                            uncheckedThumbColor = colors.TextSecondary,
                            uncheckedTrackColor = colors.SurfaceAlt
                        )
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(100.dp))
        }
    }
}

@Composable
fun ThemeCard(
    name: String, 
    isActive: Boolean, 
    gradient: Brush, 
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalTesseraColors.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(colors.Surface)
            .border(
                width = if (isActive) 1.5.dp else 1.dp,
                color = if (isActive) colors.Accent else colors.Divider,
                shape = RoundedCornerShape(14.dp)
            )
            .clickable { onClick() }
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(modifier = Modifier.fillMaxWidth().height(80.dp).clip(RoundedCornerShape(8.dp)).background(gradient))
        Text(
            name, 
            style = TesseraTypography.labelMedium.copy(fontWeight = FontWeight.Medium), 
            color = if (isActive) colors.TextPrimary else colors.TextSecondary
        )
    }
}

@Composable
fun SettingsGroup(content: @Composable ColumnScope.() -> Unit) {
    val colors = LocalTesseraColors.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(colors.Surface)
            .border(1.dp, colors.Divider, RoundedCornerShape(16.dp)),
        content = content
    )
}

@Composable
fun SettingsItem(label: String, value: String? = null, icon: ImageVector? = null) {
    val colors = LocalTesseraColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { }
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = TesseraTypography.bodyLarge, color = colors.TextPrimary)
        if (value != null) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(value, style = TesseraTypography.labelMedium, color = colors.TextSecondary)
                Icon(Icons.Default.ChevronRight, null, tint = colors.TextSecondary, modifier = Modifier.size(16.dp))
            }
        } else if (icon != null) {
            Icon(icon, null, tint = colors.TextSecondary, modifier = Modifier.size(18.dp))
        }
    }
}
