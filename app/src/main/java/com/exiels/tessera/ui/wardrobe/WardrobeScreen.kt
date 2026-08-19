package com.exiels.tessera.ui.wardrobe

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.exiels.tessera.data.model.Clothes
import com.exiels.tessera.ui.components.TesseraBottomBar
import com.exiels.tessera.ui.theme.LocalTesseraColors
import com.exiels.tessera.ui.theme.TesseraTypography

@Composable
fun WardrobeScreen(
    navController: NavController,
    viewModel: WardrobeViewModel
) {
    val colors = LocalTesseraColors.current
    val clothes by viewModel.clothes.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val counts by viewModel.counts.collectAsState()
    var selectedView by remember { mutableStateOf("Wardrobe") }
    var isSearchVisible by remember { mutableStateOf(false) }
    val searchQuery by viewModel.searchQuery.collectAsState()

    Scaffold(
        containerColor = colors.Background,
        topBar = {
            WardrobeHeader(
                isSearchVisible = isSearchVisible,
                searchQuery = searchQuery,
                onSearchToggle = { isSearchVisible = !isSearchVisible },
                onSearchQueryChange = { viewModel.updateSearchQuery(it) },
                colors = colors
            )
        },
        bottomBar = {
            TesseraBottomBar(navController = navController, activeRoute = "wardrobe")
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { navController.navigate("add_item_flow") },
                containerColor = colors.Primary,
                contentColor = colors.OnPrimary,
                shape = CircleShape,
                modifier = Modifier.padding(bottom = 80.dp) // Lift FAB above bottom bar
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Item")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // View Switcher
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
                    SwitcherButton(
                        text = "Wardrobe",
                        isActive = selectedView == "Wardrobe",
                        onClick = { selectedView = "Wardrobe" },
                        modifier = Modifier.weight(1f)
                    )
                    SwitcherButton(
                        text = "Hair",
                        isActive = selectedView == "Hair",
                        onClick = { 
                            selectedView = "Hair"
                            navController.navigate("haircut")
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Filter Chips
            val categories = listOf("All", "Top", "Bottom", "Outerwear", "Shoes", "Accessory")
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(categories) { category ->
                    val isSelected = (category == "All" && selectedCategory == null) || (category == selectedCategory)
                    val count = counts[category] ?: 0
                    FilterChip(
                        label = "$category · $count",
                        isSelected = isSelected,
                        onClick = { viewModel.selectCategory(category) },
                        colors = colors
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            if (clothes.isEmpty()) {
                EmptyWardrobeState(
                    onAddItem = { navController.navigate("add_item_flow") },
                    colors = colors
                )
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 24.dp, end = 24.dp, bottom = 120.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(clothes) { item ->
                        GarmentCard(
                            item = item,
                            onFavoriteToggle = { viewModel.toggleFavorite(item) },
                            onDelete = { viewModel.deleteItem(item) },
                            colors = colors
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WardrobeHeader(
    isSearchVisible: Boolean,
    searchQuery: String,
    onSearchToggle: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    colors: com.exiels.tessera.ui.theme.TesseraColors
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (isSearchVisible) {
            TextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                modifier = Modifier.weight(1f),
                placeholder = { Text("Search closet...", color = colors.TextSecondary) },
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedTextColor = colors.TextPrimary,
                    unfocusedTextColor = colors.TextPrimary,
                    cursorColor = colors.Primary
                ),
                singleLine = true,
                trailingIcon = {
                    IconButton(onClick = onSearchToggle) {
                        Icon(Icons.Default.Close, null, tint = colors.TextSecondary)
                    }
                }
            )
        } else {
            Text(
                text = "Closet",
                style = TesseraTypography.displayLarge.copy(fontSize = 28.sp),
                color = colors.TextPrimary
            )
            IconButton(
                onClick = onSearchToggle,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(colors.SurfaceAlt)
            ) {
                Icon(Icons.Default.Search, contentDescription = "Search", tint = colors.TextPrimary)
            }
        }
    }
}

@Composable
fun SwitcherButton(text: String, isActive: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = LocalTesseraColors.current
    Box(
        modifier = modifier
            .fillMaxHeight()
            .clip(RoundedCornerShape(8.dp))
            .background(if (isActive) colors.Surface else Color.Transparent)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = 14.sp,
            fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
            color = if (isActive) colors.TextPrimary else colors.TextSecondary
        )
    }
}

@Composable
fun FilterChip(label: String, isSelected: Boolean, onClick: () -> Unit, colors: com.exiels.tessera.ui.theme.TesseraColors) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(999.dp),
        color = if (isSelected) colors.Primary else colors.SurfaceAlt,
        border = if (isSelected) null else BorderStroke(1.dp, colors.Divider)
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = if (isSelected) colors.OnPrimary else colors.TextSecondary
        )
    }
}

@Composable
fun GarmentCard(
    item: Clothes,
    onFavoriteToggle: () -> Unit,
    onDelete: () -> Unit,
    colors: com.exiels.tessera.ui.theme.TesseraColors
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(0.75f),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = colors.Surface)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.fillMaxSize()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(12.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(colors.Background),
                    contentAlignment = Alignment.Center
                ) {
                    if (item.imageUri.isNotBlank()) {
                        AsyncImage(
                            model = item.imageUri,
                            contentDescription = item.name,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Icon(Icons.Default.Checkroom, null, tint = colors.TextSecondary.copy(alpha = 0.2f), modifier = Modifier.size(48.dp))
                    }
                }
                
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = item.name,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.TextPrimary,
                        maxLines = 1
                    )
                    Text(
                        text = item.category.uppercase(),
                        fontSize = 10.sp,
                        color = colors.Primary,
                        fontWeight = FontWeight.Medium,
                        letterSpacing = 0.5.sp
                    )
                }
            }

            // Favorite Icon
            IconButton(
                onClick = onFavoriteToggle,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.3f))
            ) {
                Icon(
                    if (item.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                    null,
                    tint = if (item.isFavorite) Color.Red else Color.White,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
fun EmptyWardrobeState(onAddItem: () -> Unit, colors: com.exiels.tessera.ui.theme.TesseraColors) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            Icons.Default.Checkroom,
            null,
            modifier = Modifier.size(100.dp),
            tint = colors.TextSecondary.copy(alpha = 0.1f)
        )
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = "Your closet is empty",
            style = TesseraTypography.titleLarge,
            color = colors.TextPrimary
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Start by adding your favorite pieces to build your digital wardrobe.",
            textAlign = TextAlign.Center,
            fontSize = 14.sp,
            color = colors.TextSecondary
        )
        Spacer(modifier = Modifier.height(32.dp))
        Button(
            onClick = onAddItem,
            colors = ButtonDefaults.buttonColors(containerColor = colors.Primary),
            shape = RoundedCornerShape(999.dp)
        ) {
            Text("Add your first piece", fontWeight = FontWeight.Bold)
        }
    }
}
