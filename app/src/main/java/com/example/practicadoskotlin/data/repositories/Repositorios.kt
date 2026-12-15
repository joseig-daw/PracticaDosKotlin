package com.example.practicadoskotlin.data.repositories

import com.example.practicadoskotlin.data.network.RetrofitInstance

// Una sola instancia de cada repositorio para toda la app (Singleton, como RetrofitInstance).
// Al ser un object vive mientras vive la app, así que no se pierde al girar el móvil.
object Repositorios {
    val productoRepository = ProductoRepository(RetrofitInstance.productoApi)
    val clienteRepository = ClienteRepository(RetrofitInstance.clienteApi)
    val sesionRepository = SesionRepository()
    val pedidoRepository = PedidoRepository(RetrofitInstance.pedidoApi)
}