package com.example.practicadoskotlin.data.repositories

import com.example.practicadoskotlin.data.modelo.ErrorDTO
import kotlinx.serialization.json.Json
import retrofit2.Response

// Ejecuta una petición y convierte cualquier excepción (sin red, timeout...) en Result.failure
suspend fun <T> llamarApi(peticion: suspend () -> Response<T>): Result<Response<T>> {
    return try {
        Result.success(peticion())
    } catch (e: Exception) {
        Result.failure(e)
    }
}
private val jsonErrores = Json { ignoreUnknownKeys = true }

// Lee el {"message": "..."} que manda el servidor cuando responde con error
fun Response<*>.mensajeError(): String? {
    val texto = errorBody()?.string() ?: return null
    return try {
        jsonErrores.decodeFromString<ErrorDTO>(texto).message
    } catch (e: Exception) {
        null    // el cuerpo no tenía ese formato
    }
}