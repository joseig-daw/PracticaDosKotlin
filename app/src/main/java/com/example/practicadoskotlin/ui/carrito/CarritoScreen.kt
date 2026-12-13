package com.example.practicadoskotlin.ui.carrito

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.practicadoskotlin.data.modelo.LineaPedidoDTO
import com.example.practicadoskotlin.ui.home.etiquetaPara
import com.example.practicadoskotlin.ui.home.tamano
import com.example.practicadoskotlin.ui.home.tipo

private fun Double.euros(): String = "%.2f €".format(this)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CarritoScreen(navController: NavController, viewModel: CarritoViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(uiState.mensajeError) {
        uiState.mensajeError?.let { mensaje ->
            Toast.makeText(context, mensaje, Toast.LENGTH_LONG).show()
            viewModel.onToastMostrado()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Carrito") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        },
        bottomBar = {
            if (!uiState.cargando && uiState.error == null && !uiState.vacio) {
                ResumenCarrito(uiState.totalUnidades, uiState.precioTotal)
            }
        }
    ) { padding ->
        val modifier = Modifier
            .fillMaxSize()
            .padding(padding)

        when {
            uiState.cargando -> Box(modifier, contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }

            uiState.error != null -> Column(
                modifier = modifier.padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(uiState.error ?: "", textAlign = TextAlign.Center)
                Spacer(Modifier.height(16.dp))
                Button(onClick = viewModel::onReintentarClick) { Text("Reintentar") }
            }

            uiState.vacio -> Box(modifier, contentAlignment = Alignment.Center) {
                Text("Tu carrito está vacío", style = MaterialTheme.typography.titleMedium)
            }

            else -> LazyColumn(
                modifier = modifier,
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(uiState.lineas, key = { it.id }) { linea ->
                    LineaCarrito(
                        linea = linea,
                        actualizando = uiState.actualizando,
                        onIncrementar = { viewModel.onIncrementar(linea) },
                        onDecrementar = { viewModel.onDecrementar(linea) },
                        onEliminar = { viewModel.onEliminar(linea) }
                    )
                }
            }
        }
    }
}

// Una línea del pedido: nombre, tamaño, precio unitario, cantidad y subtotal
@Composable
private fun LineaCarrito(
    linea: LineaPedidoDTO,
    actualizando: Boolean,
    onIncrementar: () -> Unit,
    onDecrementar: () -> Unit,
    onEliminar: () -> Unit
) {
    val producto = linea.producto
    val tamano = producto.tamano()?.etiquetaPara(producto.tipo())

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        producto.nombre,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        listOfNotNull(tamano, "${linea.precioUnitario.euros()} / ud.")
                            .joinToString(" · "),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onEliminar, enabled = !actualizando) {
                    Icon(
                        Icons.Filled.Delete,
                        contentDescription = "Eliminar ${producto.nombre}",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                FilledTonalIconButton(
                    onClick = onDecrementar,
                    enabled = !actualizando && linea.cantidad > 1,
                    modifier = Modifier.size(34.dp)
                ) {
                    Icon(Icons.Filled.Remove, contentDescription = "Quitar una unidad")
                }
                Text(
                    "${linea.cantidad}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.widthIn(min = 40.dp)
                )
                FilledTonalIconButton(
                    onClick = onIncrementar,
                    enabled = !actualizando && linea.cantidad < 10,
                    modifier = Modifier.size(34.dp)
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "Añadir una unidad")
                }
                Spacer(Modifier.weight(1f))
                Text(
                    linea.subtotal.euros(),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

// Barra inferior con el total
@Composable
private fun ResumenCarrito(totalUnidades: Int, precioTotal: Double) {
    Surface(tonalElevation = 3.dp) {
        Column {
            HorizontalDivider()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    if (totalUnidades == 1) "1 producto" else "$totalUnidades productos",
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    "Total: ${precioTotal.euros()}",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}