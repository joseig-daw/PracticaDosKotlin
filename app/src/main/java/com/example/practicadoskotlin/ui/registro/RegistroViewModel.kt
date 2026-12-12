package com.example.practicadoskotlin.ui.registro

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.practicadoskotlin.data.modelo.ClienteDTO
import com.example.practicadoskotlin.data.repositories.ClienteRepository
import com.example.practicadoskotlin.data.repositories.SesionRepository
import com.example.practicadoskotlin.data.repositories.mensajeError
import com.example.practicadoskotlin.ui.validadores.validarDni
import com.example.practicadoskotlin.ui.validadores.validarEmail
import com.example.practicadoskotlin.ui.validadores.validarNombre
import com.example.practicadoskotlin.ui.validadores.validarPassword
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class RegistroViewModel(
    private val clienteRepository: ClienteRepository,
    private val sesionRepository: SesionRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegistroUiState())
    val uiState: StateFlow<RegistroUiState> = _uiState.asStateFlow()

    fun onDniChange(valor: String) = actualizar { it.copy(dni = valor) }
    fun onNombreChange(valor: String) = actualizar { it.copy(nombre = valor) }
    fun onDireccionChange(valor: String) = actualizar { it.copy(direccion = valor) }
    fun onTelefonoChange(valor: String) = actualizar { it.copy(telefono = valor) }
    fun onEmailChange(valor: String) = actualizar { it.copy(email = valor) }
    fun onPasswordChange(valor: String) = actualizar { it.copy(password = valor) }
    fun onConfirmarChange(valor: String) = actualizar { it.copy(confirmar = valor) }

    fun onTogglePasswordVisible() {
        _uiState.update { it.copy(passwordVisible = !it.passwordVisible) }
    }

    fun onRegistrarClick() {
        val s = _uiState.value
        if (!s.botonHabilitado || s.cargando) return

        val nuevoCliente = ClienteDTO(
            dni = s.dni.trim(),
            nombre = s.nombre.trim(),
            direccion = s.direccion.trim(),
            telefono = s.telefono.trim(),
            email = s.email.trim(),
            password = s.password
        )

        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, error = null) }

            val result = clienteRepository.registrar(nuevoCliente)
            val response = result.getOrNull()
            val cliente = response?.body()

            when {
                response == null -> {
                    Log.e("VM", "Fallo en registro", result.exceptionOrNull())
                    mostrarError("No se pudo conectar con el servidor. Comprueba tu conexión.")
                }
                response.isSuccessful && cliente != null -> {
                    sesionRepository.iniciarSesion(cliente)   // registrado = sesión iniciada
                    _uiState.update { it.copy(cargando = false, registroCompletado = true) }
                }
                response.code() == 400 -> {
                    val mensaje = response.mensajeError() ?: "Revisa los datos introducidos"
                    _uiState.update {
                        it.copy(
                            cargando = false,
                            error = mensaje,
                            // marca en rojo el campo concreto, además del mensaje general
                            emailError = if (mensaje.contains("email", ignoreCase = true)) mensaje else it.emailError,
                            dniError = if (mensaje.contains("DNI", ignoreCase = true)) mensaje else it.dniError
                        )
                    }
                }
                else -> mostrarError("Error del servidor (${response.code()}). Inténtalo más tarde.")
            }
        }
    }

    private fun mostrarError(mensaje: String) {
        _uiState.update { it.copy(cargando = false, error = mensaje) }
    }

    private fun actualizar(cambio: (RegistroUiState) -> RegistroUiState) {
        _uiState.update { validar(cambio(it)) }
    }

    private fun validar(s: RegistroUiState): RegistroUiState {
        val dniError = validarDni(s.dni)
        val nombreError = validarNombre(s.nombre)
        val emailError = validarEmail(s.email)
        val passwordError = validarPassword(s.password)
        val confirmError =
            if (s.confirmar.isNotEmpty() && s.confirmar != s.password)
                "Las contraseñas no coinciden" else null

        val todosRellenos = listOf(
            s.dni, s.nombre, s.direccion, s.telefono, s.email, s.password, s.confirmar
        ).all { it.isNotBlank() }

        val sinErrores = listOf(
            dniError, nombreError, emailError, passwordError, confirmError
        ).all { it == null }

        return s.copy(
            dniError = dniError,
            nombreError = nombreError,
            emailError = emailError,
            passwordError = passwordError,
            confirmError = confirmError,
            botonHabilitado = todosRellenos && sinErrores
        )
    }
}