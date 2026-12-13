package com.example.practicadoskotlin.ui.carrito

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.practicadoskotlin.data.modelo.LineaPedidoDTO
import com.example.practicadoskotlin.data.repositories.PedidoRepository
import com.example.practicadoskotlin.data.repositories.SesionRepository
import com.example.practicadoskotlin.data.repositories.mensajeError
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.Response

class CarritoViewModel(
    private val pedidoRepository: PedidoRepository,
    private val sesionRepository: SesionRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CarritoUiState())
    val uiState: StateFlow<CarritoUiState> = _uiState.asStateFlow()

    init {
        observarCarrito()
        cargarCarrito()
    }

    // El carrito vive en PedidoRepository: Home y Carrito leen el mismo StateFlow,
    // así que cualquier cambio aquí se ve también en el Badge de Home
    private fun observarCarrito() {
        viewModelScope.launch {
            pedidoRepository.carrito.collect { carrito ->
                _uiState.update {
                    it.copy(
                        lineas = carrito?.lineasPedidos ?: emptyList(),
                        totalUnidades = carrito?.totalUnidades ?: 0,
                        precioTotal = carrito?.precioTotal ?: 0.0
                    )
                }
            }
        }
    }

    private fun cargarCarrito() {
        val cliente = sesionRepository.cliente.value ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, error = null) }
            val ok = pedidoRepository.cargarCarrito(cliente.id)
            _uiState.update {
                if (ok) it.copy(cargando = false)
                else it.copy(
                    cargando = false,
                    error = "No se pudo cargar el carrito. Comprueba tu conexión."
                )
            }
        }
    }

    fun onReintentarClick() = cargarCarrito()

    // ----- Eventos desde la UI -----
    fun onIncrementar(linea: LineaPedidoDTO) {
        if (linea.cantidad >= 10) return
        cambiarCantidad(linea, linea.cantidad + 1)
    }

    fun onDecrementar(linea: LineaPedidoDTO) {
        if (linea.cantidad <= 1) return      // nunca 0 ni negativo: para eso está Eliminar
        cambiarCantidad(linea, linea.cantidad - 1)
    }

    fun onEliminar(linea: LineaPedidoDTO) {
        val cliente = sesionRepository.cliente.value ?: return
        ejecutar { pedidoRepository.eliminarLinea(cliente.id, linea.id) }
    }

    fun onToastMostrado() {
        _uiState.update { it.copy(mensajeError = null) }
    }

    private fun cambiarCantidad(linea: LineaPedidoDTO, nueva: Int) {
        val cliente = sesionRepository.cliente.value ?: return
        ejecutar { pedidoRepository.cambiarCantidad(cliente.id, linea.id, nueva) }
    }

    // Común a + / − / eliminar: bloquea los botones mientras dura y traduce el error.
    // Si va bien no hay que tocar nada: el repository recarga el carrito y observarCarrito lo pinta
    private fun ejecutar(peticion: suspend () -> Result<Response<Unit>>) {
        if (_uiState.value.actualizando) return
        viewModelScope.launch {
            _uiState.update { it.copy(actualizando = true) }
            val response = peticion().getOrNull()
            val mensaje = when {
                response == null -> "No se pudo conectar con el servidor."
                response.isSuccessful -> null
                else -> response.mensajeError() ?: "Error del servidor (${response.code()})."
            }
            _uiState.update { it.copy(actualizando = false, mensajeError = mensaje) }
        }
    }
}