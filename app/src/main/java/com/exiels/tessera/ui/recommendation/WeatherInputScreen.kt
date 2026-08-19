package com.exiels.tessera.ui.recommendation

import android.Manifest
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.exiels.tessera.ui.components.GlassCard
import com.exiels.tessera.ui.theme.LocalTesseraColors
import com.exiels.tessera.ui.theme.TesseraColors
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState

@OptIn(ExperimentalMaterial3Api::class, ExperimentalPermissionsApi::class)
@Composable
fun WeatherInputScreen(
    navController: NavController,
    viewModel: WeatherViewModel = viewModel()
) {
    val colors = LocalTesseraColors.current
    val scrollState = rememberScrollState()
    val uiState by viewModel.uiState.collectAsState()
    val cityName by viewModel.cityName.collectAsState()

    var temperature by remember { mutableStateOf(20f) }
    var condition by remember { mutableStateOf("Sunny") }
    var occasion by remember { mutableStateOf("Casual") }
    var mood by remember { mutableStateOf("Structured") }

    val conditions = listOf("Sunny", "Rainy", "Cloudy", "Snowy")
    val occasions = listOf("Work", "Casual", "Evening", "Gym")
    val moods = listOf("Structured", "Fluid")

    val locationPermissionState = rememberPermissionState(
        Manifest.permission.ACCESS_FINE_LOCATION
    )

    LaunchedEffect(locationPermissionState.status.isGranted) {
        if (locationPermissionState.status.isGranted) {
            viewModel.fetchAutomaticWeather()
        } else {
            locationPermissionState.launchPermissionRequest()
        }
    }

    LaunchedEffect(uiState) {
        if (uiState is WeatherUiState.Success) {
            val success = uiState as WeatherUiState.Success
            temperature = success.temp.replace("°", "").toFloatOrNull() ?: 20f
            condition = success.condition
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
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = colors.TextPrimary)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Personalize",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.W600,
                    color = colors.TextPrimary
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            if (cityName != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(bottom = 16.dp, start = 8.dp)
                ) {
                    Icon(Icons.Default.LocationOn, null, tint = colors.Primary, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = cityName!!, color = colors.TextSecondary, fontSize = 14.sp)
                }
            }

            GlassCard(
                modifier = Modifier.fillMaxWidth()
            ) {
                Box {
                    Column(modifier = Modifier.padding(24.dp)) {
                        Text(
                            text = "Current Atmosphere",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Medium,
                            color = colors.TextPrimary
                        )
                        
                        Spacer(modifier = Modifier.height(24.dp))

                        // Temperature
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Thermostat, null, tint = colors.Primary, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "${temperature.toInt()}°C",
                                fontSize = 16.sp,
                                color = colors.TextPrimary
                            )
                        }
                        Slider(
                            value = temperature,
                            onValueChange = { temperature = it },
                            valueRange = -10f..40f,
                            colors = SliderDefaults.colors(
                                thumbColor = colors.Primary,
                                activeTrackColor = colors.Primary,
                                inactiveTrackColor = colors.OutlineVariant
                            )
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        RecommendationDropdown(
                            value = condition,
                            onValueChange = { condition = it },
                            label = "Condition",
                            options = conditions,
                            colors = colors
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        RecommendationDropdown(
                            value = occasion,
                            onValueChange = { occasion = it },
                            label = "Occasion",
                            options = occasions,
                            colors = colors
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        RecommendationDropdown(
                            value = mood,
                            onValueChange = { mood = it },
                            label = "Mood",
                            options = moods,
                            colors = colors
                        )
                    }

                    if (uiState is WeatherUiState.Loading) {
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(colors.Surface.copy(alpha = 0.5f))
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = colors.Primary)
                        }
                    }
                }
            }

            if (uiState is WeatherUiState.Error) {
                Text(
                    text = (uiState as WeatherUiState.Error).message,
                    color = colors.Error,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(top = 8.dp, start = 8.dp)
                )
            }

            Spacer(modifier = Modifier.height(40.dp))

            Button(
                onClick = {
                    navController.navigate("recommendation_result/${temperature.toInt()}/$condition/$occasion/$mood")
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(9999.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.Primary,
                    contentColor = colors.OnPrimary
                )
            ) {
                Text(
                    text = "Craft Recommendation",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecommendationDropdown(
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
                unfocusedBorderColor = colors.OutlineVariant,
                focusedLabelColor = colors.Primary,
                unfocusedLabelColor = colors.TextSecondary
            )
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.background(colors.Surface)
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option, color = colors.TextPrimary) },
                    onClick = {
                        onValueChange(option)
                        expanded = false
                    }
                )
            }
        }
    }
}
