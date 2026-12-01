package com.museo.museos.ui.navigation

enum class Screen(val titulo: String, val mostrarBottomBar: Boolean = false) {
    BIENVENIDA("Bienvenida", false),
    REGISTRO("Crear tu cuenta", false),
    LOGIN("Iniciar sesión", false),
    DASHBOARD("Principal", true),
    MAPA("Mapa de Museos Virtuales", true),
    DETALLE_MUSEO("Detalle del Museo", false),
    ESCANER_QR("Escanear código QR", false),
    RESULTADO_QR("Resultado del QR", false),
    CATALOGO("Catálogo", true),
    DETALLE_PRODUCTO("Detalle del Producto", false),
    FAVORITOS("Mis favoritos", true),
    CARRITO_ENVIO("Mi carrito", false),
    HISTORIAL_SOLICITUDES("Mis solicitudes", true),
    NOTIFICACIONES("Notificaciones", true),
    PERFIL("Mi perfil", true)
}
