package com.example.practicadoskotlin.ui.carrito

import com.example.practicadoskotlin.data.modelo.LineaPedidoDTO

data class CarritoUiState(
    val cargando: Boolean = true,             // primera carga del carrito
    val error: String? = null,                // no se pudo cargar → pantalla con Reintentar
    val lineas: List<LineaPedidoDTO> = emptyList(),
    val totalUnidades: Int = 0,
    val precioTotal: Double = 0.0,
    val actualizando: Boolean = false,        // PUT / DELETE en curso → botones desactivados
    val mensajeError: String? = null          // una operación falló → Toast
) {
    val vacio: Boolean get() = lineas.isEmpty()
}