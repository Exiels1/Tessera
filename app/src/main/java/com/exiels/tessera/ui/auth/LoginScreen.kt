package com.exiels.tessera.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.exiels.tessera.ui.theme.LocalTesseraColors
import com.exiels.tessera.ui.theme.TesseraTypography
import com.exiels.tessera.ui.theme.WordmarkStyle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(navController: NavController) {
    val colors = LocalTesseraColors.current
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.Background),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "TESSERA",
                style = WordmarkStyle.copy(fontSize = 32.sp, fontWeight = FontWeight.Bold, letterSpacing = 8.sp),
                color = colors.TextPrimary
            )
            
            Spacer(modifier = Modifier.height(48.dp))

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email", style = TesseraTypography.labelMedium) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = colors.Primary,
                    unfocusedBorderColor = colors.Divider,
                    focusedLabelColor = colors.Primary,
                    unfocusedLabelColor = colors.TextSecondary,
                    focusedTextColor = colors.TextPrimary,
                    unfocusedTextColor = colors.TextPrimary
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Password", style = TesseraTypography.labelMedium) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                visualTransformation = PasswordVisualTransformation(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = colors.Primary,
                    unfocusedBorderColor = colors.Divider,
                    focusedLabelColor = colors.Primary,
                    unfocusedLabelColor = colors.TextSecondary,
                    focusedTextColor = colors.TextPrimary,
                    unfocusedTextColor = colors.TextPrimary
                )
            )

            Spacer(modifier = Modifier.height(40.dp))

            Button(
                onClick = { navController.navigate("atmosphere") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent
                ),
                contentPadding = PaddingValues(0.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            brush = Brush.horizontalGradient(
                                colors = listOf(colors.Primary, colors.AccentStrong)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "Enter the Engine", 
                        style = TesseraTypography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                        color = colors.Background
                    )
                }
            }
        }
    }
}
