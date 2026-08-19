package com.exiels.tessera.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

@Composable
fun ViewfinderBrackets(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.fillMaxSize().padding(48.dp)) {
        val bracketSize = 32.dp.toPx()
        val strokeWidth = 2.dp.toPx()
        
        // Top Left
        drawPath(
            path = androidx.compose.ui.graphics.Path().apply {
                moveTo(0f, bracketSize)
                lineTo(0f, 0f)
                lineTo(bracketSize, 0f)
            },
            color = color,
            style = Stroke(strokeWidth)
        )
        
        // Top Right
        drawPath(
            path = androidx.compose.ui.graphics.Path().apply {
                moveTo(size.width - bracketSize, 0f)
                lineTo(size.width, 0f)
                lineTo(size.width, bracketSize)
            },
            color = color,
            style = Stroke(strokeWidth)
        )
        
        // Bottom Left
        drawPath(
            path = androidx.compose.ui.graphics.Path().apply {
                moveTo(0f, size.height - bracketSize)
                lineTo(0f, size.height)
                lineTo(bracketSize, size.height)
            },
            color = color,
            style = Stroke(strokeWidth)
        )
        
        // Bottom Right
        drawPath(
            path = androidx.compose.ui.graphics.Path().apply {
                moveTo(size.width - bracketSize, size.height)
                lineTo(size.width, size.height)
                lineTo(size.width, size.height - bracketSize)
            },
            color = color,
            style = Stroke(strokeWidth)
        )
    }
}
