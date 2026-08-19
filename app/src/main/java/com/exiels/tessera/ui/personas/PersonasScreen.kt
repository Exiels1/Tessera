package com.exiels.tessera.ui.personas

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import com.exiels.tessera.ui.theme.LocalTesseraColors

@Composable
fun PersonasScreen(navController: NavController) {
    val colors = LocalTesseraColors.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.Background),
        contentAlignment = Alignment.Center
    ) {
        Text("Personas", color = colors.TextPrimary)
    }
}
