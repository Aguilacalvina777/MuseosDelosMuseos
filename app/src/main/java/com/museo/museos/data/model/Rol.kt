package com.museo.museos.data.model

/**
 * Roles de usuario según especificación del caso de estudio:
 * 1. ADMINISTRADOR: gestión de productos, solicitudes, boletas, contenidos y notificaciones.
 * 2. INVESTIGADOR: registro y revisión de fichas museológicas, cámara y QR.
 * 3. CLIENTE: exploración, favoritos, carrito, solicitudes, boletas, envíos y consultas.
 */
enum class Rol(val titulo: String, val descripcion: String) {
    ADMINISTRADOR("Administrador", "Gestión completa del sistema y contenidos"),
    INVESTIGADOR("Investigador", "Acceso a contenidos, museos y proyectos"),
    CLIENTE("Cliente", "Explora, aprende, guarda favoritos y compra")
}
