package com.example.myapplication.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.myapplication.network.RetrofitClient
import com.example.myapplication.repository.TernakRepository
import com.example.myapplication.ui.screen.DetailScreen
import com.example.myapplication.ui.screen.FormHewanScreen
import com.example.myapplication.ui.screen.HomeScreen
import com.example.myapplication.ui.screen.LoginScreen
import com.example.myapplication.utils.SessionManager
import com.example.myapplication.viewmodel.AuthViewModel
import com.example.myapplication.viewmodel.HewanViewModel

object Routes {
    const val LOGIN = "login"
    const val HOME = "home"
    const val DETAIL = "detail/{hewanId}"
    const val ADD = "add"
    const val EDIT = "edit/{hewanId}"

    fun detailRoute(id: Int) = "detail/$id"
    fun editRoute(id: Int) = "edit/$id"
}

@Composable
fun AppNavigation() {
    val context = LocalContext.current
    val navController = rememberNavController()

    val sessionManager = remember { SessionManager(context) }
    val repository = remember { TernakRepository(RetrofitClient.instance) { sessionManager.getToken() } }
    val authViewModel = remember { AuthViewModel(repository, sessionManager) }
    val hewanViewModel = remember { HewanViewModel(repository) }

    val startDestination = if (!sessionManager.getToken().isNullOrEmpty()) {
        Routes.HOME
    } else {
        Routes.LOGIN
    }

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Routes.LOGIN) {
            LoginScreen(
                authViewModel = authViewModel,
                onLoginSuccess = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.HOME) {
            HomeScreen(
                hewanViewModel = hewanViewModel,
                onNavigateToDetail = { id ->
                    navController.navigate(Routes.detailRoute(id))
                },
                onNavigateToAdd = {
                    navController.navigate(Routes.ADD)
                },
                onLogout = {
                    authViewModel.logout()
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.HOME) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = Routes.DETAIL,
            arguments = listOf(navArgument("hewanId") { type = NavType.IntType })
        ) { backStackEntry ->
            val hewanId = backStackEntry.arguments?.getInt("hewanId") ?: 0
            DetailScreen(
                hewanId = hewanId,
                hewanViewModel = hewanViewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToEdit = { id ->
                    navController.navigate(Routes.editRoute(id))
                }
            )
        }

        composable(Routes.ADD) {
            FormHewanScreen(
                hewanId = null,
                hewanViewModel = hewanViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Routes.EDIT,
            arguments = listOf(navArgument("hewanId") { type = NavType.IntType })
        ) { backStackEntry ->
            val hewanId = backStackEntry.arguments?.getInt("hewanId") ?: 0
            FormHewanScreen(
                hewanId = hewanId,
                hewanViewModel = hewanViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}