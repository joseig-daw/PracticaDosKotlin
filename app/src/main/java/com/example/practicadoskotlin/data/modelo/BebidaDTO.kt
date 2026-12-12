package com.example.practicadoskotlin.data.modelo

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
@SerialName("bebida")
data class BebidaDTO(
    override val id: Int,
    override val nombre: String,
    override val precio: Double,
    val size: SIZE = SIZE.MEDIANO
) : ProductoDTO