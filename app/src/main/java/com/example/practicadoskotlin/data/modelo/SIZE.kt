package com.example.practicadoskotlin.data.modelo
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
enum class SIZE {
    @SerialName("PEQUENYA") PEQUENIO,
    @SerialName("MEDIANA") MEDIANO,
    GRANDE
}