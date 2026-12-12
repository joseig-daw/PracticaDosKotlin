package com.example.practicadoskotlin.data.network

import ClienteApiService
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import java.util.concurrent.TimeUnit

object RetrofitInstance {
    private const val BASE_URL = "https://apirest-pizzeria.onrender.com/"

    private val json = Json {
        ignoreUnknownKeys = true      // ignora campos del JSON que el DTO no tiene
        classDiscriminator = "tipo"   // campo que decide si es Pizza, Pasta o Bebida
    }
    private val clienteHttp = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()
    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(clienteHttp)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
    }

    val productoApi: ProductoApiService by lazy {
        retrofit.create(ProductoApiService::class.java)
    }
    val clienteApi: ClienteApiService by lazy { retrofit.create(ClienteApiService::class.java) }
    val pedidoApi: PedidoApiService by lazy { retrofit.create(PedidoApiService::class.java) }
}