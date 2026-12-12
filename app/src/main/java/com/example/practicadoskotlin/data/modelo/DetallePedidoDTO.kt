package com.example.practicadoskotlin.data.modelo

import kotlinx.serialization.Serializable

@Serializable
data class DetallePedidoDTO(
    val pedidoId: Int,
    val lineasPedidos: List<LineaPedidoDTO>,
    val totalUnidades: Int,
    val precioTotal: Double
)
