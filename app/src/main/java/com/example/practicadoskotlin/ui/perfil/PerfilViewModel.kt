package com.example.practicadoskotlin.ui.perfil

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.practicadoskotlin.data.modelo.ClienteDTO
import com.example.practicadoskotlin.data.repositories.ClienteRepository
import com.example.practicadoskotlin.data.repositories.SesionRepository
import com.example.practicadoskotlin.data.repositories.mensajeError
import com.example.practicadoskotlin.ui.validadores.validarEmail
import com.example.practicadoskotlin.ui.validadores.validarNombre
import com.example.practicadoskotlin.ui.validadores.validarPassword
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class PerfilViewModel(
    private val clienteRepository: ClienteRepository,
    private val sesionRepository: SesionRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(PerfilUiState())
    val uiState: StateFlow<PerfilUiState> = _uiState.asStateFlow()

    init {
        // Rellena el formulario con el cliente de la sesión (no hace falta pedirlo al servidor)
        sesionRepository.cliente.value?.let { c ->
            _uiState.value = PerfilUiState(
                dni = c.dni,
                nombre = c.nombre,
                direccion = c.direccion,
                telefono = c.telefono,
                email = c.email,
                password = c.password
            )
        }
    }

    // ----- Eventos desde la UI -----
    fun onNombreChange(valor: String) = actualizar { it.copy(nombre = valor) }
    fun onDireccionChange(valor: String) = actualizar { it.copy(direccion = valor) }
    fun onTelefonoChange(valor: String) = actualizar { it.copy(telefono = valor) }
    fun onEmailChange(valor: String) = actualizar { it.copy(email = valor) }
    fun onPasswordChange(valor: String) = actualizar { it.copy(password = valor) }

    fun onTogglePasswordVisible() {
        _uiState.update { it.copy(passwordVisible = !it.passwordVisible) }
    }

    fun onGuardadoMostrado() {
        _uiState.update { it.copy(guardadoOk = false) }
    }

    fun onGuardarClick() {
        val s = _uiState.value
        val original = sesionRepository.cliente.value ?: return
        if (!s.botonHabilitado || s.guardando) return

        // Mismo id y DNI; el resto, lo que hay en el formulario
        val actualizado = original.copy(
            nombre = s.nombre.trim(),
            direccion = s.direccion.trim(),
            telefono = s.telefono.trim(),
            email = s.email.trim(),
            password = s.password
        )

        viewModelScope.launch {
            _uiState.update { it.copy(guardando = true, error = null) }

            val result = clienteRepository.actualizar(actualizado)
            val response = result.getOrNull()

            when {
                response == null -> {
                    Log.e("VM", "Fallo al actualizar perfil", result.exceptionOrNull())
                    mostrarError("No se pudo conectar con el servidor. Comprueba tu conexión.")
                }
                response.isSuccessful -> {
                    // Si el servidor devuelve el cliente, usamos ese; si no, el que enviamos
                    val guardado: ClienteDTO = response.body() ?: actualizado
                    sesionRepository.iniciarSesion(guardado)    // la sesión queda al día
                    _uiState.update {
                        validar(it.copy(guardando = false, guardadoOk = true))
                    }
                }
                response.code() == 400 -> {
                    val mensaje = response.mensajeError() ?: "Revisa los datos introducidos"
                    _uiState.update {
                        it.copy(
                            guardando = false,
                            error = mensaje,
                            emailError = if (mensaje.contains("email", ignoreCase = true)) mensaje else it.emailError
                        )
                    }
                }
                else -> mostrarError("Error del servidor (${response.code()}). Inténtalo más tarde.")
            }
        }
    }

    private fun mostrarError(mensaje: String) {
        _uiState.update { it.copy(guardando = false, error = mensaje) }
    }

    private fun actualizar(cambio: (PerfilUiState) -> PerfilUiState) {
        _uiState.update { validar(cambio(it)).copy(error = null) }
    }

    // Valida los campos y comprueba si hay algo distinto de lo que hay en la sesión
    private fun validar(s: PerfilUiState): PerfilUiState {
        val original = sesionRepository.cliente.value

        val nombreError = validarNombre(s.nombre)
        val emailError = validarEmail(s.email)
        val passwordError = validarPassword(s.password)

        val todosRellenos = listOf(s.nombre, s.direccion, s.telefono, s.email, s.password)
            .all { it.isNotBlank() }
        val sinErrores = listOf(nombreError, emailError, passwordError).all { it == null }
        val hayCambios = original != null && (
                s.nombre.trim() != original.nombre ||
                        s.direccion.trim() != original.direccion ||
                        s.telefono.trim() != original.telefono ||
                        s.email.trim() != original.email ||
                        s.password != original.password
                )

        return s.copy(
            nombreError = nombreError,
            emailError = emailError,
            passwordError = passwordError,
            botonHabilitado = todosRellenos && sinErrores && hayCambios
        )
    }
}