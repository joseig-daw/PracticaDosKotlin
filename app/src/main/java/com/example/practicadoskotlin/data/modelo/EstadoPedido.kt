package com.example.practicadoskotlin.data.modelo

import kotlinx.serialization.Serializable

@Serializable
enum class EstadoPedido {
    PENDIENTE,FINALIZADO,CANCELADO,ENTREGADO
}