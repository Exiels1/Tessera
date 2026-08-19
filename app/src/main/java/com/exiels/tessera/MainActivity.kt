package com.exiels.tessera

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import androidx.compose.runtime.*
import com.exiels.tessera.ui.navigation.TesseraNavGraph
import com.exiels.tessera.ui.theme.TesseraTheme
import com.exiels.tessera.ui.theme.TesseraThemeMode
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            var themeMode by remember { mutableStateOf(TesseraThemeMode.EMERALD_ECLIPSE) }
            
            TesseraTheme(themeMode = themeMode) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    TesseraApp(
                        currentThemeMode = themeMode,
                        onThemeChange = { themeMode = it }
                    )
                }
            }
        }
    }
}

@Composable
fun TesseraApp(
    currentThemeMode: TesseraThemeMode,
    onThemeChange: (TesseraThemeMode) -> Unit
) {
    val navController = rememberNavController()
    Scaffold(
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        TesseraNavGraph(
            navController = navController,
            modifier = Modifier.padding(innerPadding),
            currentThemeMode = currentThemeMode,
            onThemeChange = onThemeChange
        )
    }
}
