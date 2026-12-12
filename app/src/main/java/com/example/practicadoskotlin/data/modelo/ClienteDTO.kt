package com.example.practicadoskotlin.data.modelo
import kotlinx.serialization.Serializable

@Serializable
data class ClienteDTO(
    val id: Int = 0,
    val dni: String,
    val nombre: String,
    val direccion: String,
    val telefono: String,
    val email: String,
    val password: String = ""
)