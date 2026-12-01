package com.museo.museos.data.model

data class QrResultado(
    val codigo: String,
    val titulo: String,
    val tipo: String, // "Museo", "Publicación", "Curso"
    val subtitulo: String,
    val descripcion: String,
    val idReferencia: Long = 0,
    val urlExterna: String = ""
)
