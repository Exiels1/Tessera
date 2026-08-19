package com.exiels.tessera.ui.recommendation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.exiels.tessera.data.model.Clothes
import com.exiels.tessera.data.model.OutfitSuggestion
import com.exiels.tessera.data.model.Weather
import com.exiels.tessera.logic.OutfitEngine
import com.exiels.tessera.ui.components.GlassCard
import com.exiels.tessera.ui.theme.LocalTesseraColors
import com.exiels.tessera.ui.wardrobe.WardrobeViewModel

@Composable
fun RecommendationResultScreen(
    navController: NavController,
    viewModel: WardrobeViewModel,
    temperature: Int,
    condition: String,
    occasion: String,
    mood: String
) {
    val colors = LocalTesseraColors.current
    val wardrobe by viewModel.clothes.collectAsState()
    
    val engine = remember { OutfitEngine() }
    var suggestions by remember { mutableStateOf<List<OutfitSuggestion>>(emptyList()) }
    var isGenerating by remember { mutableStateOf(true) }

    LaunchedEffect(wardrobe) {
        if (wardrobe.isNotEmpty()) {
            suggestions = engine.suggestOutfits(
                wardrobe = wardrobe,
                weather = Weather(temperature = "${temperature}°", condition = condition),
                mood = mood
            )
            isGenerating = false
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.Background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp)
        ) {
            Spacer(modifier = Modifier.height(24.dp))
            
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = colors.TextPrimary)
                    }
                    Text(
                        text = "Curated Looks",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.W600,
                        color = colors.TextPrimary
                    )
                }
                
                IconButton(onClick = { 
                    isGenerating = true
                    suggestions = engine.suggestOutfits(
                        wardrobe = wardrobe,
                        weather = Weather(temperature = "${temperature}°", condition = condition),
                        mood = mood
                    )
                    isGenerating = false
                }) {
                    Icon(Icons.Default.Refresh, contentDescription = "Refresh", tint = colors.Primary)
                }
            }

            Text(
                text = "$occasion • $mood • ${temperature}°C",
                fontSize = 12.sp,
                color = colors.TextSecondary,
                modifier = Modifier.padding(start = 48.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            if (isGenerating) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = colors.Primary)
                }
            } else if (suggestions.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = "Not enough items in your wardrobe to craft a look.",
                        color = colors.TextSecondary,
                        fontSize = 14.sp
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(24.dp),
                    contentPadding = PaddingValues(bottom = 32.dp)
                ) {
                    items(suggestions) { suggestion ->
                        OutfitSuggestionCard(suggestion = suggestion, colors = colors)
                    }
                }
            }
        }
    }
}

@Composable
fun OutfitSuggestionCard(suggestion: OutfitSuggestion, colors: com.exiels.tessera.ui.theme.TesseraColors) {
    GlassCard(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Match Score",
                    fontSize = 14.sp,
                    color = colors.TextSecondary
                )
                Text(
                    text = "${suggestion.score}%",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.Primary
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Outfit items row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                suggestion.garments.forEach { garment ->
                    ItemPreview(garment, Modifier.weight(1f), colors)
                }
                
                // If fewer than 3 items, add spacers
                repeat(3 - suggestion.garments.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = { /* TODO: Save to history */ },
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.Primary.copy(alpha = 0.1f),
                    contentColor = colors.Primary
                )
            ) {
                Icon(Icons.Default.Check, null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Wear This Today")
            }
        }
    }
}

@Composable
fun ItemPreview(item: Clothes, modifier: Modifier, colors: com.exiels.tessera.ui.theme.TesseraColors) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .aspectRatio(1f)
                .clip(RoundedCornerShape(12.dp))
                .background(colors.Background)
        ) {
            AsyncImage(
                model = item.imageUri,
                contentDescription = item.name,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = item.name,
            fontSize = 10.sp,
            color = colors.TextPrimary,
            maxLines = 1,
            fontWeight = FontWeight.Medium
        )
        Text(
            text = item.category,
            fontSize = 8.sp,
            color = colors.TextSecondary,
            maxLines = 1
        )
    }
}
