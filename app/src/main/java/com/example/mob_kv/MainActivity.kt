package com.example.mob_kv

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.mob_kv.screens.GameScreen
import com.example.mob_kv.screens.LeaderboardScreen
import com.example.mob_kv.screens.LoginScreen
import com.example.mob_kv.screens.MainMenuScreen
import com.example.mob_kv.screens.AdminDashboardScreen
import com.example.mob_kv.ui.theme.mob_kvTheme
import com.example.mob_kv.viewmodel.ApodViewModel
import com.example.mob_kv.viewmodel.LeaderboardViewModel
import com.google.firebase.auth.FirebaseAuth

class MainActivity : ComponentActivity() {

    private val notificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) {}

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }

        setContent {

            // If a session already exists, start on the main menu
            val startDestination = if (FirebaseAuth.getInstance().currentUser != null) {
                "main_menu_screen"
            } else {
                "login_screen"
            }

            val navController = rememberNavController()
            val leaderboardViewModel: LeaderboardViewModel = viewModel()
            val apodViewModel: ApodViewModel = viewModel()


            mob_kvTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = startDestination,
                        modifier = Modifier.padding(innerPadding),
                    ) {
                        composable("login_screen") {
                            LoginScreen(navController = navController)
                        }
                        composable(
                            route = "main_menu_screen"
                        ) {
                            MainMenuScreen(navController = navController, leaderboardViewModel = leaderboardViewModel)
                        }
                        composable(
                            route = "leaderboard_screen",
                            enterTransition = {
                                slideInHorizontally(
                                    initialOffsetX = { it },
                                    animationSpec = tween(300)
                                )
                            },
                            exitTransition = {
                                slideOutHorizontally(
                                    targetOffsetX = { it },
                                    animationSpec = tween(300)
                                )
                            },
                            popEnterTransition = {
                                slideInHorizontally(
                                    initialOffsetX = { it },
                                    animationSpec = tween(300)
                                )
                            },
                            popExitTransition = {
                                slideOutHorizontally(
                                    targetOffsetX = { it },
                                    animationSpec = tween(300)
                                )
                            }
                        ) {
                            LeaderboardScreen(navController = navController, leaderboardViewModel = leaderboardViewModel)
                        }
                        composable(
                            route = "game_screen",
                        ) {
                            GameScreen(navController = navController, apodViewModel = apodViewModel)
                        }
                        composable("admin_dashboard_screen") {
                            AdminDashboardScreen((navController))
                        }
                    }
                }
            }
        }
    }
}