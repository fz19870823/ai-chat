package com.aichat.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.aichat.app.ui.chat.ChatScreen
import com.aichat.app.ui.imagegen.ImageGenScreen
import com.aichat.app.ui.settings.SettingsScreen

sealed class Screen(val route: String) {
    object Chat : Screen("chat")
    object Settings : Screen("settings")
    object ImageGen : Screen("image_gen")
}

@Composable
fun NavGraph(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Screen.Chat.route
    ) {
        composable(Screen.Chat.route) {
            ChatScreen(
                onNavigateToSettings = {
                    navController.navigate(Screen.Settings.route)
                },
                onNavigateToImageGen = {
                    navController.navigate(Screen.ImageGen.route)
                }
            )
        }

        composable(Screen.Settings.route) {
            SettingsScreen(
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.ImageGen.route) {
            ImageGenScreen(
                onBack = { navController.popBackStack() }
            )
        }
    }
}
