package com.museo.museos.data.remote

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Cliente singleton de Retrofit para:
 * - Microservicios propios en Spring Boot (local vía adb reverse tcp:8080 tcp:8080 o 10.0.2.2 en emulador)
 * - APIs externas públicas (Art Institute of Chicago y Open Exchange Rates)
 */
object RetrofitInstance {

    // Con adb reverse tcp:8080 tcp:8080 funciona tanto en teléfono físico como en emulador.
    // Si usas emulador sin adb reverse, puedes cambiar a "http://10.0.2.2:8080/api/"
    const val SPRING_BOOT_BASE_URL = "http://localhost:8080/api/"
    private const val ARTIC_BASE_URL = "https://api.artic.edu/api/v1/"
    private const val EXCHANGE_BASE_URL = "https://open.er-api.com/"

    private val shortTimeoutClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(3, TimeUnit.SECONDS)
            .readTimeout(5, TimeUnit.SECONDS)
            .build()
    }

    private val externalClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(8, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .build()
    }

    val springBootApi: SpringBootApiService by lazy {
        Retrofit.Builder()
            .baseUrl(SPRING_BOOT_BASE_URL)
            .client(shortTimeoutClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(SpringBootApiService::class.java)
    }

    val articApi: ExternalApiService by lazy {
        Retrofit.Builder()
            .baseUrl(ARTIC_BASE_URL)
            .client(externalClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ExternalApiService::class.java)
    }

    val exchangeApi: ExternalApiService by lazy {
        Retrofit.Builder()
            .baseUrl(EXCHANGE_BASE_URL)
            .client(externalClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ExternalApiService::class.java)
    }
}
