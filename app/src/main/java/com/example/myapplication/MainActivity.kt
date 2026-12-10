package com.example.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.myapplication.network.RetrofitClient
import com.example.myapplication.repository.TernakRepository
import com.example.myapplication.ui.screens.*
import com.example.myapplication.ui.theme.TernakKUTheme
import com.example.myapplication.utils.SessionManager
import com.example.myapplication.viewmodel.AuthViewModel
import com.example.myapplication.viewmodel.HewanViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TernakKUTheme {
                val context = LocalContext.current
                val sessionManager = remember { SessionManager(context) }
                val repository = remember { TernakRepository(RetrofitClient.instance) { sessionManager.getToken() } }
                val authViewModel = remember { AuthViewModel(repository, sessionManager) }
                val hewanViewModel = remember { HewanViewModel(repository) }
                val navController = rememberNavController()
                val startDestination = if (sessionManager.getToken() != null) "home" else "login"

                NavHost(
                    navController = navController,
                    startDestination = startDestination,
                    enterTransition = {
                        slideIntoContainer(
                            towards = AnimatedContentTransitionScope.SlideDirection.Left,
                            animationSpec = tween(320)
                        ) + fadeIn(animationSpec = tween(320))
                    },
                    exitTransition = {
                        slideOutOfContainer(
                            towards = AnimatedContentTransitionScope.SlideDirection.Left,
                            animationSpec = tween(320)
                        ) + fadeOut(animationSpec = tween(240))
                    },
                    popEnterTransition = {
                        slideIntoContainer(
                            towards = AnimatedContentTransitionScope.SlideDirection.Right,
                            animationSpec = tween(320)
                        ) + fadeIn(animationSpec = tween(320))
                    },
                    popExitTransition = {
                        slideOutOfContainer(
                            towards = AnimatedContentTransitionScope.SlideDirection.Right,
                            animationSpec = tween(320)
                        ) + fadeOut(animationSpec = tween(240))
                    }
                ) {
                    composable("login") {
                        LoginScreen(
                            authViewModel = authViewModel,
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
                            authViewModel = authViewModel,
                            onRegisterSuccess = { navController.popBackStack() },
                            onNavigateToLogin = { navController.popBackStack() }
                        )
                    }
                    composable("home") {
                        HomeKatalogScreen(
                            hewanViewModel = hewanViewModel,
                            onNavigateToAdd = { navController.navigate("add") },
                            onNavigateToDetail = { id -> navController.navigate("detail/$id") },
                            onLogout = {
                                authViewModel.logout()
                                navController.navigate("login") {
                                    popUpTo("home") { inclusive = true }
                                }
                            }
                        )
                    }
                    composable("add") {
                        FormHewanScreen(
                            editHewanId = null,
                            hewanViewModel = hewanViewModel,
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
                            hewanViewModel = hewanViewModel,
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
                            hewanViewModel = hewanViewModel,
                            onBack = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }
}