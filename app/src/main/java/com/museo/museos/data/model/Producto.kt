package com.museo.museos.data.model

data class Producto(
    val id: Long = 0,
    val titulo: String,
    val descripcion: String,
    val categoria: String, // "Cursos", "Libros", "Materiales"
    val precioUsd: Double,
    val stock: Int = 10,
    val esCurso: Boolean = false,
    val rating: Double = 4.7
)
