package com.example.practicadoskotlin.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.practicadoskotlin.ui.carrito.CarritoScreen
import com.example.practicadoskotlin.ui.home.HomeScreen
import com.example.practicadoskotlin.ui.home.HomeViewModel
import com.example.practicadoskotlin.ui.login.LoginScreen
import com.example.practicadoskotlin.ui.login.LoginViewModel
import com.example.practicadoskotlin.ui.perfil.PerfilScreen
import com.example.practicadoskotlin.ui.registro.RegistroScreen
import com.example.practicadoskotlin.ui.registro.RegistroViewModel

@Composable
fun AppNavigation(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = LoginRoute
    ) {
        composable<LoginRoute> {
            LoginScreen(
                viewModel = viewModel { LoginViewModel() },
                navController = navController
            )
        }

        composable<RegistroRoute> {
            RegistroScreen(
                viewModel = viewModel { RegistroViewModel() },
                navController = navController
            )
        }

        composable<HomeRoute> {
            HomeScreen(
                viewModel = viewModel { HomeViewModel() },
                navController = navController
            )
        }

        // NUEVO en el paso 3
        composable<CarritoRoute> {
            CarritoScreen(navController = navController)
        }

        composable<PerfilRoute> {
            PerfilScreen(navController = navController)
        }
    }
}