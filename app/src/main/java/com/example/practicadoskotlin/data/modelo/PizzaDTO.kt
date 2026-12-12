package com.example.practicadoskotlin.data.modelo

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
@SerialName("pizza")
data class PizzaDTO(
    override val id: Int,
    override val nombre: String,
    override val precio: Double,
    val size: SIZE = SIZE.MEDIANO,
    val ingredientes: List<IngredienteDTO> = emptyList()
) : ProductoDTO