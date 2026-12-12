package com.example.practicadoskotlin.data.repositories

import com.example.practicadoskotlin.data.modelo.CantidadRequest
import com.example.practicadoskotlin.data.modelo.DetallePedidoDTO
import com.example.practicadoskotlin.data.modelo.EstadoPedido
import com.example.practicadoskotlin.data.modelo.NuevaLineaRequest
import com.example.practicadoskotlin.data.modelo.PedidoDTO
import com.example.practicadoskotlin.data.network.PedidoApiService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import retrofit2.Response

class PedidoRepository(private val apiService: PedidoApiService) {

    // El carrito actual (las líneas del pedido PENDIENTE). null = carrito vacío
    private val _carrito = MutableStateFlow<DetallePedidoDTO?>(null)
    val carrito: StateFlow<DetallePedidoDTO?> = _carrito.asStateFlow()

    // Busca el pedido PENDIENTE del cliente y carga sus líneas. Devuelve false si falla
    suspend fun cargarCarrito(clienteId: Int): Boolean {
        val pedidos = llamarApi { apiService.getPedidosCliente(clienteId) }.getOrNull()
        if (pedidos == null || !pedidos.isSuccessful) return false

        val pendiente = pedidos.body()?.firstOrNull { it.estadoPedido == EstadoPedido.PENDIENTE }
        if (pendiente == null) {
            _carrito.value = null      // no hay pedido pendiente: carrito vacío
            return true
        }

        val lineas = llamarApi { apiService.getLineasPedido(pendiente.id) }.getOrNull()
        if (lineas == null || !lineas.isSuccessful) return false

        _carrito.value = lineas.body()
        return true
    }

    suspend fun anadirLinea(clienteId: Int, productoId: Int, cantidad: Int): Result<Response<PedidoDTO>> {
        val result = llamarApi { apiService.anadirLinea(
            NuevaLineaRequest(
                clienteId,
                productoId,
                cantidad
            )
        ) }
        if (result.getOrNull()?.isSuccessful == true) cargarCarrito(clienteId)
        return result
    }

    suspend fun cambiarCantidad(clienteId: Int, lineaId: Int, cantidad: Int): Result<Response<Unit>> {
        val result = llamarApi { apiService.actualizarLinea(lineaId, CantidadRequest(cantidad)) }
        if (result.getOrNull()?.isSuccessful == true) cargarCarrito(clienteId)
        return result
    }

    suspend fun eliminarLinea(clienteId: Int, lineaId: Int): Result<Response<Unit>> {
        val result = llamarApi { apiService.eliminarLinea(lineaId) }
        if (result.getOrNull()?.isSuccessful == true) cargarCarrito(clienteId)
        return result
    }

    // Al cerrar sesión, que el siguiente usuario no vea el carrito del anterior
    fun vaciar() { _carrito.value = null }
}