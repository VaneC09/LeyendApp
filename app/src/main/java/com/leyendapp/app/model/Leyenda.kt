package com.leyendapp.app.model

data class Leyenda(
    val id: String = "",
    val titulo: String = "",
    val descripcion: String = "",
    val categoria: String = "",
    val ubicacion: String = "",
    val latitud: Double = 0.0,
    val longitud: Double = 0.0,
    val imagenUrl: String = "",
    val radioDesbloqueoMetros: Double = 300.0,
    val creadoPor: String = "",
    val fechaCreacion: Long = 0L
)