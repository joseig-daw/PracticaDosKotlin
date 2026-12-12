package com.example.practicadoskotlin.data.modelo

import kotlinx.serialization.Serializable

@Serializable
data class NuevaLineaRequest(val clienteId: Int, val productoId: Int, val cantidad: Int)

@Serializable
data class CantidadRequest(val cantidad: Int)