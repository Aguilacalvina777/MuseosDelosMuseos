package com.museo.museos.data.remote

import com.museo.museos.data.model.*

/**
 * Repositorio remoto inyectable conectado al API Gateway de Spring Boot
 * y a las APIs externas (Art Institute of Chicago + Open Exchange Rates).
 */
class RemoteDataRepository(
    private val springApi: SpringBootApiService = RetrofitInstance.springBootApi,
    private val articApi: ExternalApiService = RetrofitInstance.articApi,
    private val exchangeApi: ExternalApiService = RetrofitInstance.exchangeApi
) {

    // ==========================================
    // APIs EXTERNAS
    // ==========================================

    suspend fun obtenerObrasExternas(consulta: String = "latin america"): List<ObraExterna> {
        return articApi.buscarObrasInternacionales(query = consulta).data
    }

    suspend fun obtenerTasasDeCambio(): Map<String, Double> {
        return exchangeApi.obtenerTasasDeCambio().rates
    }

    // ==========================================
    // MICROSERVICIO 1: ms-usuarios (vía API Gateway)
    // ==========================================

    suspend fun loginRemoto(email: String, password: String): Usuario {
        return springApi.login(LoginPayload(email.trim(), password.trim()))
    }

    suspend fun registrarRemoto(usuario: Usuario): Usuario {
        return springApi.registrar(
            RegistroPayload(
                nombre = usuario.nombre,
                email = usuario.email,
                password = usuario.password,
                avatarUri = usuario.avatarUri,
                rol = usuario.rol.name,
                telefono = usuario.telefono,
                pais = usuario.pais,
                ciudad = usuario.ciudad,
                direccion = usuario.direccion
            )
        )
    }

    suspend fun listarUsuariosRemotos(): List<Usuario> = springApi.listarUsuarios()

    suspend fun obtenerUsuarioRemoto(id: Long): Usuario = springApi.obtenerUsuario(id)

    suspend fun crearUsuarioRemoto(usuario: Usuario): Usuario {
        return springApi.crearUsuario(
            RegistroPayload(
                nombre = usuario.nombre,
                email = usuario.email,
                password = usuario.password,
                avatarUri = usuario.avatarUri,
                rol = usuario.rol.name,
                telefono = usuario.telefono,
                pais = usuario.pais,
                ciudad = usuario.ciudad,
                direccion = usuario.direccion
            )
        )
    }

    suspend fun actualizarUsuarioRemoto(usuario: Usuario): Usuario {
        return springApi.actualizarUsuario(
            id = usuario.id,
            body = ActualizarUsuarioPayload(
                nombre = usuario.nombre,
                email = usuario.email,
                password = usuario.password,
                avatarUri = usuario.avatarUri,
                rol = usuario.rol.name,
                telefono = usuario.telefono,
                pais = usuario.pais,
                ciudad = usuario.ciudad,
                direccion = usuario.direccion
            )
        )
    }

    suspend fun eliminarUsuarioRemoto(id: Long) {
        springApi.eliminarUsuario(id)
    }

    // ==========================================
    // MICROSERVICIO 2: ms-catalogo (Museos, Catálogo, Pedidos, Boletas, Notificaciones)
    // ==========================================

    suspend fun obtenerMuseosRemotos(): List<Museo> = springApi.getMuseos()

    suspend fun obtenerMuseoRemoto(id: Long): Museo = springApi.getMuseo(id)

    suspend fun crearMuseoRemoto(museo: Museo): Museo = springApi.crearMuseo(museo)

    suspend fun actualizarMuseoRemoto(museo: Museo): Museo = springApi.actualizarMuseo(museo.id, museo)

    suspend fun eliminarMuseoRemoto(id: Long) = springApi.eliminarMuseo(id)

    suspend fun obtenerCatalogoRemoto(): List<CatalogoItem> = springApi.getCatalogo()

    suspend fun obtenerCatalogoItemRemoto(id: Long): CatalogoItem = springApi.getCatalogoItem(id)

    suspend fun crearCatalogoItemRemoto(item: CatalogoItem): CatalogoItem = springApi.crearCatalogoItem(item)

    suspend fun actualizarCatalogoItemRemoto(item: CatalogoItem): CatalogoItem =
        springApi.actualizarCatalogoItem(item.id, item)

    suspend fun eliminarCatalogoItemRemoto(id: Long) = springApi.eliminarCatalogoItem(id)

    suspend fun crearPedidoConBoletaRemoto(payload: CrearPedidoPayload): PedidoBoletaApiResponse {
        return springApi.crearPedidoConBoleta(payload)
    }

    suspend fun obtenerBoletasRemotas(userId: Long? = null): List<Boleta> {
        return springApi.getBoletas(userId)
    }

    suspend fun obtenerPedidosRemotos(userId: Long, esAdmin: Boolean): List<Solicitud> {
        return if (esAdmin) springApi.getTodosPedidos() else springApi.getPedidosUsuario(userId)
    }

    suspend fun actualizarEstadoPedidoRemoto(id: Long, nuevoEstado: String): Solicitud {
        return springApi.actualizarEstadoPedido(id, EstadoPayload(nuevoEstado))
    }

    suspend fun obtenerNotificacionesRemotas(userId: Long): List<Notificacion> {
        return springApi.getNotificaciones(userId)
    }

    suspend fun crearNotificacionRemota(notif: Notificacion): Notificacion {
        return springApi.crearNotificacion(notif)
    }

    suspend fun eliminarNotificacionRemota(id: Long) {
        springApi.eliminarNotificacion(id)
    }

    // ==========================================
    // MICROSERVICIO 3: ms-productos
    // ==========================================

    suspend fun obtenerProductosRemotos(): List<Producto> = springApi.getProductos()

    suspend fun obtenerProductoRemoto(id: Long): Producto = springApi.getProducto(id)

    suspend fun crearProductoRemoto(producto: Producto): Producto = springApi.crearProducto(producto)

    suspend fun actualizarProductoRemoto(producto: Producto): Producto =
        springApi.actualizarProducto(producto.id, producto)

    suspend fun eliminarProductoRemoto(id: Long) = springApi.eliminarProducto(id)
}
