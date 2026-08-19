package com.exiels.tessera.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModel
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.navigation.navigation
import com.exiels.tessera.ui.additem.AddItemCaptureScreen
import com.exiels.tessera.ui.additem.AddItemConfirmationScreen
import com.exiels.tessera.ui.additem.AddItemProcessingScreen
import com.exiels.tessera.ui.additem.AddItemViewModel
import com.exiels.tessera.ui.archive.ArchiveScreen
import com.exiels.tessera.ui.archive.ArchiveViewModel
import com.exiels.tessera.ui.auth.LoginScreen
import com.exiels.tessera.ui.auth.SplashScreen
import com.exiels.tessera.ui.biometrics.FacialScanScreen
import com.exiels.tessera.ui.hair.HairHubScreen
import com.exiels.tessera.ui.hair.HairViewModel
import com.exiels.tessera.ui.hair.HeadShapeSelectorScreen
import com.exiels.tessera.ui.home.HomeScreen
import com.exiels.tessera.ui.onboarding.AtmosphereScreen
import com.exiels.tessera.ui.onboarding.CalibrationScreen
import com.exiels.tessera.ui.onboarding.FocusScreen
import com.exiels.tessera.ui.onboarding.RhythmScreen
import com.exiels.tessera.ui.personas.PersonasScreen
import com.exiels.tessera.ui.recommendation.RecommendationResultScreen
import com.exiels.tessera.ui.recommendation.WeatherInputScreen
import com.exiels.tessera.ui.settings.SettingsScreen
import com.exiels.tessera.ui.skincare.AddProductScreen
import com.exiels.tessera.ui.skincare.SkincareScreen
import com.exiels.tessera.ui.theme.TesseraThemeMode
import com.exiels.tessera.ui.wardrobe.AddClothesScreen
import com.exiels.tessera.ui.wardrobe.WardrobeScreen
import com.exiels.tessera.ui.wardrobe.WardrobeViewModel
import com.exiels.tessera.ui.weather.WeatherScreen

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Login : Screen("login")
    object Atmosphere : Screen("atmosphere")
    object Rhythm : Screen("rhythm")
    object Focus : Screen("focus")
    object FacialScan : Screen("facial")
    object Calibration : Screen("calibration")
    object Home : Screen("home")
    object Wardrobe : Screen("wardrobe")
    object Archive : Screen("archive")
    object Skincare : Screen("skincare")
    object AddSkincareProduct : Screen("add_skincare_product")
    object Haircut : Screen("haircut")
    object HeadShapeSelector : Screen("head_shape_selector")
    object Personas : Screen("personas")
    object Weather : Screen("weather")
    object Settings : Screen("settings")
    object AddClothes : Screen("add_clothes")
    object AddItemCapture : Screen("add_item_capture")
    object AddItemProcessing : Screen("add_item_processing")
    object AddItemConfirmation : Screen("add_item_confirmation")
    object WeatherInput : Screen("weather_input")
    object RecommendationResult : Screen("recommendation_result/{temp}/{condition}/{occasion}/{mood}")
}

@Composable
fun TesseraNavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    currentThemeMode: TesseraThemeMode,
    onThemeChange: (TesseraThemeMode) -> Unit
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route,
        modifier = modifier
    ) {
        composable(Screen.Splash.route) { SplashScreen(navController) }
        composable(Screen.Login.route) { LoginScreen(navController) }
        
        composable(Screen.Atmosphere.route) { 
            AtmosphereScreen(
                navController = navController,
                onThemeSelected = onThemeChange
            ) 
        }
        composable(Screen.Rhythm.route) { RhythmScreen(navController) }
        composable(Screen.Focus.route) { FocusScreen(navController) }
        composable(Screen.FacialScan.route) { FacialScanScreen(navController) }
        composable(Screen.Calibration.route) { CalibrationScreen(navController) }
        
        composable(Screen.Home.route) { HomeScreen(navController, hiltViewModel()) }
        composable(Screen.Wardrobe.route) { WardrobeScreen(navController, hiltViewModel()) }
        composable(Screen.Archive.route) { ArchiveScreen(navController, hiltViewModel()) }
        composable(Screen.AddClothes.route) { AddClothesScreen(navController, hiltViewModel()) }

        // Add Item Flow with Shared ViewModel
        navigation(startDestination = Screen.AddItemCapture.route, route = "add_item_flow") {
            composable(Screen.AddItemCapture.route) { backStackEntry ->
                val viewModel = navController.getSharedViewModel<AddItemViewModel>(backStackEntry)
                AddItemCaptureScreen(
                    onClose = { navController.popBackStack() },
                    onGalleryPick = { /* TODO */ },
                    onCapture = { uri ->
                        viewModel.onImageCaptured(uri)
                        navController.navigate(Screen.AddItemProcessing.route)
                    }
                )
            }
            composable(Screen.AddItemProcessing.route) { backStackEntry ->
                val viewModel = navController.getSharedViewModel<AddItemViewModel>(backStackEntry)
                AddItemProcessingScreen(navController, viewModel)
            }
            composable(Screen.AddItemConfirmation.route) { backStackEntry ->
                val viewModel = navController.getSharedViewModel<AddItemViewModel>(backStackEntry)
                AddItemConfirmationScreen(navController, viewModel)
            }
        }
        
        composable(Screen.Skincare.route) {
            SkincareScreen(navController, hiltViewModel())
        }
        
        composable(Screen.AddSkincareProduct.route) {
            AddProductScreen(navController, hiltViewModel())
        }

        composable(Screen.Haircut.route) { HairHubScreen(navController, hiltViewModel()) }
        composable(Screen.HeadShapeSelector.route) { HeadShapeSelectorScreen(navController, hiltViewModel()) }
        composable(Screen.Personas.route) { PersonasScreen(navController) }
        composable(Screen.Weather.route) { WeatherScreen(navController) }
        composable(Screen.Settings.route) { 
            SettingsScreen(
                navController = navController,
                currentThemeMode = currentThemeMode,
                onThemeChange = onThemeChange
            ) 
        }
        
        composable(Screen.WeatherInput.route) { WeatherInputScreen(navController, hiltViewModel()) }
        
        composable(
            route = Screen.RecommendationResult.route,
            arguments = listOf(
                navArgument("temp") { type = NavType.IntType },
                navArgument("condition") { type = NavType.StringType },
                navArgument("occasion") { type = NavType.StringType },
                navArgument("mood") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val temp = backStackEntry.arguments?.getInt("temp") ?: 20
            val condition = backStackEntry.arguments?.getString("condition") ?: "Sunny"
            val occasion = backStackEntry.arguments?.getString("occasion") ?: "Casual"
            val mood = backStackEntry.arguments?.getString("mood") ?: "Structured"
            
            RecommendationResultScreen(
                navController = navController,
                viewModel = hiltViewModel<WardrobeViewModel>(),
                temperature = temp,
                condition = condition,
                occasion = occasion,
                mood = mood
            )
        }
    }
}

@Composable
inline fun <reified T : ViewModel> NavHostController.getSharedViewModel(backStackEntry: NavBackStackEntry): T {
    val navGraphRoute = "add_item_flow"
    val parentEntry = remember(backStackEntry) {
        getBackStackEntry(navGraphRoute)
    }
    return hiltViewModel(parentEntry)
}
