package com.example.practicadoskotlin.data.modelo

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
@SerialName("pasta")
data class PastaDTO(
    override val id: Int,
    override val nombre: String,
    override val precio: Double,
    val ingredientes: List<IngredienteDTO> = emptyList()
) : ProductoDTO
