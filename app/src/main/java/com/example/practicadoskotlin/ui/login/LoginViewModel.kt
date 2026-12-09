package com.example.practicadoskotlin.ui.login

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.practicadoskotlin.data.modelo.LoginDTO
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LoginViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onEmailChange(valor: String) {
        _uiState.update { recalcular(it.copy(email = valor)) }
    }

    fun onPasswordChange(valor: String) {
        _uiState.update { recalcular(it.copy(password = valor)) }
    }

    fun onTogglePasswordVisible() {
        _uiState.update { it.copy(passwordVisible = !it.passwordVisible) }
    }
    suspend fun esperarCincoSegundos() {
        //Bloqueo explícito del hilo
        Log.d("hilos","Hilo bloqueado durante 5 segundos")
        delay(10000)
        Log.d("hilos","Fin del bloqueo")
    }
    fun onLoginClick() {
        viewModelScope.launch(Dispatchers.Main)
        { //Lanza una corutina de IO, bloqueando el hilo secundario pero liberando el principal
            esperarCincoSegundos()
        }
        val s = _uiState.value
        if (!s.botonHabilitado) return

        val loginDto = LoginDTO(email = s.email, password = s.password)
        Log.d("Login", loginDto.toString())
        _uiState.update { it.copy(loginCorrecto = true)}
    }

    private fun recalcular(s: LoginUiState): LoginUiState =
        s.copy(botonHabilitado = s.email.isNotBlank() && s.password.isNotBlank())
}