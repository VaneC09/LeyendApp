package com.leyendapp.app.model

data class Insignia(
    val id: String = "",
    val nombre: String = "",
    val descripcion: String = "",
    val emoji: String = "",
    val puntosRequeridos: Int = 0,
    val leyendasRequeridas: Int = 0
)