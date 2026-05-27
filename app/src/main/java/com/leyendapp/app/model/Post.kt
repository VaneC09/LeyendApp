package com.leyendapp.app.model

data class Post(
    val id: String = "",
    val autorId: String = "",
    val autorNombre: String = "",
    val leyendaId: String = "",
    val leyendaTitulo: String = "",
    val contenido: String = "",
    val likes: Int = 0,
    val comentarios: Int = 0,
    val fecha: Long = 0L
)