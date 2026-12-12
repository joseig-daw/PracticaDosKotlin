package com.example.practicadoskotlin.ui.home

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DrawerState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.practicadoskotlin.navigation.CarritoRoute
import com.example.practicadoskotlin.navigation.LoginRoute
import com.example.practicadoskotlin.navigation.PerfilRoute
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

// Menú lateral de Home (apuntes, apartado 4.2).
// Cada NavigationDrawerItem es una opción: navega con su ruta y cierra el menú.
@Composable
fun Drawer(
    navController: NavController,
    drawerState: DrawerState,
    scope: CoroutineScope,
    onCerrarSesion: () -> Unit
) {
    // Estado del diálogo (apuntes, apartado 3): true = se muestra
    var mostrarDialogo by remember { mutableStateOf(false) }

    ModalDrawerSheet(modifier = Modifier.width(280.dp)) {
        Column {
            Text(
                "Pizzería",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(16.dp)
            )
            HorizontalDivider()

            NavigationDrawerItem(
                icon = { Icon(Icons.Filled.Home, contentDescription = null) },
                label = { Text("Home") },
                selected = true,                       // ya estamos en Home
                onClick = {
                    // No navegamos: Home ya está en pantalla. Solo cerramos el menú.
                    scope.launch { drawerState.close() }
                }
            )

            NavigationDrawerItem(
                icon = { Icon(Icons.Filled.ShoppingCart, contentDescription = null) },
                label = { Text("Carrito") },
                selected = false,
                onClick = {
                    scope.launch { drawerState.close() }
                    navController.navigate(CarritoRoute) { launchSingleTop = true }
                }
            )

            NavigationDrawerItem(
                icon = { Icon(Icons.Filled.Person, contentDescription = null) },
                label = { Text("Mi perfil") },
                selected = false,
                onClick = {
                    scope.launch { drawerState.close() }
                    navController.navigate(PerfilRoute) { launchSingleTop = true }
                }
            )

            HorizontalDivider()

            NavigationDrawerItem(
                icon = { Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null) },
                label = { Text("Cerrar sesión") },
                selected = false,
                onClick = {
                    // No cerramos sesión todavía: primero preguntamos
                    mostrarDialogo = true
                }
            )
        }
    }

    if (mostrarDialogo) {
        AlertDialog(
            // Tocar fuera del diálogo o pulsar Atrás = cancelar
            onDismissRequest = { mostrarDialogo = false },
            title = { Text("Cerrar sesión") },
            text = { Text("¿Seguro que quieres cerrar sesión?") },
            confirmButton = {
                TextButton(onClick = {
                    mostrarDialogo = false
                    onCerrarSesion()          // vacía la sesión y el carrito
                    navController.navigate(LoginRoute) {
                        // Borra TODA la pila (Home, Carrito, Perfil...) antes de ir a Login
                        popUpTo(navController.graph.id) { inclusive = true }
                    }
                }) { Text("Sí, salir") }
            },
            dismissButton = {
                // Cancelar: cerramos el diálogo y seguimos en Home
                TextButton(onClick = { mostrarDialogo = false }) { Text("Cancelar") }
            }
        )
    }
}