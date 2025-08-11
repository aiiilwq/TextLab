package com.example.textlab.screen

import EditorScreen
import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import java.net.URLDecoder
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

@Composable
fun AppNavGraph() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "main") {
        composable("main") { MainScreen(navController) }
        composable("fonts") { FontListScreen(navController) }
        composable(
            route = "editor/{fontName}",
            arguments = listOf(navArgument("fontName") { type = NavType.StringType })
        ) { backStackEntry ->
            // Проверяем, что аргумент существует и декодируем
            val fontName = backStackEntry.arguments?.getString("fontName").let { encodedName ->
                if (encodedName.isNullOrEmpty()) {
                    // Обработка случая, когда fontName не передан
                    "DefaultFont" // или throw error
                } else {
                    URLDecoder.decode(encodedName, StandardCharsets.UTF_8.toString())
                }
            }

            EditorScreen(
                navController = navController
            )
        }
    }
}

// Функция для навигации из FontListScreen (пример использования)
fun navigateToEditor(navController: androidx.navigation.NavController, fontName: String) {
    val encodedFontName = URLEncoder.encode(fontName, StandardCharsets.UTF_8.toString())
    navController.navigate("editor/$encodedFontName")
}
