package com.example.practicadoskotlin.navigation

import kotlinx.serialization.Serializable

// Cada object es UN destino de la app (patrón Singleton: solo existe una instancia).
// @Serializable permite que Navigation Compose lo guarde internamente en la pila.

@Serializable
object LoginRoute

@Serializable
object RegistroRoute

@Serializable
object HomeRoute

@Serializable
object CarritoRoute

@Serializable
object PerfilRoute
