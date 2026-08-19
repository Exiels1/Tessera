package com.exiels.tessera.ui.hair

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.exiels.tessera.ui.components.TesseraBottomBar
import com.exiels.tessera.ui.theme.LocalTesseraColors
import com.exiels.tessera.ui.theme.TesseraTypography

@Composable
fun HairHubScreen(
    navController: NavController,
    viewModel: HairViewModel
) {
    val colors = LocalTesseraColors.current
    val previouslyBarbered by viewModel.previouslyBarbered.collectAsState()
    val favourites by viewModel.favourites.collectAsState()
    val recommendations by viewModel.recommendations.collectAsState()
    val headShape by viewModel.headShape.collectAsState(initial = null)
    
    var selectedView by remember { mutableStateOf("Hair") }

    Scaffold(
        containerColor = colors.Background,
        topBar = {
            HairHubHeader(colors = colors)
        },
        bottomBar = {
            TesseraBottomBar(navController = navController, activeRoute = "wardrobe")
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            // View Switcher (Same as Wardrobe but Hair is active)
            Box(
                modifier = Modifier
                    .padding(horizontal = 24.dp, vertical = 16.dp)
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(colors.SurfaceAlt)
                    .padding(4.dp)
            ) {
                Row(modifier = Modifier.fillMaxSize()) {
                    HairSwitcherButton(
                        text = "Wardrobe",
                        isActive = selectedView == "Wardrobe",
                        onClick = { 
                            selectedView = "Wardrobe"
                            navController.navigate("wardrobe") 
                        },
                        modifier = Modifier.weight(1f),
                        colors = colors
                    )
                    HairSwitcherButton(
                        text = "Hair",
                        isActive = selectedView == "Hair",
                        onClick = { selectedView = "Hair" },
                        modifier = Modifier.weight(1f),
                        colors = colors
                    )
                }
            }

            // Previously Barbered Section
            HairSectionHeader(title = "Previously Barbered", colors = colors)
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(previouslyBarbered) { style ->
                    BarberedCard(style = style, colors = colors)
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Favourites Section
            HairSectionHeader(title = "Favourites", colors = colors)
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(favourites) { style ->
                    FavouriteHairCard(style = style, colors = colors)
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Recommendations Section
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "FOR YOUR HEAD SHAPE",
                    style = TesseraTypography.labelMedium.copy(letterSpacing = 1.sp),
                    color = colors.TextSecondary,
                    fontFamily = FontFamily.Monospace
                )
                Surface(
                    onClick = { navController.navigate("head_shape_selector") },
                    color = colors.Primary.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = (headShape ?: "Based on Face ID").uppercase(),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.Primary
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))

            // 2-column recommendations
            Column(
                modifier = Modifier
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 100.dp)
            ) {
                recommendations.chunked(2).forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        row.forEach { style ->
                            RecommendationHairCard(style = style, modifier = Modifier.weight(1f), colors = colors)
                        }
                        if (row.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
fun HairHubHeader(colors: com.exiels.tessera.ui.theme.TesseraColors) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Center text as requested: "Closet"
        Spacer(modifier = Modifier.width(48.dp))
        Text(
            text = "Closet",
            style = TesseraTypography.displayLarge.copy(fontSize = 28.sp),
            color = colors.TextPrimary
        )
        IconButton(
            onClick = { },
            modifier = Modifier
                .clip(CircleShape)
                .background(colors.SurfaceAlt)
        ) {
            Icon(Icons.Default.Search, contentDescription = "Search", tint = colors.TextPrimary)
        }
    }
}

@Composable
fun HairSwitcherButton(
    text: String, 
    isActive: Boolean, 
    onClick: () -> Unit, 
    modifier: Modifier = Modifier,
    colors: com.exiels.tessera.ui.theme.TesseraColors
) {
    Box(
        modifier = modifier
            .fillMaxHeight()
            .clip(RoundedCornerShape(8.dp))
            .background(if (isActive) colors.Primary else Color.Transparent)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = 14.sp,
            fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
            color = if (isActive) colors.OnPrimary else colors.TextSecondary
        )
    }
}

@Composable
fun HairSectionHeader(title: String, colors: com.exiels.tessera.ui.theme.TesseraColors) {
    Text(
        text = title.uppercase(),
        modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp),
        style = TesseraTypography.labelMedium.copy(letterSpacing = 1.sp),
        color = colors.TextSecondary,
        fontFamily = FontFamily.Monospace
    )
}

@Composable
fun BarberedCard(style: HairStyle, colors: com.exiels.tessera.ui.theme.TesseraColors) {
    val isActive = style.badge == "Active"
    Box(
        modifier = Modifier
            .size(200.dp, 240.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(colors.Surface)
            .then(
                if (isActive) Modifier.border(2.dp, colors.Primary, RoundedCornerShape(24.dp))
                else Modifier.border(1.dp, colors.Divider, RoundedCornerShape(24.dp))
            )
    ) {
        // Image Placeholder
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(colors.Background),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.ContentCut, null, tint = colors.TextSecondary.copy(alpha = 0.1f), modifier = Modifier.size(64.dp))
        }

        if (isActive) {
            Surface(
                modifier = Modifier.padding(16.dp),
                color = colors.Primary,
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = "ACTIVE",
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.OnPrimary
                )
            }
        } else if (style.badge != null) {
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(16.dp),
                color = colors.Background.copy(alpha = 0.6f),
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))
            ) {
                Text(
                    text = style.badge,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
        
        Text(
            text = style.name,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
            style = TesseraTypography.bodyLarge.copy(fontWeight = FontWeight.Bold),
            color = colors.TextPrimary
        )
    }
}

@Composable
fun FavouriteHairCard(style: HairStyle, colors: com.exiels.tessera.ui.theme.TesseraColors) {
    Box(
        modifier = Modifier
            .size(160.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(colors.Surface)
            .border(1.dp, colors.Divider, RoundedCornerShape(20.dp))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(colors.Background),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.ContentCut, null, tint = colors.TextSecondary.copy(alpha = 0.1f))
        }

        Icon(
            imageVector = Icons.Default.Favorite,
            contentDescription = null,
            tint = colors.Primary,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(12.dp)
                .size(20.dp)
        )

        Text(
            text = style.name,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(12.dp),
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = colors.TextPrimary
        )
    }
}

@Composable
fun RecommendationHairCard(
    style: HairStyle, 
    modifier: Modifier = Modifier,
    colors: com.exiels.tessera.ui.theme.TesseraColors
) {
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(20.dp))
            .background(colors.Surface)
            .border(1.dp, colors.Divider, RoundedCornerShape(20.dp))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(colors.Background),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.ContentCut, null, tint = colors.TextSecondary.copy(alpha = 0.1f))
        }

        Text(
            text = style.name,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(12.dp),
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = colors.TextPrimary
        )
    }
}
