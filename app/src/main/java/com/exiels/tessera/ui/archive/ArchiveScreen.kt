package com.exiels.tessera.ui.archive

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.History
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
import com.exiels.tessera.ui.components.GlassCard
import com.exiels.tessera.ui.components.TesseraBottomBar
import com.exiels.tessera.ui.theme.LocalTesseraColors
import com.exiels.tessera.ui.theme.TesseraTypography
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun ArchiveScreen(
    navController: NavController,
    viewModel: ArchiveViewModel
) {
    val colors = LocalTesseraColors.current
    val uiState by viewModel.uiState.collectAsState()
    val selectedMonth by viewModel.selectedMonth.collectAsState()
    
    val monthYearFormat = SimpleDateFormat("MMMM yyyy", Locale.getDefault())

    Scaffold(
        containerColor = colors.Background,
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(top = 24.dp, bottom = 16.dp)
            ) {
                Text(
                    text = "Archive",
                    style = TesseraTypography.displayLarge.copy(fontSize = 28.sp),
                    color = colors.TextPrimary
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { viewModel.prevMonth() }) {
                        Icon(Icons.Default.ChevronLeft, null, tint = colors.TextSecondary)
                    }
                    
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CalendarMonth, null, tint = colors.Primary, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = monthYearFormat.format(selectedMonth.time).uppercase(),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            color = colors.TextPrimary
                        )
                    }

                    IconButton(onClick = { viewModel.nextMonth() }) {
                        Icon(Icons.Default.ChevronRight, null, tint = colors.TextSecondary)
                    }
                }
            }
        },
        bottomBar = {
            TesseraBottomBar(navController = navController, activeRoute = "archive")
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            items(uiState.items) { item ->
                when (item) {
                    is ArchiveViewModel.ArchiveItem.Outfit -> {
                        ArchiveOutfitCard(item, colors)
                    }
                    is ArchiveViewModel.ArchiveItem.Missed -> {
                        ArchiveMissedCard(item, colors)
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
fun ArchiveOutfitCard(
    item: ArchiveViewModel.ArchiveItem.Outfit,
    colors: com.exiels.tessera.ui.theme.TesseraColors
) {
    Row(modifier = Modifier.fillMaxWidth()) {
        // Date indicator column
        Column(
            modifier = Modifier.width(48.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val dateParts = item.dateStr.split(" ")
            Text(
                text = dateParts.first(),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = colors.TextSecondary
            )
            if (dateParts.size > 1) {
                Text(
                    text = dateParts.last(),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.TextPrimary
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(60.dp)
                    .background(colors.Divider)
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        GlassCard(
            modifier = Modifier.weight(1f),
            cornerRadius = 24.dp
        ) {
            Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(colors.SurfaceAlt),
                    contentAlignment = Alignment.Center
                ) {
                    if (item.outfit.imageUrl != null) {
                        AsyncImage(
                            model = item.outfit.imageUrl,
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Icon(Icons.Default.History, null, tint = colors.TextSecondary.copy(alpha = 0.2f))
                    }
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column {
                    Surface(
                        color = colors.Primary.copy(alpha = 0.1f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = item.outfit.vibe.uppercase(),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.Primary,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = item.outfit.hairStyling,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = colors.TextPrimary
                    )
                }
            }
        }
    }
}

@Composable
fun ArchiveMissedCard(
    item: ArchiveViewModel.ArchiveItem.Missed,
    colors: com.exiels.tessera.ui.theme.TesseraColors
) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.width(48.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val dateParts = item.dateStr.split(" ")
            Text(
                text = dateParts.first(),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = colors.TextSecondary.copy(alpha = 0.4f)
            )
            if (dateParts.size > 1) {
                Text(
                    text = dateParts.last(),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.TextPrimary.copy(alpha = 0.4f)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(40.dp)
                    .background(colors.Divider)
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        Box(
            modifier = Modifier
                .weight(1f)
                .height(80.dp)
                .clip(RoundedCornerShape(24.dp))
                .border(1.dp, colors.Divider, RoundedCornerShape(24.dp))
                .background(colors.Surface.copy(alpha = 0.3f)),
            contentAlignment = Alignment.CenterStart
        ) {
            Text(
                text = "Missed — no fit locked",
                modifier = Modifier.padding(start = 24.dp),
                fontSize = 13.sp,
                color = colors.TextSecondary.copy(alpha = 0.3f),
                fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
            )
        }
    }
}
