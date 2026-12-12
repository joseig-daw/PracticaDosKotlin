package com.example.practicadoskotlin.data.network

import com.example.practicadoskotlin.data.modelo.ProductoDTO
import retrofit2.Response
import retrofit2.http.GET

interface ProductoApiService {
    @GET("productos")
    suspend fun getProductos(): Response<List<ProductoDTO>>
}