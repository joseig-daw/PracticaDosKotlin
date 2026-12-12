package com.example.practicadoskotlin.ui.home

import com.example.practicadoskotlin.data.modelo.SIZE

fun SIZE.etiqueta(): String = when (this) {
    SIZE.PEQUENIO -> "Pequeño"
    SIZE.MEDIANO -> "Mediano"
    SIZE.GRANDE -> "Grande"
}