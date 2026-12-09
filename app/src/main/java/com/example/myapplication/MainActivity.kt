package com.example.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.myapplication.ui.screens.*
import com.example.myapplication.ui.theme.TernakKUTheme
import com.example.myapplication.utils.SessionManager

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TernakKUTheme {
                val context = LocalContext.current
                val sessionManager = remember { SessionManager(context) }
                val navController = rememberNavController()
                val startDestination = if (sessionManager.getToken() != null) "home" else "login"

                NavHost(navController = navController, startDestination = startDestination) {
                    composable("login") {
                        LoginScreen(
                            onLoginSuccess = {
                                navController.navigate("home") {
                                    popUpTo("login") { inclusive = true }
                                }
                            },
                            onNavigateToRegister = { navController.navigate("register") }
                        )
                    }
                    composable("register") {
                        RegisterScreen(
                            onRegisterSuccess = { navController.popBackStack() },
                            onNavigateToLogin = { navController.popBackStack() }
                        )
                    }
                    composable("home") {
                        HomeKatalogScreen(
                            onNavigateToAdd = { navController.navigate("add") },
                            onNavigateToDetail = { id -> navController.navigate("detail/$id") },
                            onLogout = {
                                navController.navigate("login") {
                                    popUpTo("home") { inclusive = true }
                                }
                            }
                        )
                    }
                    composable("add") {
                        FormHewanScreen(
                            editHewanId = null,
                            onBack = { navController.popBackStack() }
                        )
                    }
                    composable(
                        route = "detail/{hewanId}",
                        arguments = listOf(navArgument("hewanId") { type = NavType.IntType })
                    ) { backStackEntry ->
                        val id = backStackEntry.arguments?.getInt("hewanId") ?: return@composable
                        DetailHewanScreen(
                            hewanId = id,
                            onBack = { navController.popBackStack() },
                            onNavigateToEdit = { editId -> navController.navigate("edit/$editId") }
                        )
                    }
                    composable(
                        route = "edit/{hewanId}",
                        arguments = listOf(navArgument("hewanId") { type = NavType.IntType })
                    ) { backStackEntry ->
                        val id = backStackEntry.arguments?.getInt("hewanId") ?: return@composable
                        FormHewanScreen(
                            editHewanId = id,
                            onBack = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }
}