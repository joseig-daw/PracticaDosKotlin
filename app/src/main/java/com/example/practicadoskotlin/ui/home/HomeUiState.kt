package com.example.practicadoskotlin.ui.home

import com.example.practicadoskotlin.data.modelo.BebidaDTO
import com.example.practicadoskotlin.data.modelo.PastaDTO
import com.example.practicadoskotlin.data.modelo.PizzaDTO
import com.example.practicadoskotlin.data.modelo.ProductoDTO
import com.example.practicadoskotlin.data.modelo.SIZE

// Una tarjeta del catálogo: todas las variantes (tamaños) de un mismo producto
data class ItemCatalogo(
    val variantes: List<ProductoDTO>,
    val cantidad: Int = 1,
    val size: SIZE = SIZE.MEDIANO
) {
    // Identificador estable de la tarjeta (no cambia al cambiar de tamaño)
    val idGrupo: Int get() = variantes.first().id

    // La variante del tamaño elegido; si no existe (p. ej. pasta), la primera
    val producto: ProductoDTO get() =
        variantes.firstOrNull { it.tamano() == size } ?: variantes.first()

    // Tamaños disponibles para este producto
    val tamanos: List<SIZE> get() = variantes.mapNotNull { it.tamano() }

    val precioUnitario: Double get() = producto.precio
    val subtotal: Double get() = precioUnitario * cantidad
}

data class HomeUiState(
    val cargando: Boolean = true,
    val error: String? = null,
    val items: List<ItemCatalogo> = emptyList(),

    // Resumen del carrito (viene del servidor a través de PedidoRepository)
    val totalProductos: Int = 0,
    val precioTotal: Double = 0.0,

    val anadiendo: Boolean = false,          // POST /pedidos/lineas en curso
    val productosAnadidos: Int? = null,      // Toast de éxito
    val mensajeError: String? = null         // Toast de error al añadir
) {
    val pizzas: List<ItemCatalogo> get() = items.filter { it.producto is PizzaDTO }
    val pastas: List<ItemCatalogo> get() = items.filter { it.producto is PastaDTO }
    val bebidas: List<ItemCatalogo> get() = items.filter { it.producto is BebidaDTO }
}