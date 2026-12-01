package com.museo.museos.data.model

data class CatalogoItem(
    val id: Long = 0,
    val titulo: String,
    val descripcion: String,
    val tipo: String = "Colección",
    val museoId: Long = 1L,
    val paisOrigen: String = "Chile",
    val activo: Boolean = true
)
