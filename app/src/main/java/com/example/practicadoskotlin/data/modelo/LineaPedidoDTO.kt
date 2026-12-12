package com.example.practicadoskotlin.data.modelo

import kotlinx.serialization.Serializable

@Serializable
data class LineaPedidoDTO(
    val id: Int,
    val cantidad: Int,
    val producto: ProductoDTO,
    val precioUnitario: Double,
    val subtotal: Double
)
