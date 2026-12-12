package com.example.practicadoskotlin.data.repositories

import com.example.practicadoskotlin.data.modelo.ProductoDTO
import com.example.practicadoskotlin.data.network.ProductoApiService
import retrofit2.Response

class ProductoRepository(private val apiService: ProductoApiService) {

    suspend fun getProductos(): Result<Response<List<ProductoDTO>>> =
        llamarApi { apiService.getProductos() }
}