package com.exiels.tessera.ui.home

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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.exiels.tessera.data.model.Clothes
import com.exiels.tessera.data.model.OutfitSuggestion
import com.exiels.tessera.ui.components.TesseraBottomBar
import com.exiels.tessera.ui.theme.TesseraColors
import com.exiels.tessera.ui.theme.LocalTesseraColors
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navController: NavController,
    viewModel: HomeViewModel = viewModel()
) {
    val colors = LocalTesseraColors.current
    val coroutineScope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState()
    var showSwapPicker by remember { mutableStateOf(false) }
    var showSwapOptions by remember { mutableStateOf(false) }
    
    // Collect state from ViewModel
    val weather by viewModel.weather.collectAsState()
    val vibeSelector by viewModel.vibeSelector.collectAsState()
    val currentOutfit by viewModel.currentOutfit.collectAsState()
    val reasoning by viewModel.reasoning.collectAsState()
    val theme by viewModel.theme.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val streakCount by viewModel.streakCount.collectAsState()
    val swapOptions by viewModel.swapOptions.collectAsState()
    
    // Load data on first launch
    LaunchedEffect(Unit) {
        viewModel.loadHomeData()
    }
    
    Scaffold(
        containerColor = colors.Background,
        bottomBar = {
            TesseraBottomBar(navController = navController, activeRoute = "home")
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Spacer(modifier = Modifier.height(8.dp))
                
                // ===== TOP APP BAR =====
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Ember Streak Badge
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = colors.SurfaceAlt,
                        modifier = Modifier
                            .padding(vertical = 4.dp)
                            .border(1.dp, colors.Divider, RoundedCornerShape(50))
                            .clickable { navController.navigate("archive") }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Fireplace,
                                contentDescription = "Streak",
                                tint = colors.AccentStrong,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = streakCount.toString(),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.AccentStrong
                            )
                        }
                    }
                    
                    // Wordmark
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "TESSERA",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = colors.Primary,
                            letterSpacing = 1.sp
                        )
                        if (theme != null) {
                            Text(
                                text = theme!!.uppercase(java.util.Locale.getDefault()),
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.TextSecondary.copy(alpha = 0.6f),
                                letterSpacing = 2.sp
                            )
                        }
                    }
                    
                    // Profile/Settings
                    IconButton(onClick = { navController.navigate("settings") }) {
                        Icon(Icons.Default.Person, null, tint = colors.TextSecondary)
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // ===== VIBE SELECTOR =====
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(vibeSelector.vibes) { vibe ->
                        VibeChip(
                            label = vibe.label,
                            isSelected = vibe.isSelected,
                            onClick = {
                                coroutineScope.launch {
                                    viewModel.selectVibe(vibe.id)
                                }
                            }
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // ===== HERO OUTFIT CARD =====
                if (isLoading) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(400.dp)
                            .background(colors.Surface, RoundedCornerShape(28.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = colors.Primary)
                    }
                } else if (currentOutfit != null) {
                    HeroOutfitCard(
                        outfit = currentOutfit!!,
                        reasoning = reasoning,
                        onLockIn = {
                            coroutineScope.launch {
                                viewModel.lockInOutfit()
                            }
                        },
                        onAdjust = {
                            navController.navigate("wardrobe")
                        },
                        colors = colors
                    )
                } else {
                    EmptyStateCard(
                        onAddItem = {
                            navController.navigate("add_item_flow")
                        },
                        colors = colors
                    )
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // ===== HAIR MATCH SLOT =====
                HairMatchCard(
                    styling = "Half up, low and loose",
                    onClick = { navController.navigate("haircut") },
                    colors = colors
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // ===== FAST OVERRIDE CONTROLS =====
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    OutlinedButton(
                        onClick = { showSwapPicker = true },
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = colors.SurfaceAlt,
                            contentColor = colors.TextPrimary
                        ),
                        border = BorderStroke(1.dp, colors.Divider)
                    ) {
                        Icon(Icons.Default.Sync, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Swap Piece", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    }
                    
                    OutlinedButton(
                        onClick = { viewModel.loadHomeData() },
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = colors.SurfaceAlt,
                            contentColor = colors.TextPrimary
                        ),
                        border = BorderStroke(1.dp, colors.Divider)
                    ) {
                        Icon(Icons.Default.Casino, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Wildcard", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
                
                Spacer(modifier = Modifier.height(120.dp))
            }

            // ===== BOTTOM SHEETS =====
            if (showSwapPicker) {
                ModalBottomSheet(
                    onDismissRequest = { showSwapPicker = false },
                    sheetState = sheetState,
                    containerColor = colors.Surface
                ) {
                    Column(modifier = Modifier.padding(24.dp)) {
                        Text("Select piece to swap", style = MaterialTheme.typography.titleLarge, color = colors.TextPrimary)
                        Spacer(modifier = Modifier.height(16.dp))
                        currentOutfit?.garments?.forEach { garment ->
                            Surface(
                                onClick = {
                                    viewModel.prepareSwap(garment)
                                    showSwapPicker = false
                                    showSwapOptions = true
                                },
                                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                                color = colors.SurfaceAlt,
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Text(garment.category, color = colors.Primary, fontWeight = FontWeight.Bold, modifier = Modifier.width(80.dp))
                                    Text(garment.name, color = colors.TextPrimary)
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(24.dp))
                    }
                }
            }

            if (showSwapOptions) {
                ModalBottomSheet(
                    onDismissRequest = { showSwapOptions = false },
                    containerColor = colors.Surface
                ) {
                    Column(modifier = Modifier.padding(24.dp).heightIn(max = 500.dp)) {
                        Text("Alternative pieces", style = MaterialTheme.typography.titleLarge, color = colors.TextPrimary)
                        Spacer(modifier = Modifier.height(16.dp))
                        if (swapOptions.isEmpty()) {
                            Text("No other pieces in this category.", color = colors.TextSecondary)
                        } else {
                            LazyVerticalGrid(columns = GridCells.Fixed(3), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(swapOptions) { option ->
                                    Box(
                                        modifier = Modifier
                                            .aspectRatio(1f)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(colors.SurfaceAlt)
                                            .clickable {
                                                viewModel.executeSwap(option)
                                                showSwapOptions = false
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (option.imageUri.isNotBlank()) {
                                            AsyncImage(model = option.imageUri, contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                                        } else {
                                            Icon(Icons.Default.Checkroom, null, tint = colors.TextSecondary)
                                        }
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(48.dp))
                    }
                }
            }
        }
    }
}

// ===== VIBE CHIP =====
@Composable
fun VibeChip(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val colors = LocalTesseraColors.current
    
    Button(
        onClick = onClick,
        modifier = Modifier
            .height(36.dp)
            .clip(RoundedCornerShape(12.dp)),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (isSelected) colors.PrimaryContainer else colors.SurfaceAlt,
            contentColor = if (isSelected) colors.OnPrimary else colors.TextSecondary
        ),
        shape = RoundedCornerShape(12.dp),
        border = if (isSelected) null else BorderStroke(1.dp, colors.Divider)
    ) {
        Text(
            text = label,
            fontSize = 14.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
        )
    }
}

// ===== HERO OUTFIT CARD =====
@Composable
fun HeroOutfitCard(
    outfit: OutfitSuggestion,
    reasoning: String,
    onLockIn: () -> Unit,
    onAdjust: () -> Unit,
    colors: TesseraColors
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(
            containerColor = colors.Surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            // Image container
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(colors.Background)
            ) {
                if (outfit.imageUrl.isNotEmpty()) {
                    AsyncImage(
                        model = outfit.imageUrl,
                        contentDescription = "Today's Outfit",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    // Placeholder
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Checkroom,
                            contentDescription = "No outfit",
                            tint = colors.TextSecondary.copy(alpha = 0.2f),
                            modifier = Modifier.size(64.dp)
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Garment list
            Column(
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                outfit.garments.forEach { garment ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(RoundedCornerShape(50))
                                .background(colors.Primary.copy(alpha = 0.6f))
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "${garment.name} (${garment.color})",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = colors.TextPrimary
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // AI Reasoning Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = reasoning.ifBlank { "💬 ${outfit.prompt}" },
                    modifier = Modifier.weight(1f),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = colors.TextPrimary,
                    lineHeight = 20.sp
                )
                TextButton(onClick = onAdjust) {
                    Text("Edit", color = colors.AccentStrong, fontSize = 12.sp)
                }
            }
            
            // Quick action chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AssistChip(
                    onClick = { /* TODO: Pivot Look */ },
                    label = { Text("✨ Pivot Look") },
                    modifier = Modifier.weight(1f),
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = colors.SurfaceAlt.copy(alpha = 0.5f),
                        labelColor = colors.TextPrimary
                    )
                )
                AssistChip(
                    onClick = { /* TODO: Rain Safe */ },
                    label = { Text("🌧️ Rain Safe") },
                    modifier = Modifier.weight(1f),
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = colors.SurfaceAlt.copy(alpha = 0.5f),
                        labelColor = colors.TextPrimary
                    )
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // LOCK IT IN Button
            Button(
                onClick = onLockIn,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.PrimaryContainer,
                    contentColor = colors.OnPrimary
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp)
            ) {
                Text(
                    text = "LOCK IT IN ⚡",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

// ===== EMPTY STATE CARD =====
@Composable
fun EmptyStateCard(
    onAddItem: () -> Unit,
    colors: TesseraColors
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(
            containerColor = colors.Surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(colors.Background)
                    .border(2.dp, colors.Divider, RoundedCornerShape(20.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Checkroom,
                    contentDescription = "Empty wardrobe",
                    tint = colors.TextSecondary.copy(alpha = 0.2f),
                    modifier = Modifier.size(64.dp)
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = "Your closet's still filling in",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = colors.TextPrimary
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = "Add 2 more items and Tessera can start building your first fit.",
                fontSize = 14.sp,
                color = colors.TextSecondary.copy(alpha = 0.6f),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Button(
                onClick = onAddItem,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.PrimaryContainer,
                    contentColor = colors.OnPrimary
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Add an item", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

// ===== HAIR MATCH CARD =====
@Composable
fun HairMatchCard(
    styling: String,
    onClick: () -> Unit,
    colors: TesseraColors
) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = colors.SurfaceAlt
        ),
        border = BorderStroke(1.dp, colors.Divider)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.FlashOn,
                        contentDescription = "Hair match",
                        tint = colors.Primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "TODAY'S STYLING",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.Primary,
                        letterSpacing = 0.5.sp
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = styling,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = colors.TextPrimary
                )
            }
            Icon(
                imageVector = Icons.Default.KeyboardArrowRight,
                contentDescription = "Adjust",
                tint = colors.TextSecondary
            )
        }
    }
}
