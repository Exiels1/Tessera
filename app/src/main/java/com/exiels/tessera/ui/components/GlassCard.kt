package com.exiels.tessera.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.exiels.tessera.ui.theme.LocalTesseraColors

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 28.dp, // Default to lg radius
    shape: Shape = RoundedCornerShape(cornerRadius),
    elevation: Dp = 4.dp, // Default to level-1
    content: @Composable () -> Unit
) {
    val colors = LocalTesseraColors.current
    
    Box(
        modifier = modifier
            .then(
                if (elevation > 0.dp) {
                    Modifier.shadow(
                        elevation = elevation,
                        shape = shape,
                        ambientColor = Color.Black.copy(alpha = 0.24f),
                        spotColor = Color.Black.copy(alpha = 0.24f)
                    )
                } else Modifier
            )
            .clip(shape)
            .background(colors.Surface)
            .border(
                width = 1.dp,
                color = colors.Divider,
                shape = shape
            )
    ) {
        content()
    }
}
