package com.example.practicadoskotlin.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.practicadoskotlin.data.network.RetrofitInstance
import com.example.practicadoskotlin.data.repositories.ClienteRepository
import com.example.practicadoskotlin.data.repositories.PedidoRepository
import com.example.practicadoskotlin.data.repositories.ProductoRepository
import com.example.practicadoskotlin.data.repositories.SesionRepository
import com.example.practicadoskotlin.ui.carrito.CarritoScreen
import com.example.practicadoskotlin.ui.carrito.CarritoViewModel
import com.example.practicadoskotlin.ui.home.HomeScreen
import com.example.practicadoskotlin.ui.home.HomeViewModel
import com.example.practicadoskotlin.ui.login.LoginScreen
import com.example.practicadoskotlin.ui.login.LoginViewModel
import com.example.practicadoskotlin.ui.perfil.PerfilScreen
import com.example.practicadoskotlin.ui.perfil.PerfilViewModel
import com.example.practicadoskotlin.ui.registro.RegistroScreen
import com.example.practicadoskotlin.ui.registro.RegistroViewModel

@Composable
fun AppNavigation(navController: NavHostController) {
    val productoRepository = remember { ProductoRepository(RetrofitInstance.productoApi) }
    val clienteRepository = remember { ClienteRepository(RetrofitInstance.clienteApi) }
    val sesionRepository = remember { SesionRepository() }
    val pedidoRepository = remember { PedidoRepository(RetrofitInstance.pedidoApi) }
    NavHost(
        navController = navController,
        startDestination = LoginRoute
    ) {
        composable<LoginRoute> {
            LoginScreen(
                viewModel = viewModel { LoginViewModel(clienteRepository, sesionRepository) },
                navController = navController
            )
        }

        composable<RegistroRoute> {
            RegistroScreen(
                viewModel = viewModel { RegistroViewModel(clienteRepository, sesionRepository) },
                navController = navController
            )
        }

        composable<HomeRoute> {
            HomeScreen(
                viewModel = viewModel {
                    HomeViewModel(productoRepository, pedidoRepository, sesionRepository)
                },
                navController = navController
            )
        }

        composable<CarritoRoute> {
            CarritoScreen(
                viewModel = viewModel { CarritoViewModel(pedidoRepository, sesionRepository) },
                navController = navController
            )
        }

        composable<PerfilRoute> {
            PerfilScreen(
                viewModel = viewModel { PerfilViewModel(clienteRepository, sesionRepository) },
                navController = navController
            )
        }
    }
}