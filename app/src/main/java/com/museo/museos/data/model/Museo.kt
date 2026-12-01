package com.museo.museos.data.model

data class Museo(
    val id: Long = 0,
    val nombre: String,
    val pais: String,
    val ciudad: String,
    val descripcion: String,
    val categoria: String = "Arte colonial",
    val rating: Double = 4.8,
    val resenasCount: Int = 120,
    val recorridoVirtualUrl: String = "https://www.google.com/culturalinstitute/beta/",
    val latitud: Double,
    val longitud: Double,
    val estaPublicado: Boolean = true,
    val esFavorito: Boolean = false
)
