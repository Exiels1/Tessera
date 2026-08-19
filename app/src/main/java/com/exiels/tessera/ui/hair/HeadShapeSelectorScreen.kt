package com.exiels.tessera.ui.hair

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.exiels.tessera.ui.theme.LocalTesseraColors
import com.exiels.tessera.ui.theme.TesseraTypography

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HeadShapeSelectorScreen(
    navController: NavController,
    viewModel: HairViewModel
) {
    val colors = LocalTesseraColors.current
    val shapes = listOf("Oval", "Round", "Square", "Heart", "Diamond", "Triangle")
    val selectedShape by viewModel.headShape.collectAsState(initial = null)

    Scaffold(
        containerColor = colors.Background,
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("SETUP", style = TesseraTypography.labelMedium, color = colors.TextSecondary) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, null, tint = colors.TextPrimary)
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = colors.Background)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(32.dp))
            
            Text(
                text = "Select your head shape",
                style = TesseraTypography.displayLarge.copy(fontSize = 32.sp),
                color = colors.TextPrimary,
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = "This allows us to refine your recommendations based on Face ID logic.",
                style = TesseraTypography.bodyLarge,
                color = colors.TextSecondary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(48.dp))

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(shapes) { shape ->
                    val isSelected = selectedShape == shape
                    Box(
                        modifier = Modifier
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (isSelected) colors.Primary.copy(alpha = 0.1f) else colors.Surface)
                            .border(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) colors.Primary else colors.Divider,
                                shape = RoundedCornerShape(20.dp)
                            )
                            .clickable { viewModel.saveHeadShape(shape) },
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            // Placeholder for shape illustration
                            Box(
                                modifier = Modifier
                                    .size(60.dp)
                                    .background(colors.TextSecondary.copy(alpha = 0.1f), RoundedCornerShape(30.dp))
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = shape,
                                style = TesseraTypography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                                color = if (isSelected) colors.Primary else colors.TextPrimary
                            )
                        }
                    }
                }
            }

            Button(
                onClick = { navController.popBackStack() },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 32.dp)
                    .height(56.dp),
                shape = RoundedCornerShape(999.dp),
                colors = ButtonDefaults.buttonColors(containerColor = colors.Primary, contentColor = colors.OnPrimary),
                enabled = selectedShape != null
            ) {
                Text("Confirm Selection", fontWeight = FontWeight.Bold)
            }
        }
    }
}
