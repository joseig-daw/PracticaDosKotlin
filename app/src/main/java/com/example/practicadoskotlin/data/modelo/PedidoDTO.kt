package com.example.practicadoskotlin.data.modelo

import kotlinx.serialization.Serializable
@Serializable
data class PedidoDTO(
    val id: Int,
    val clienteId: Int,
    val fecha: String,
    val estadoPedido: EstadoPedido,
    val metodoPago: String? = null,
    val lineasPedidos: List<LineaPedidoDTO> = emptyList(),
    val totalUnidades: Int = 0,
    val precioTotal: Double = 0.0
)