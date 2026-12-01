package com.museo.museos.data.model

data class Usuario(
    val id: Long = 0,
    val nombre: String,
    val email: String,
    val password: String,
    val avatarUri: String = "",
    val rol: Rol = Rol.CLIENTE,
    val telefono: String = "",
    val pais: String = "Chile",
    val ciudad: String = "Santiago",
    val direccion: String = ""
)
