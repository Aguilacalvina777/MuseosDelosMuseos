package com.museo.museos.data.model

/**
 * Modelo atómico para validación reactiva de formularios (basado en 102 Fuente Ejemplo Formularios).
 */
data class CampoFormulario(
    val valor: String = "",
    val error: String? = null
) {
    val esValido: Boolean get() = error == null
}
