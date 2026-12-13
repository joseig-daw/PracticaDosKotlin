package com.example.practicadoskotlin.ui.perfil

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.practicadoskotlin.ui.registro.CampoTexto

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PerfilScreen(navController: NavController, viewModel: PerfilViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    // Aviso de "Datos guardados" una sola vez
    LaunchedEffect(uiState.guardadoOk) {
        if (uiState.guardadoOk) {
            snackbarHostState.showSnackbar("Datos guardados")
            viewModel.onGuardadoMostrado()
        }
    }

    val transformacion =
        if (uiState.passwordVisible) VisualTransformation.None
        else PasswordVisualTransformation(mask = '*')

    val iconoOjo: @Composable () -> Unit = {
        IconButton(onClick = viewModel::onTogglePasswordVisible) {
            Icon(
                imageVector = if (uiState.passwordVisible) Icons.Filled.VisibilityOff
                else Icons.Filled.Visibility,
                contentDescription = if (uiState.passwordVisible) "Ocultar contraseña"
                else "Mostrar contraseña"
            )
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mi perfil") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            val editable = !uiState.guardando

            // El DNI identifica al cliente: se muestra pero no se edita
            CampoTexto(uiState.dni, {}, "DNI", null, enabled = false)
            CampoTexto(
                uiState.nombre, viewModel::onNombreChange, "Nombre", uiState.nombreError,
                enabled = editable
            )
            CampoTexto(
                uiState.direccion, viewModel::onDireccionChange, "Dirección", null,
                enabled = editable
            )
            CampoTexto(
                uiState.telefono, viewModel::onTelefonoChange, "Teléfono", null,
                enabled = editable,
                keyboardType = KeyboardType.Phone
            )
            CampoTexto(
                uiState.email, viewModel::onEmailChange, "Email", uiState.emailError,
                enabled = editable,
                keyboardType = KeyboardType.Email
            )
            CampoTexto(
                uiState.password, viewModel::onPasswordChange, "Contraseña", uiState.passwordError,
                enabled = editable,
                keyboardType = KeyboardType.Password,
                visualTransformation = transformacion,
                trailingIcon = iconoOjo
            )

            uiState.error?.let { mensaje ->
                Text(mensaje, color = MaterialTheme.colorScheme.error)
            }

            Spacer(Modifier.height(8.dp))

            Button(
                onClick = viewModel::onGuardarClick,
                enabled = uiState.botonHabilitado && !uiState.guardando,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (uiState.guardando) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                else Text("Guardar cambios")
            }
        }
    }
}