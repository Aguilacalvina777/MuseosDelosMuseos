package com.museo.museos.data.model

data class Solicitud(
    val id: Long = 0,
    val codigoOrden: String, // ej. #2026-00123
    val userId: Long,
    val userName: String,
    val fecha: String,
    val itemsResumen: String,
    val subtotal: Double,
    val costoEnvio: Double,
    val total: Double,
    val paisDestino: String,
    val tipoEnvio: String, // "Estándar (7-14 días)" o "Express (3-5 días)"
    val estado: String, // "Pendiente", "Confirmado", "Enviado", "Entregado"
    val direccionEnvio: String = "",
    val metodoPago: String = "Tarjeta de Crédito",
    val boletaFolio: String = ""
)
