package com.exiels.tessera.ui.hair

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun HairScreen() {
    Box(modifier = Modifier.fillMaxSize().background(Color(0xFF0A0A0F))) {
        Text("💇 Hair", color = Color.White, fontSize = 24.sp, modifier = Modifier.padding(16.dp))
    }
}
