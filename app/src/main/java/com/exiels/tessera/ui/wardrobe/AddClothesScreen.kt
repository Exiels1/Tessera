package com.exiels.tessera.ui.wardrobe

import android.Manifest
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.exiels.tessera.data.model.Clothes
import com.exiels.tessera.ui.theme.LocalTesseraColors
import com.exiels.tessera.ui.theme.TesseraColors
import com.exiels.tessera.utils.ImageHelper
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.google.accompanist.permissions.shouldShowRationale
import java.io.File
import java.util.UUID

@OptIn(ExperimentalPermissionsApi::class, ExperimentalMaterial3Api::class)
@Composable
fun AddClothesScreen(
    navController: NavController,
    viewModel: WardrobeViewModel,
    clothesToEdit: Clothes? = null
) {
    val colors = LocalTesseraColors.current
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    // Form fields
    var name by remember { mutableStateOf(clothesToEdit?.name ?: "") }
    var category by remember { mutableStateOf(clothesToEdit?.category ?: "") }
    var color by remember { mutableStateOf(clothesToEdit?.color ?: "") }
    var material by remember { mutableStateOf(clothesToEdit?.material ?: "") }
    var season by remember { mutableStateOf(clothesToEdit?.season ?: "") }
    var style by remember { mutableStateOf(clothesToEdit?.style ?: "") }
    var occasion by remember { mutableStateOf(clothesToEdit?.occasion ?: "") }

    // Image state
    var imageUri by remember { mutableStateOf<String?>(clothesToEdit?.imageUri) }
    var currentImageFile by remember { mutableStateOf<File?>(null) }

    // Camera permission
    val cameraPermissionState = rememberPermissionState(
        Manifest.permission.CAMERA
    )

    // Options
    val categories = listOf("Top", "Bottom", "Shoes", "Outerwear", "Accessory")
    val materials = listOf("Cotton", "Linen", "Wool", "Denim", "Silk", "Polyester")
    val seasons = listOf("Summer", "Winter", "Spring", "Autumn", "All")
    val styles = listOf("Casual", "Formal", "Sporty", "Bohemian", "Minimalist")
    val occasions = listOf("Work", "Casual", "Evening", "Gym", "Travel")

    // Gallery launcher
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            val savedUriString = ImageHelper.saveImageToGallery(context, it)
            if (savedUriString != null) {
                imageUri = savedUriString
            }
        }
    }

    // Camera launcher
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success && currentImageFile != null) {
            // Save the captured image properly
            val savedUriString = ImageHelper.saveCameraImage(context, currentImageFile!!)
            if (savedUriString != null) {
                imageUri = savedUriString
            }
            currentImageFile = null
        } else {
            // If camera failed, clean up the file
            currentImageFile?.delete()
            currentImageFile = null
        }
    }

    // Function to launch camera (with permission check)
    fun launchCamera() {
        if (cameraPermissionState.status.isGranted) {
            try {
                val file = ImageHelper.createImageFile(context)
                currentImageFile = file
                val uri = ImageHelper.getUriFromFile(context, file)
                cameraLauncher.launch(uri)
            } catch (e: Exception) {
                e.printStackTrace()
                // Fallback for file creation
                try {
                    val file = File(context.cacheDir, "temp_${System.currentTimeMillis()}.jpg")
                    currentImageFile = file
                    val uri = ImageHelper.getUriFromFile(context, file)
                    cameraLauncher.launch(uri)
                } catch (e2: Exception) {
                    e2.printStackTrace()
                }
            }
        } else {
            cameraPermissionState.launchPermissionRequest()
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
                .padding(24.dp)
                .verticalScroll(scrollState)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (clothesToEdit == null) "Add New Garment" else "Edit Garment",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.W600,
                    color = colors.TextPrimary
                )
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = colors.TextSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // --- Image Picker Section ---
            Text(
                text = "Garment Image",
                fontSize = 14.sp,
                fontWeight = FontWeight.W500,
                color = colors.TextSecondary
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Image Preview
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(colors.Surface)
                    .clickable { galleryLauncher.launch("image/*") }
                    .border(1.dp, colors.OutlineVariant, RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                if (imageUri != null && imageUri!!.isNotBlank()) {
                    AsyncImage(
                        model = imageUri,
                        contentDescription = "Garment Image",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.PhotoCamera,
                            contentDescription = "Add Image",
                            tint = colors.TextSecondary.copy(alpha = 0.4f),
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Tap to add image",
                            fontSize = 14.sp,
                            color = colors.TextSecondary.copy(alpha = 0.4f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = { galleryLauncher.launch("image/*") },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = colors.Primary
                    )
                ) {
                    Icon(Icons.Default.PhotoLibrary, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Gallery")
                }
                Button(
                    onClick = { launchCamera() },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.Primary,
                        contentColor = colors.OnPrimary
                    )
                ) {
                    Icon(Icons.Default.PhotoCamera, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Camera")
                }
            }

            // Show permission denied message
            if (!cameraPermissionState.status.isGranted && cameraPermissionState.status.shouldShowRationale) {
                Text(
                    text = "Camera permission is needed to take photos of your clothes.",
                    color = colors.Error,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // --- Form Fields ---
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Garment Name") },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = colors.Primary,
                    unfocusedBorderColor = colors.OutlineVariant
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            DropdownField(
                value = category,
                onValueChange = { category = it },
                label = "Category",
                options = categories,
                colors = colors
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = color,
                onValueChange = { color = it },
                label = { Text("Color") },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = colors.Primary,
                    unfocusedBorderColor = colors.OutlineVariant
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            DropdownField(
                value = material,
                onValueChange = { material = it },
                label = "Material",
                options = materials,
                colors = colors
            )

            Spacer(modifier = Modifier.height(16.dp))

            DropdownField(
                value = season,
                onValueChange = { season = it },
                label = "Season",
                options = seasons,
                colors = colors
            )

            Spacer(modifier = Modifier.height(16.dp))

            DropdownField(
                value = style,
                onValueChange = { style = it },
                label = "Style",
                options = styles,
                colors = colors
            )

            Spacer(modifier = Modifier.height(16.dp))

            DropdownField(
                value = occasion,
                onValueChange = { occasion = it },
                label = "Occasion",
                options = occasions,
                colors = colors
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Save Button
            Button(
                onClick = {
                    val clothes = Clothes(
                        id = clothesToEdit?.id ?: UUID.randomUUID().toString(),
                        name = name,
                        category = category,
                        color = color,
                        material = material,
                        season = season,
                        style = style,
                        occasion = occasion,
                        imageUri = imageUri ?: ""
                    )
                    if (clothesToEdit == null) {
                        viewModel.addClothes(clothes)
                    } else {
                        viewModel.updateClothes(clothes)
                    }
                    navController.popBackStack()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(9999.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.Primary,
                    contentColor = colors.OnPrimary
                ),
                enabled = name.isNotBlank() && category.isNotBlank()
            ) {
                Text(
                    text = if (clothesToEdit == null) "Add to Wardrobe" else "Update Garment",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.W500
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DropdownField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    options: List<String>,
    colors: TesseraColors
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = Modifier.fillMaxWidth()
    ) {
        OutlinedTextField(
            value = value,
            onValueChange = {},
            label = { Text(label) },
            readOnly = true,
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(),
            trailingIcon = {
                ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = colors.Primary,
                unfocusedBorderColor = colors.OutlineVariant
            )
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option) },
                    onClick = {
                        onValueChange(option)
                        expanded = false
                    }
                )
            }
        }
    }
}
