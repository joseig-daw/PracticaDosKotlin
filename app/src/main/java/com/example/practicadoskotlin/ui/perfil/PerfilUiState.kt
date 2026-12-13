package com.example.practicadoskotlin.ui.perfil

data class PerfilUiState(
    // Datos del formulario
    val dni: String = "",            // solo lectura
    val nombre: String = "",
    val direccion: String = "",
    val telefono: String = "",
    val email: String = "",
    val password: String = "",
    val passwordVisible: Boolean = false,

    // Errores de validación por campo
    val nombreError: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,

    // Estado de la petición
    val guardando: Boolean = false,
    val error: String? = null,           // error del servidor o de conexión
    val guardadoOk: Boolean = false,     // para mostrar "Datos guardados" una vez

    // Hay cambios respecto a la sesión y no hay errores
    val botonHabilitado: Boolean = false
)