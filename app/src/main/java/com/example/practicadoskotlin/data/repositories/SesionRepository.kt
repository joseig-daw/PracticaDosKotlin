package com.example.practicadoskotlin.data.repositories

import com.example.practicadoskotlin.data.modelo.ClienteDTO
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SesionRepository {
    private val _cliente = MutableStateFlow<ClienteDTO?>(null)
    val cliente: StateFlow<ClienteDTO?> = _cliente.asStateFlow()

    fun iniciarSesion(cliente: ClienteDTO) { _cliente.value = cliente }

    fun cerrarSesion() { _cliente.value = null }
}