package com.example.practicadoskotlin.data.modelo

import kotlinx.serialization.Serializable

@Serializable
sealed interface ProductoDTO {
    val id: Int
    val nombre: String
    val precio: Double
}