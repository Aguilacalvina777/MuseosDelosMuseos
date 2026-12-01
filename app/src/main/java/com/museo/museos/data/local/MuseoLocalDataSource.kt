package com.museo.museos.data.local

import com.museo.museos.data.model.*

/**
 * Contrato de persistencia local para desacoplar el ViewModel de SQLite/Context
 * y permitir pruebas unitarias rápidas en JVM con MockK.
 */
interface MuseoLocalDataSource {
    suspend fun login(email: String, pass: String): Usuario?
    suspend fun obtenerUsuarioPorRol(rol: Rol): Usuario?
    suspend fun existeCorreo(email: String, excluirUserId: Long = -1): Boolean
    suspend fun registrarUsuario(
        nombre: String,
        email: String,
        pass: String,
        avatar: String,
        rol: Rol,
        telefono: String = "",
        pais: String = "Chile",
        ciudad: String = "Santiago",
        direccion: String = ""
    ): Usuario
    suspend fun actualizarPerfil(usuario: Usuario): Int
    suspend fun obtenerTodosLosUsuarios(): List<Usuario>

    suspend fun obtenerMuseos(userId: Long): List<Museo>
    suspend fun toggleFavorito(userId: Long, museoId: Long): Boolean
    suspend fun obtenerFavoritos(userId: Long): List<Museo>
    suspend fun actualizarMuseo(museo: Museo): Int

    suspend fun obtenerProductos(): List<Producto>
    suspend fun agregarProducto(p: Producto): Long
    suspend fun crearSolicitudYBoleta(sol: Solicitud, boleta: Boleta): Pair<Long, Long>
    suspend fun obtenerSolicitudes(userId: Long, esAdmin: Boolean): List<Solicitud>
    suspend fun obtenerBoletas(userId: Long, esAdmin: Boolean): List<Boleta>
    suspend fun actualizarEstadoSolicitud(id: Long, nuevoEstado: String): Int

    suspend fun obtenerNotificaciones(userId: Long): List<Notificacion>
    suspend fun agregarNotificacion(notif: Notificacion): Long

    suspend fun guardarHistorialQr(userId: Long, codigo: String, titulo: String, tipo: String, fecha: String)
    suspend fun obtenerHistorialQr(userId: Long): List<HistorialLecturaQr>
}
