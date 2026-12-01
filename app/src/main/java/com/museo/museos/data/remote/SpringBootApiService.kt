package com.museo.museos.data.remote

import com.museo.museos.data.model.*
import retrofit2.http.*

/**
 * DTOs para comunicación REST con el API Gateway de Spring Cloud (puerto 8080).
 */
data class LoginPayload(val email: String, val password: String)

data class RegistroPayload(
    val nombre: String,
    val email: String,
    val password: String,
    val avatarUri: String = "",
    val rol: String = "CLIENTE",
    val telefono: String = "",
    val pais: String = "Chile",
    val ciudad: String = "Santiago",
    val direccion: String = ""
)

data class ActualizarUsuarioPayload(
    val nombre: String,
    val email: String,
    val password: String,
    val avatarUri: String,
    val rol: String = "CLIENTE",
    val telefono: String,
    val pais: String,
    val ciudad: String,
    val direccion: String
)

data class CrearPedidoPayload(
    val userId: Long,
    val userName: String,
    val userEmail: String,
    val direccionEnvio: String,
    val paisDestino: String,
    val tipoEnvio: String,
    val metodoPago: String,
    val itemsResumen: String,
    val subtotal: Double,
    val costoEnvio: Double
)

data class PedidoBoletaApiResponse(
    val solicitud: Solicitud,
    val boleta: Boleta
)

data class EstadoPayload(val estado: String)

/**
 * Contrato Retrofit conectado al API Gateway (http://localhost:8080/api/)
 * que enruta hacia ms-usuarios, ms-catalogo y ms-productos vía Eureka.
 */
interface SpringBootApiService {

    // ---- ms-usuarios ----
    @POST("auth/login")
    suspend fun login(@Body body: LoginPayload): Usuario

    @POST("auth/register")
    suspend fun registrar(@Body body: RegistroPayload): Usuario

    @GET("usuarios")
    suspend fun listarUsuarios(): List<Usuario>

    @GET("usuarios/{id}")
    suspend fun obtenerUsuario(@Path("id") id: Long): Usuario

    @POST("usuarios")
    suspend fun crearUsuario(@Body body: RegistroPayload): Usuario

    @PUT("usuarios/{id}")
    suspend fun actualizarUsuario(
        @Path("id") id: Long,
        @Body body: ActualizarUsuarioPayload
    ): Usuario

    @DELETE("usuarios/{id}")
    suspend fun eliminarUsuario(@Path("id") id: Long)

    // ---- ms-catalogo (Museos, Catálogo General, Pedidos, Boletas, Notificaciones) ----
    @GET("museos")
    suspend fun getMuseos(): List<Museo>

    @GET("museos/{id}")
    suspend fun getMuseo(@Path("id") id: Long): Museo

    @POST("museos")
    suspend fun crearMuseo(@Body museo: Museo): Museo

    @PUT("museos/{id}")
    suspend fun actualizarMuseo(@Path("id") id: Long, @Body museo: Museo): Museo

    @DELETE("museos/{id}")
    suspend fun eliminarMuseo(@Path("id") id: Long)

    @GET("catalogo")
    suspend fun getCatalogo(): List<CatalogoItem>

    @GET("catalogo/{id}")
    suspend fun getCatalogoItem(@Path("id") id: Long): CatalogoItem

    @POST("catalogo")
    suspend fun crearCatalogoItem(@Body item: CatalogoItem): CatalogoItem

    @PUT("catalogo/{id}")
    suspend fun actualizarCatalogoItem(@Path("id") id: Long, @Body item: CatalogoItem): CatalogoItem

    @DELETE("catalogo/{id}")
    suspend fun eliminarCatalogoItem(@Path("id") id: Long)

    @GET("pedidos")
    suspend fun getTodosPedidos(): List<Solicitud>

    @GET("pedidos/usuario/{userId}")
    suspend fun getPedidosUsuario(@Path("userId") userId: Long): List<Solicitud>

    @POST("pedidos")
    suspend fun crearPedidoConBoleta(@Body body: CrearPedidoPayload): PedidoBoletaApiResponse

    @PUT("pedidos/{id}/estado")
    suspend fun actualizarEstadoPedido(@Path("id") id: Long, @Body body: EstadoPayload): Solicitud

    @GET("boletas")
    suspend fun getBoletas(@Query("userId") userId: Long? = null): List<Boleta>

    @GET("notificaciones")
    suspend fun getNotificaciones(@Query("userId") userId: Long): List<Notificacion>

    @POST("notificaciones")
    suspend fun crearNotificacion(@Body notif: Notificacion): Notificacion

    @DELETE("notificaciones/{id}")
    suspend fun eliminarNotificacion(@Path("id") id: Long)

    // ---- ms-productos ----
    @GET("productos")
    suspend fun getProductos(): List<Producto>

    @GET("productos/{id}")
    suspend fun getProducto(@Path("id") id: Long): Producto

    @POST("productos")
    suspend fun crearProducto(@Body producto: Producto): Producto

    @PUT("productos/{id}")
    suspend fun actualizarProducto(@Path("id") id: Long, @Body producto: Producto): Producto

    @DELETE("productos/{id}")
    suspend fun eliminarProducto(@Path("id") id: Long)
}
