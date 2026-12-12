package com.example.practicadoskotlin.data.repositories

import ClienteApiService
import com.example.practicadoskotlin.data.modelo.ClienteDTO
import com.example.practicadoskotlin.data.modelo.LoginDTO
import retrofit2.Response

class ClienteRepository(private val apiService: ClienteApiService) {

    suspend fun registrar(cliente: ClienteDTO): Result<Response<ClienteDTO>> =
        llamarApi { apiService.registrar(cliente) }

    suspend fun login(email: String, password: String): Result<Response<ClienteDTO>> =
        llamarApi { apiService.login(LoginDTO(email, password)) }

    suspend fun actualizar(cliente: ClienteDTO): Result<Response<ClienteDTO>> =
        llamarApi { apiService.actualizar(cliente.id, cliente) }
}