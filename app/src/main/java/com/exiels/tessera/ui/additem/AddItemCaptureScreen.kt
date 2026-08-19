package com.exiels.tessera.ui.additem

import android.Manifest
import android.net.Uri
import android.util.Log
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Checkroom
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.FlashOff
import androidx.compose.material.icons.outlined.FlashOn
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.exiels.tessera.ui.theme.LocalTesseraColors
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.exiels.tessera.utils.CameraHelper

/**
 * Vision AI — Capture screen (stage 1 of 3).
 * Real implementation with CameraX.
 *
 * onCapture: fired when shutter is tapped and image is saved
 * onGalleryPick: fired when gallery button is tapped
 * onClose: fired when X is tapped
 */
@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun AddItemCaptureScreen(
    onClose: () -> Unit,
    onGalleryPick: () -> Unit,
    onCapture: (Uri) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalTesseraColors.current
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    
    var flashOn by remember { mutableStateOf(false) }
    
    val cameraPermissionState = rememberPermissionState(Manifest.permission.CAMERA)
    
    val previewView = remember { PreviewView(context) }
    val imageCapture = remember { 
        ImageCapture.Builder()
            .setFlashMode(if (flashOn) ImageCapture.FLASH_MODE_ON else ImageCapture.FLASH_MODE_OFF)
            .build() 
    }
    
    LaunchedEffect(flashOn) {
        imageCapture.flashMode = if (flashOn) ImageCapture.FLASH_MODE_ON else ImageCapture.FLASH_MODE_OFF
    }

    LaunchedEffect(cameraPermissionState.status.isGranted) {
        if (cameraPermissionState.status.isGranted) {
            val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
            cameraProviderFuture.addListener({
                val cameraProvider = cameraProviderFuture.get()
                val preview = Preview.Builder().build().also {
                    it.setSurfaceProvider(previewView.surfaceProvider)
                }

                val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA

                try {
                    cameraProvider.unbindAll()
                    cameraProvider.bindToLifecycle(
                        lifecycleOwner,
                        cameraSelector,
                        preview,
                        imageCapture
                    )
                } catch (e: Exception) {
                    Log.e("AddItemCapture", "Use case binding failed", e)
                }
            }, androidx.core.content.ContextCompat.getMainExecutor(context))
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(colors.SurfaceAlt, colors.Background),
                    radius = 900f
                )
            )
    ) {
        // Top app bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 28.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            CircleIconButton(
                onClick = onClose,
                backgroundColor = colors.SurfaceAlt.copy(alpha = 0.5f),
                contentColor = colors.TextSecondary
            ) {
                Icon(Icons.Outlined.Close, contentDescription = "Close")
            }

            Text(
                text = "ADD ITEM",
                color = colors.TextSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 1.2.sp
            )

            CircleIconButton(
                onClick = { flashOn = !flashOn },
                backgroundColor = if (flashOn) colors.SurfaceAlt else colors.SurfaceAlt.copy(alpha = 0.5f),
                contentColor = colors.AccentStrong
            ) {
                Icon(
                    if (flashOn) Icons.Outlined.FlashOn else Icons.Outlined.FlashOff,
                    contentDescription = "Toggle flash"
                )
            }
        }

        // Viewfinder
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .widthIn(max = 340.dp)
                    .fillMaxWidth()
                    .height(480.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(colors.Surface)
                    .border(1.dp, colors.Divider, RoundedCornerShape(24.dp))
            ) {
                if (cameraPermissionState.status.isGranted) {
                    AndroidView(
                        factory = { previewView },
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(colors.Surface.copy(alpha = 0.4f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                "Camera access required",
                                color = colors.TextSecondary,
                                fontSize = 14.sp
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(onClick = { cameraPermissionState.launchPermissionRequest() }) {
                                Text("Grant Permission")
                            }
                        }
                    }
                }

                // LIVE badge
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(16.dp)
                        .clip(RoundedCornerShape(50))
                        .background(colors.Background.copy(alpha = 0.6f))
                        .border(1.dp, colors.Divider, RoundedCornerShape(50))
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(colors.Error)
                    )
                    Text(
                        "LIVE",
                        color = colors.TextSecondary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        letterSpacing = 1.sp
                    )
                }

                // Corner brackets
                CornerBrackets(
                    color = colors.PrimaryContainer.copy(alpha = 0.4f),
                    modifier = Modifier.fillMaxSize().padding(24.dp)
                )

                // Dashed alignment guide with garment icon
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(width = 192.dp, height = 256.dp)
                        .dashedBorder(
                            color = colors.PrimaryContainer.copy(alpha = 0.3f),
                            cornerRadius = 20.dp
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Outlined.Checkroom,
                        contentDescription = null,
                        tint = colors.PrimaryContainer.copy(alpha = 0.3f),
                        modifier = Modifier.size(64.dp)
                    )
                }
            }
        }

        // Action bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 24.dp, bottom = 8.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CircleIconButton(
                    onClick = onGalleryPick,
                    size = 48.dp,
                    backgroundColor = colors.Surface,
                    contentColor = colors.TextSecondary,
                    borderColor = colors.Divider
                ) {
                    Icon(Icons.Outlined.PhotoLibrary, contentDescription = "Gallery")
                }
                Text("Gallery", color = colors.TextSecondary, fontSize = 11.sp)
            }

            Spacer(modifier = Modifier.width(48.dp))

            ShutterButton(
                onClick = {
                    if (cameraPermissionState.status.isGranted) {
                        CameraHelper.takePicture(
                            context = context,
                            imageCapture = imageCapture,
                            onImageCaptured = { uri ->
                                onCapture(uri)
                            },
                            onError = { exc ->
                                Log.e("AddItemCapture", "Capture failed: ${exc.message}", exc)
                            }
                        )
                    } else {
                        cameraPermissionState.launchPermissionRequest()
                    }
                },
                ringColor = colors.PrimaryContainer,
                fillColor = colors.PrimaryContainer
            )

            Spacer(modifier = Modifier.width(48.dp))
            Spacer(modifier = Modifier.size(48.dp)) // balances Gallery column
        }

        // Footer guidance
        Text(
            text = "Lay piece flat or hang against a neutral surface\nfor optimal AI background isolation.",
            color = colors.TextSecondary,
            fontSize = 11.sp,
            textAlign = TextAlign.Center,
            lineHeight = 16.sp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 32.dp)
                .padding(top = 16.dp, bottom = 32.dp)
        )
    }
}

@Composable
private fun CircleIconButton(
    onClick: () -> Unit,
    backgroundColor: Color,
    contentColor: Color,
    size: androidx.compose.ui.unit.Dp = 40.dp,
    borderColor: Color? = null,
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(backgroundColor)
            .then(
                if (borderColor != null) Modifier.border(1.dp, borderColor, CircleShape)
                else Modifier
            ),
        contentAlignment = Alignment.Center
    ) {
        IconButton(onClick = onClick) {
            androidx.compose.runtime.CompositionLocalProvider(
                androidx.compose.material3.LocalContentColor provides contentColor,
                content = content
            )
        }
    }
}

@Composable
private fun ShutterButton(
    onClick: () -> Unit,
    ringColor: Color,
    fillColor: Color
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.95f else 1f, label = "shutter_scale")

    Box(
        modifier = Modifier
            .size(76.dp)
            .clip(CircleShape)
            .border(2.dp, ringColor, CircleShape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .scale(scale)
                .clip(CircleShape)
                .background(fillColor)
        )
    }
}

@Composable
private fun CornerBrackets(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val bracket = 32.dp.toPx()
        val stroke = Stroke(width = 2.dp.toPx())

        // Top-left
        drawLine(color, androidx.compose.ui.geometry.Offset(0f, bracket), androidx.compose.ui.geometry.Offset(0f, 0f), stroke.width)
        drawLine(color, androidx.compose.ui.geometry.Offset(0f, 0f), androidx.compose.ui.geometry.Offset(bracket, 0f), stroke.width)
        // Top-right
        drawLine(color, androidx.compose.ui.geometry.Offset(size.width - bracket, 0f), androidx.compose.ui.geometry.Offset(size.width, 0f), stroke.width)
        drawLine(color, androidx.compose.ui.geometry.Offset(size.width, 0f), androidx.compose.ui.geometry.Offset(size.width, bracket), stroke.width)
        // Bottom-left
        drawLine(color, androidx.compose.ui.geometry.Offset(0f, size.height - bracket), androidx.compose.ui.geometry.Offset(0f, size.height), stroke.width)
        drawLine(color, androidx.compose.ui.geometry.Offset(0f, size.height), androidx.compose.ui.geometry.Offset(bracket, size.height), stroke.width)
        // Bottom-right
        drawLine(color, androidx.compose.ui.geometry.Offset(size.width - bracket, size.height), androidx.compose.ui.geometry.Offset(size.width, size.height), stroke.width)
        drawLine(color, androidx.compose.ui.geometry.Offset(size.width, size.height - bracket), androidx.compose.ui.geometry.Offset(size.width, size.height), stroke.width)
    }
}

/**
 * Draws a dashed rounded-rect border — Compose has no built-in for this,
 * so it's done manually with a dashed PathEffect on a Canvas stroke.
 */
private fun Modifier.dashedBorder(
    color: Color,
    cornerRadius: androidx.compose.ui.unit.Dp,
    strokeWidth: androidx.compose.ui.unit.Dp = 2.dp
): Modifier = this.then(
    Modifier.drawBehind {
        val stroke = Stroke(
            width = strokeWidth.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
        )
        drawRoundRect(
            color = color,
            style = stroke,
            cornerRadius = CornerRadius(cornerRadius.toPx(), cornerRadius.toPx())
        )
    }
)
