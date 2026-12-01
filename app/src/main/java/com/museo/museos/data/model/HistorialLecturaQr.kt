package com.museo.museos.data.model

data class HistorialLecturaQr(
    val id: Long = 0,
    val userId: Long,
    val codigo: String,
    val titulo: String,
    val tipo: String, // "Museo", "Publicación", "Curso"
    val fecha: String
)
