package com.leyendapp.app.model

data class User(
    val uid: String = "",
    val nombre: String = "",
    val email: String = "",
    val rol: String = "usuario", // "usuario" o "admin"
    val puntos: Int = 0,
    val nivel: Int = 1,
    val insignias: List<String> = emptyList(),
    val leyendasDesbloqueadas: List<String> = emptyList(),
    val fotoPerfil: String? = null
)