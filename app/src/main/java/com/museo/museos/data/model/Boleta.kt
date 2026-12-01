package com.museo.museos.data.model

/**
 * Boleta electrónica emitida tras la aprobación de un pago.
 */
data class Boleta(
    val id: Long = 0,
    val folio: String, // ej. BOL-2026-000123
    val codigoOrden: String, // ej. #2026-00123
    val userId: Long,
    val userName: String,
    val userEmail: String,
    val direccionEnvio: String,
    val fechaHora: String,
    val metodoPago: String,
    val itemsResumen: String,
    val subtotal: Double,
    val costoEnvio: Double,
    val impuestoIva: Double,
    val total: Double,
    val estadoPago: String = "Pago Aprobado"
)
