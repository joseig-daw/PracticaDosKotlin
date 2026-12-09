package com.example.practicadoskotlin.data.modelo

sealed interface ProductoDTO {
    val id: Int
    val nombre: String
    val precio: Double
}