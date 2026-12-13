package com.example.practicadoskotlin

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.rememberNavController
import com.example.compose.AppTheme
import com.example.practicadoskotlin.navigation.AppNavigation

//class MainActivity : ComponentActivity() {
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//        enableEdgeToEdge()
//        setContent {
//            AppTheme(
//            ) {
//                val navController = rememberNavController()
//                NavHost(navController, startDestination = "home") {
//                    composable("login") {
//                        LoginScreen(onGoToRegister = { navController.navigate("register") })
//                    }
//                    composable("register") {
//                        RegistroScreen()
//                    }
//                    composable("home") { HomeScreen() }
//                }
//            }
//        }
//    }
//}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AppTheme {
                // MainActivity solo crea el controlador y se lo pasa a AppNavigation.
                val navController = rememberNavController()
                AppNavigation(navController = navController)
            }
        }
    }
}