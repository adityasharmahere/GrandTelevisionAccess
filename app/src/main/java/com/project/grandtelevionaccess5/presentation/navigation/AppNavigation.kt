package com.project.grandtelevionaccess5.presentation.navigation

import android.net.Uri
import androidx.compose.runtime.*
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.project.grandtelevionaccess5.presentation.screens.details.DetailsScreen
import com.project.grandtelevionaccess5.presentation.screens.home.HomeScreen
import com.project.grandtelevionaccess5.presentation.screens.player.PlayerScreen
import com.project.grandtelevionaccess5.presentation.screens.profiles.ProfileScreen
import com.project.grandtelevionaccess5.presentation.screens.splash.SplashScreen

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    var activeProfile by remember { mutableStateOf("Player 1") }

    NavHost(navController = navController, startDestination = "splash") {
        composable("splash") {
            SplashScreen(
                onSplashFinished = {
                    navController.navigate("profiles") {
                        popUpTo("splash") { inclusive = true }
                    }
                }
            )
        }
        composable("profiles") {
            ProfileScreen(
                onProfileSelected = { profileName ->
                    activeProfile = profileName
                    navController.navigate("home")
                }
            )
        }
        composable("home") {
            HomeScreen(
                activeProfile = activeProfile,
                onMovieClick = { movieTitle ->
                    navController.navigate("details/${Uri.encode(movieTitle)}")
                },
                onSwitchProfile = {
                    navController.navigate("profiles")
                }
            )
        }
        composable(
            route = "details/{movieTitle}",
            arguments = listOf(navArgument("movieTitle") { type = NavType.StringType })
        ) { backStackEntry ->
            val title = backStackEntry.arguments?.getString("movieTitle") ?: "Movie"
            DetailsScreen(
                movieTitle = title,
                onPlayClick = { navController.navigate("player") },
                onBackClick = { navController.popBackStack() }
            )
        }
        composable("player") {
            PlayerScreen()
        }
    }
}
