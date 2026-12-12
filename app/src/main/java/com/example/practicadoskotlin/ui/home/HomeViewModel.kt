package com.example.practicadoskotlin.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.practicadoskotlin.data.modelo.SIZE
import com.example.practicadoskotlin.data.repositories.PedidoRepository
import com.example.practicadoskotlin.data.repositories.ProductoRepository
import com.example.practicadoskotlin.data.repositories.SesionRepository
import com.example.practicadoskotlin.data.repositories.mensajeError
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class HomeViewModel(
    private val productoRepository: ProductoRepository,
    private val pedidoRepository: PedidoRepository,
    private val sesionRepository: SesionRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        cargarProductos()
        observarCarrito()
        cargarCarrito()
    }

    // ----- Catálogo -----
    private fun cargarProductos() {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, error = null) }

            val response = productoRepository.getProductos().getOrNull()
            val productos = response?.body()

            if (response?.isSuccessful == true && productos != null) {
                // Agrupa las variantes por nombre: "Pizza Pepperoni" x3 → 1 tarjeta
                val items = productos.groupBy { it.nombre }.values.map { ItemCatalogo(it) }
                _uiState.update { it.copy(cargando = false, items = items) }
            } else {
                val mensaje = if (response == null)
                    "No se pudo conectar con el servidor. Comprueba tu conexión."
                else
                    "No se pudieron cargar los productos (error ${response.code()})."
                _uiState.update { it.copy(cargando = false, error = mensaje) }
            }
        }
    }

    fun onReintentarClick() = cargarProductos()

    // ----- Carrito -----
    // Cada vez que el carrito del repository cambia, copiamos su resumen al UiState
    private fun observarCarrito() {
        viewModelScope.launch {
            pedidoRepository.carrito.collect { carrito ->
                _uiState.update {
                    it.copy(
                        totalProductos = carrito?.totalUnidades ?: 0,
                        precioTotal = carrito?.precioTotal ?: 0.0
                    )
                }
            }
        }
    }

    // Al entrar en Home, pedimos al servidor el carrito que ya tuviera el cliente
    private fun cargarCarrito() {
        val cliente = sesionRepository.cliente.value ?: return
        viewModelScope.launch {
            pedidoRepository.cargarCarrito(cliente.id)
        }
    }

    // ----- Eventos desde la UI -----
    fun onCantidadChange(id: Int, nuevaCantidad: Int) =
        actualizarItem(id) { it.copy(cantidad = nuevaCantidad.coerceIn(1, 10)) }

    fun onSizeChange(id: Int, nuevoSize: SIZE) =
        actualizarItem(id) { it.copy(size = nuevoSize) }

    fun onAnadirClick(id: Int) {
        val item = _uiState.value.items.firstOrNull { it.idGrupo == id } ?: return
        val cliente = sesionRepository.cliente.value ?: return
        if (_uiState.value.anadiendo) return

        viewModelScope.launch {
            _uiState.update { it.copy(anadiendo = true) }

            // item.producto es la variante del tamaño elegido: su id es el que va al servidor
            val response = pedidoRepository
                .anadirLinea(cliente.id, item.producto.id, item.cantidad)
                .getOrNull()

            when {
                response == null -> mostrarMensajeError(
                    "No se pudo conectar con el servidor. Comprueba tu conexión.")
                response.isSuccessful ->
                    _uiState.update { it.copy(anadiendo = false, productosAnadidos = item.cantidad) }
                else -> mostrarMensajeError(
                    response.mensajeError() ?: "No se pudo añadir al carrito (error ${response.code()}).")
            }
        }
    }

    fun onToastMostrado() {
        _uiState.update { it.copy(productosAnadidos = null, mensajeError = null) }
    }

    fun onCerrarSesion() {
        sesionRepository.cerrarSesion()
        pedidoRepository.vaciar()
    }

    // ----- Lógica interna -----
    private fun mostrarMensajeError(mensaje: String) {
        _uiState.update { it.copy(anadiendo = false, mensajeError = mensaje) }
    }

    private fun actualizarItem(id: Int, cambio: (ItemCatalogo) -> ItemCatalogo) {
        _uiState.update { estado ->
            estado.copy(
                items = estado.items.map { item ->
                    if (item.idGrupo == id) cambio(item) else item
                }
            )
        }
    }
}