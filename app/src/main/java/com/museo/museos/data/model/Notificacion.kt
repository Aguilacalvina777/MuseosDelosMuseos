package com.museo.museos.data.model

data class Notificacion(
    val id: Long = 0,
    val userId: Long = 0, // 0 significa global
    val titulo: String,
    val descripcion: String,
    val categoria: String, // "Cursos", "Museos", "Pedidos", "General"
    val tiempoRelativo: String,
    val pantallaDestino: String = "INICIO",
    val leida: Boolean = false
)
