package com.example.practicadoskotlin.ui.login

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.practicadoskotlin.data.repositories.ClienteRepository
import com.example.practicadoskotlin.data.repositories.SesionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LoginViewModel(
    private val clienteRepository: ClienteRepository,
    private val sesionRepository: SesionRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onEmailChange(valor: String) {
        _uiState.update { recalcular(it.copy(email = valor, error = null)) }
    }

    fun onPasswordChange(valor: String) {
        _uiState.update { recalcular(it.copy(password = valor, error = null)) }
    }

    fun onTogglePasswordVisible() {
        _uiState.update { it.copy(passwordVisible = !it.passwordVisible) }
    }

    fun onLoginClick() {
        val s = _uiState.value
        if (!s.botonHabilitado || s.cargando) return

        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, error = null) }

            val response = clienteRepository.login(s.email.trim(), s.password).getOrNull()
            val cliente = response?.body()

            when {
                response == null ->
                    mostrarError("No se pudo conectar con el servidor. Comprueba tu conexión.")
                response.isSuccessful && cliente != null -> {
                    sesionRepository.iniciarSesion(cliente)
                    Log.d("VM", "Sesión iniciada: $cliente")
                    _uiState.update { it.copy(cargando = false, loginCorrecto = true) }
                }
                response.code() == 401 -> mostrarError("Email o contraseña incorrectos")
                response.code() == 400 -> mostrarError("Introduce el email y la contraseña")
                else -> mostrarError("Error del servidor (${response.code()}). Inténtalo más tarde.")
            }
        }
    }

    private fun mostrarError(mensaje: String) {
        _uiState.update { it.copy(cargando = false, error = mensaje) }
    }

    private fun recalcular(s: LoginUiState): LoginUiState =
        s.copy(botonHabilitado = s.email.isNotBlank() && s.password.isNotBlank())
}