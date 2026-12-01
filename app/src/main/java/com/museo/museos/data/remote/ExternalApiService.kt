package com.museo.museos.data.remote

import com.museo.museos.data.model.ArticResponse
import com.museo.museos.data.model.ExchangeRateResponse
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * Endpoints de APIs REST externas públicas para enriquecer la experiencia cultural y comercial:
 * 1. Art Institute of Chicago API (obras de arte internacionales).
 * 2. Open Exchange Rates API (conversión de divisas en tiempo real desde USD).
 */
interface ExternalApiService {

    @GET("artworks/search")
    suspend fun buscarObrasInternacionales(
        @Query("q") query: String = "latin america",
        @Query("limit") limit: Int = 8,
        @Query("fields") fields: String = "id,title,artist_display,date_display,place_of_origin,artwork_type_title"
    ): ArticResponse

    @GET("v6/latest/USD")
    suspend fun obtenerTasasDeCambio(): ExchangeRateResponse
}
