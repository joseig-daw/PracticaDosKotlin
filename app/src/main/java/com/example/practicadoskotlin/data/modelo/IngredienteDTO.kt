package com.example.practicadoskotlin.data.modelo
import kotlinx.serialization.Serializable

@Serializable
data class IngredienteDTO(
    val id: Int,
    val nombre: String,
    val alergenos: List<String> = emptyList(),
    val stock: Int = 0,
    val esVegano: Boolean = false
)