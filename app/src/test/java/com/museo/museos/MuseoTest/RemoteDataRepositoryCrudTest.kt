package com.museo.museos.MuseoTest

import com.museo.museos.data.model.*
import com.museo.museos.data.remote.*
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.shouldBe
import io.mockk.*
import kotlinx.coroutines.test.runTest
import org.junit.Test
import java.io.IOException

class RemoteDataRepositoryCrudTest {

    private val springApi = mockk<SpringBootApiService>()
    private val articApi = mockk<ExternalApiService>()
    private val exchangeApi = mockk<ExternalApiService>()
    private val repo = RemoteDataRepository(springApi, articApi, exchangeApi)

    private val usuarioDemo = Usuario(3L, "María", "maria@email.com", "cliente123", "av3", Rol.CLIENTE, "+569", "Chile", "Santiago", "Dir 123")
    private val museoDemo = Museo(1L, "Museo Colonial", "Colombia", "Bogotá", "Desc", "Arte", 4.8, 120, "https://museo.co", 4.5, -74.0)
    private val catalogoDemo = CatalogoItem(1L, "Colección Virreinal", "Desc", "Colección", 1L, "Colombia", true)
    private val productoDemo = Producto(1L, "Curso Curaduría", "Desc", "Cursos", 49.0, 99, true, 4.9)
    private val solicitudDemo = Solicitud(1L, "#2026-1", 3L, "María", "Hoy", "1x Curso", 49.0, 0.0, 49.0, "Chile", "Digital", "Confirmado")
    private val boletaDemo = Boleta(1L, "BOL-1", "#2026-1", 3L, "María", "maria@email.com", "Dir", "Hoy", "Tarjeta", "1x Curso", 49.0, 0.0, 9.31, 49.0)
    private val notifDemo = Notificacion(1L, 0L, "Aviso", "Desc", "Exhibiciones", "Ahora", "MAPA")

    // --- APIs Externas (8 tests) ---
    @Test fun obtenerObrasExternas_retornaLista() = runTest {
        val obras = listOf(ObraExterna(1, "Obra 1", "Artista", "1900", "Chile", "Pintura"))
        coEvery { articApi.buscarObrasInternacionales(query = "latin america") } returns ArticResponse(obras)
        repo.obtenerObrasExternas() shouldBe obras
    }
    @Test fun obtenerObrasExternas_consultaPersonalizada_pasaParametro() = runTest {
        coEvery { articApi.buscarObrasInternacionales(query = "andes") } returns ArticResponse(emptyList())
        repo.obtenerObrasExternas("andes").shouldBeEmpty()
        coVerify(exactly = 1) { articApi.buscarObrasInternacionales(query = "andes") }
    }
    @Test fun obtenerObrasExternas_cuandoFallaRed_propagaIOException() = runTest {
        coEvery { articApi.buscarObrasInternacionales(query = any()) } throws IOException("Timeout")
        shouldThrow<IOException> { repo.obtenerObrasExternas() }.message shouldBe "Timeout"
    }
    @Test fun obtenerObrasExternas_cuandoErrorGenerico_propagaExcepcion() = runTest {
        coEvery { articApi.buscarObrasInternacionales(query = any()) } throws RuntimeException("HTTP 500")
        shouldThrow<RuntimeException> { repo.obtenerObrasExternas("chile") }.message shouldBe "HTTP 500"
    }
    @Test fun obtenerTasasDeCambio_retornaMapaCompleto() = runTest {
        val rates = mapOf("USD" to 1.0, "CLP" to 950.0, "EUR" to 0.92)
        coEvery { exchangeApi.obtenerTasasDeCambio() } returns ExchangeRateResponse("success", "USD", rates)
        repo.obtenerTasasDeCambio() shouldBe rates
    }
    @Test fun obtenerTasasDeCambio_cuandoMapaVacio_retornaVacio() = runTest {
        coEvery { exchangeApi.obtenerTasasDeCambio() } returns ExchangeRateResponse("success", "USD", emptyMap())
        repo.obtenerTasasDeCambio().isEmpty() shouldBe true
    }
    @Test fun obtenerTasasDeCambio_cuandoFallaRed_propagaIOException() = runTest {
        coEvery { exchangeApi.obtenerTasasDeCambio() } throws IOException("No internet")
        shouldThrow<IOException> { repo.obtenerTasasDeCambio() }
    }
    @Test fun constructorPorDefecto_noFalla() {
        val defecto = RemoteDataRepository()
        defecto.toString().isNotEmpty() shouldBe true
    }

    // --- ms-usuarios CRUD (15 tests) ---
    @Test fun loginRemoto_haceTrimYRetornaUsuario() = runTest {
        coEvery { springApi.login(LoginPayload("maria@email.com", "cliente123")) } returns usuarioDemo
        repo.loginRemoto("  maria@email.com ", " cliente123 ") shouldBe usuarioDemo
    }
    @Test fun loginRemoto_credencialesInvalidas_propagaError() = runTest {
        coEvery { springApi.login(any()) } throws RuntimeException("401 Unauthorized")
        shouldThrow<RuntimeException> { repo.loginRemoto("x@y.cl", "bad") }
    }
    @Test fun registrarRemoto_enviaPayloadCompleto() = runTest {
        coEvery { springApi.registrar(any()) } returns usuarioDemo
        val res = repo.registrarRemoto(usuarioDemo)
        res shouldBe usuarioDemo
        coVerify { springApi.registrar(match { it.email == "maria@email.com" && it.rol == "CLIENTE" }) }
    }
    @Test fun registrarRemoto_correoDuplicado_propagaError() = runTest {
        coEvery { springApi.registrar(any()) } throws IllegalStateException("409 Conflict")
        shouldThrow<IllegalStateException> { repo.registrarRemoto(usuarioDemo) }
    }
    @Test fun listarUsuariosRemotos_retornaLista() = runTest {
        coEvery { springApi.listarUsuarios() } returns listOf(usuarioDemo)
        repo.listarUsuariosRemotos() shouldBe listOf(usuarioDemo)
    }
    @Test fun listarUsuariosRemotos_listaVacia() = runTest {
        coEvery { springApi.listarUsuarios() } returns emptyList()
        repo.listarUsuariosRemotos().shouldBeEmpty()
    }
    @Test fun obtenerUsuarioRemoto_porId_retornaUsuario() = runTest {
        coEvery { springApi.obtenerUsuario(3L) } returns usuarioDemo
        repo.obtenerUsuarioRemoto(3L) shouldBe usuarioDemo
    }
    @Test fun obtenerUsuarioRemoto_noExiste_propagaError() = runTest {
        coEvery { springApi.obtenerUsuario(99L) } throws RuntimeException("404")
        shouldThrow<RuntimeException> { repo.obtenerUsuarioRemoto(99L) }
    }
    @Test fun crearUsuarioRemoto_retornaUsuarioCreado() = runTest {
        coEvery { springApi.crearUsuario(any()) } returns usuarioDemo
        repo.crearUsuarioRemoto(usuarioDemo) shouldBe usuarioDemo
    }
    @Test fun crearUsuarioRemoto_conRolAdmin_enviaRolCorrecto() = runTest {
        val admin = usuarioDemo.copy(rol = Rol.ADMINISTRADOR)
        coEvery { springApi.crearUsuario(any()) } returns admin
        repo.crearUsuarioRemoto(admin) shouldBe admin
        coVerify { springApi.crearUsuario(match { it.rol == "ADMINISTRADOR" }) }
    }
    @Test fun actualizarUsuarioRemoto_enviaIdYDatos() = runTest {
        val mod = usuarioDemo.copy(nombre = "María Editada")
        coEvery { springApi.actualizarUsuario(3L, any()) } returns mod
        repo.actualizarUsuarioRemoto(mod).nombre shouldBe "María Editada"
        coVerify { springApi.actualizarUsuario(3L, match { it.nombre == "María Editada" }) }
    }
    @Test fun actualizarUsuarioRemoto_falla_propagaExcepcion() = runTest {
        coEvery { springApi.actualizarUsuario(any(), any()) } throws IOException("Fail")
        shouldThrow<IOException> { repo.actualizarUsuarioRemoto(usuarioDemo) }
    }
    @Test fun eliminarUsuarioRemoto_invocaDelete() = runTest {
        coJustRun { springApi.eliminarUsuario(3L) }
        repo.eliminarUsuarioRemoto(3L)
        coVerify(exactly = 1) { springApi.eliminarUsuario(3L) }
    }
    @Test fun eliminarUsuarioRemoto_falla_propagaExcepcion() = runTest {
        coEvery { springApi.eliminarUsuario(3L) } throws RuntimeException("404")
        shouldThrow<RuntimeException> { repo.eliminarUsuarioRemoto(3L) }
    }
    @Test fun registrarRemoto_conRolInvestigador_enviaRol() = runTest {
        val inv = usuarioDemo.copy(rol = Rol.INVESTIGADOR)
        coEvery { springApi.registrar(any()) } returns inv
        repo.registrarRemoto(inv).rol shouldBe Rol.INVESTIGADOR
    }

    // --- ms-catalogo: Museos, Catálogo, Pedidos, Boletas, Notificaciones (22 tests) ---
    @Test fun obtenerMuseosRemotos_retornaLista() = runTest {
        coEvery { springApi.getMuseos() } returns listOf(museoDemo)
        repo.obtenerMuseosRemotos() shouldBe listOf(museoDemo)
    }
    @Test fun obtenerMuseoRemoto_porId_retornaMuseo() = runTest {
        coEvery { springApi.getMuseo(1L) } returns museoDemo
        repo.obtenerMuseoRemoto(1L) shouldBe museoDemo
    }
    @Test fun crearMuseoRemoto_retornaMuseoCreado() = runTest {
        coEvery { springApi.crearMuseo(museoDemo) } returns museoDemo
        repo.crearMuseoRemoto(museoDemo) shouldBe museoDemo
    }
    @Test fun actualizarMuseoRemoto_retornaMuseoActualizado() = runTest {
        val editado = museoDemo.copy(nombre = "Nuevo Nombre")
        coEvery { springApi.actualizarMuseo(1L, editado) } returns editado
        repo.actualizarMuseoRemoto(editado).nombre shouldBe "Nuevo Nombre"
    }
    @Test fun eliminarMuseoRemoto_invocaEndpoint() = runTest {
        coJustRun { springApi.eliminarMuseo(1L) }
        repo.eliminarMuseoRemoto(1L)
        coVerify(exactly = 1) { springApi.eliminarMuseo(1L) }
    }
    @Test fun obtenerMuseosRemotos_errorRed_propagaIOException() = runTest {
        coEvery { springApi.getMuseos() } throws IOException("Down")
        shouldThrow<IOException> { repo.obtenerMuseosRemotos() }
    }
    @Test fun obtenerCatalogoRemoto_retornaLista() = runTest {
        coEvery { springApi.getCatalogo() } returns listOf(catalogoDemo)
        repo.obtenerCatalogoRemoto() shouldBe listOf(catalogoDemo)
    }
    @Test fun obtenerCatalogoItemRemoto_retornaItem() = runTest {
        coEvery { springApi.getCatalogoItem(1L) } returns catalogoDemo
        repo.obtenerCatalogoItemRemoto(1L) shouldBe catalogoDemo
    }
    @Test fun crearCatalogoItemRemoto_retornaCreado() = runTest {
        coEvery { springApi.crearCatalogoItem(catalogoDemo) } returns catalogoDemo
        repo.crearCatalogoItemRemoto(catalogoDemo) shouldBe catalogoDemo
    }
    @Test fun actualizarCatalogoItemRemoto_retornaActualizado() = runTest {
        val mod = catalogoDemo.copy(titulo = "Editado")
        coEvery { springApi.actualizarCatalogoItem(1L, mod) } returns mod
        repo.actualizarCatalogoItemRemoto(mod).titulo shouldBe "Editado"
    }
    @Test fun eliminarCatalogoItemRemoto_invocaEndpoint() = runTest {
        coJustRun { springApi.eliminarCatalogoItem(1L) }
        repo.eliminarCatalogoItemRemoto(1L)
        coVerify(exactly = 1) { springApi.eliminarCatalogoItem(1L) }
    }
    @Test fun crearPedidoConBoletaRemoto_retornaRespuesta() = runTest {
        val payload = CrearPedidoPayload(3L, "María", "maria@email.com", "Dir", "Chile", "Digital", "Tarjeta", "1x Curso", 49.0, 0.0)
        val resp = PedidoBoletaApiResponse(solicitudDemo, boletaDemo)
        coEvery { springApi.crearPedidoConBoleta(payload) } returns resp
        repo.crearPedidoConBoletaRemoto(payload) shouldBe resp
    }
    @Test fun obtenerBoletasRemotas_sinFiltro_enviaNull() = runTest {
        coEvery { springApi.getBoletas(null) } returns listOf(boletaDemo)
        repo.obtenerBoletasRemotas(null) shouldBe listOf(boletaDemo)
        coVerify { springApi.getBoletas(null) }
    }
    @Test fun obtenerBoletasRemotas_conUserId_enviaFiltro() = runTest {
        coEvery { springApi.getBoletas(3L) } returns listOf(boletaDemo)
        repo.obtenerBoletasRemotas(3L) shouldBe listOf(boletaDemo)
        coVerify { springApi.getBoletas(3L) }
    }
    @Test fun obtenerPedidosRemotos_comoAdmin_llamaGetTodosPedidos() = runTest {
        coEvery { springApi.getTodosPedidos() } returns listOf(solicitudDemo)
        repo.obtenerPedidosRemotos(1L, esAdmin = true) shouldBe listOf(solicitudDemo)
        coVerify(exactly = 1) { springApi.getTodosPedidos() }
    }
    @Test fun obtenerPedidosRemotos_comoCliente_llamaGetPedidosUsuario() = runTest {
        coEvery { springApi.getPedidosUsuario(3L) } returns listOf(solicitudDemo)
        repo.obtenerPedidosRemotos(3L, esAdmin = false) shouldBe listOf(solicitudDemo)
        coVerify(exactly = 1) { springApi.getPedidosUsuario(3L) }
    }
    @Test fun actualizarEstadoPedidoRemoto_enviaEstadoPayload() = runTest {
        val enviada = solicitudDemo.copy(estado = "Enviado")
        coEvery { springApi.actualizarEstadoPedido(1L, EstadoPayload("Enviado")) } returns enviada
        repo.actualizarEstadoPedidoRemoto(1L, "Enviado").estado shouldBe "Enviado"
    }
    @Test fun obtenerNotificacionesRemotas_retornaLista() = runTest {
        coEvery { springApi.getNotificaciones(3L) } returns listOf(notifDemo)
        repo.obtenerNotificacionesRemotas(3L) shouldBe listOf(notifDemo)
    }
    @Test fun crearNotificacionRemota_retornaCreada() = runTest {
        coEvery { springApi.crearNotificacion(notifDemo) } returns notifDemo
        repo.crearNotificacionRemota(notifDemo) shouldBe notifDemo
    }
    @Test fun eliminarNotificacionRemota_invocaDelete() = runTest {
        coJustRun { springApi.eliminarNotificacion(1L) }
        repo.eliminarNotificacionRemota(1L)
        coVerify(exactly = 1) { springApi.eliminarNotificacion(1L) }
    }
    @Test fun obtenerCatalogoRemoto_fallaRed_propagaIOException() = runTest {
        coEvery { springApi.getCatalogo() } throws IOException("Gateway 503")
        shouldThrow<IOException> { repo.obtenerCatalogoRemoto() }
    }
    @Test fun crearPedidoConBoletaRemoto_fallaRed_propagaIOException() = runTest {
        val payload = CrearPedidoPayload(3L, "M", "m@e.cl", "D", "Chile", "Digital", "Tarjeta", "I", 10.0, 0.0)
        coEvery { springApi.crearPedidoConBoleta(payload) } throws IOException("Timeout")
        shouldThrow<IOException> { repo.crearPedidoConBoletaRemoto(payload) }
    }

    // --- ms-productos CRUD (10 tests) ---
    @Test fun obtenerProductosRemotos_retornaLista() = runTest {
        coEvery { springApi.getProductos() } returns listOf(productoDemo)
        repo.obtenerProductosRemotos() shouldBe listOf(productoDemo)
    }
    @Test fun obtenerProductosRemotos_vacia() = runTest {
        coEvery { springApi.getProductos() } returns emptyList()
        repo.obtenerProductosRemotos().shouldBeEmpty()
    }
    @Test fun obtenerProductoRemoto_porId_retornaProducto() = runTest {
        coEvery { springApi.getProducto(1L) } returns productoDemo
        repo.obtenerProductoRemoto(1L) shouldBe productoDemo
    }
    @Test fun obtenerProductoRemoto_noExiste_propagaError() = runTest {
        coEvery { springApi.getProducto(999L) } throws RuntimeException("404")
        shouldThrow<RuntimeException> { repo.obtenerProductoRemoto(999L) }
    }
    @Test fun crearProductoRemoto_retornaProductoCreado() = runTest {
        coEvery { springApi.crearProducto(productoDemo) } returns productoDemo
        repo.crearProductoRemoto(productoDemo) shouldBe productoDemo
    }
    @Test fun actualizarProductoRemoto_retornaActualizado() = runTest {
        val editado = productoDemo.copy(precioUsd = 59.0)
        coEvery { springApi.actualizarProducto(1L, editado) } returns editado
        repo.actualizarProductoRemoto(editado).precioUsd shouldBe 59.0
    }
    @Test fun eliminarProductoRemoto_invocaEndpoint() = runTest {
        coJustRun { springApi.eliminarProducto(1L) }
        repo.eliminarProductoRemoto(1L)
        coVerify(exactly = 1) { springApi.eliminarProducto(1L) }
    }
    @Test fun obtenerProductosRemotos_fallaRed_propagaIOException() = runTest {
        coEvery { springApi.getProductos() } throws IOException("Connection refused")
        shouldThrow<IOException> { repo.obtenerProductosRemotos() }
    }
    @Test fun crearProductoRemoto_fallaRed_propagaIOException() = runTest {
        coEvery { springApi.crearProducto(any()) } throws IOException("Error")
        shouldThrow<IOException> { repo.crearProductoRemoto(productoDemo) }
    }
    @Test fun actualizarProductoRemoto_fallaRed_propagaIOException() = runTest {
        coEvery { springApi.actualizarProducto(any(), any()) } throws IOException("Error")
        shouldThrow<IOException> { repo.actualizarProductoRemoto(productoDemo) }
    }
}
