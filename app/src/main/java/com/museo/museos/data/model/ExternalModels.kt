package com.museo.museos.data.model

import com.google.gson.annotations.SerializedName

/**
 * Respuesta de la API externa del Art Institute of Chicago (https://api.artic.edu/api/v1/).
 */
data class ArticResponse(
    @SerializedName("data") val data: List<ObraExterna> = emptyList()
)

data class ObraExterna(
    @SerializedName("id") val id: Int,
    @SerializedName("title") val title: String,
    @SerializedName("artist_display") val artistDisplay: String? = "Artista desconocido",
    @SerializedName("date_display") val dateDisplay: String? = "S/F",
    @SerializedName("place_of_origin") val placeOfOrigin: String? = "Internacional",
    @SerializedName("artwork_type_title") val artworkType: String? = "Obra de arte"
)

/**
 * Respuesta de la API externa de tasas de cambio (https://open.er-api.com/v6/latest/USD).
 */
data class ExchangeRateResponse(
    @SerializedName("result") val result: String = "",
    @SerializedName("base_code") val baseCode: String = "USD",
    @SerializedName("rates") val rates: Map<String, Double> = emptyMap()
)
