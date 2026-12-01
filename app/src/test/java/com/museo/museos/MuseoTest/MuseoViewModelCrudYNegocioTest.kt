package com.museo.museos.MuseoTest

import com.museo.museos.data.local.MuseoLocalDataSource
import com.museo.museos.data.model.*
import com.museo.museos.data.remote.CrearPedidoPayload
import com.museo.museos.data.remote.PedidoBoletaApiResponse
import com.museo.museos.data.remote.RemoteDataRepository
import com.museo.museos.ui.navigation.Screen
import com.museo.museos.viewmodel.MuseoViewModel
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.mockk.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Before
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class MuseoViewModelCrudYNegocioTest {

    private val localRepo = mockk<MuseoLocalDataSource>(relaxed = true)
    private val remoteRepo = mockk<RemoteDataRepository>(relaxed = true)

    private val clienteUser = Usuario(3L, "María", "maria@email.com", "cliente123", "av3", Rol.CLIENTE, "+569", "Chile", "Santiago", "Av. Providencia 1234")
    private val museoDemo = Museo(1L, "Museo Colonial", "Colombia", "Bogotá", "Desc", "Arte", 4.8, 100, "url", 4.5, -74.0)
    private val catalogoDemo = CatalogoItem(1L, "Colección Virreinal", "Desc", "Colección", 1L, "Colombia", true)
    private val cursoDemo = Producto(1L, "Curso Curaduría", "Desc", "Cursos", 49.0, 99, true, 4.9)
    private val libroDemo = Producto(2L, "Libro Arte", "Desc", "Libros", 35.0, 20, false, 4.8)

    @Before fun setUp() {
        Dispatchers.setMain(StandardTestDispatcher())
    }

    @After fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun crearVm() = MuseoViewModel(localRepo, remoteRepo, autoCargar = false)

    // --- APIs Externas & Monedas (12 tests) ---
    @Test fun cargarObrasExternas_muestraCargandoYLuegoDatos() = runTest {
        val obras = listOf(ObraExterna(1, "Retrato", "Anónimo", "1780", "Perú", "Pintura"))
        coEvery { remoteRepo.obtenerObrasExternas("latin america") } coAnswers {
            delay(500)
            obras
        }
        val vm = crearVm()
        vm.cargarObrasExternas()
        runCurrent()
        vm.cargandoObrasExternas.value shouldBe true
        advanceUntilIdle()
        vm.cargandoObrasExternas.value shouldBe false
        vm.obrasExternas.value shouldBe obras
    }
    @Test fun cargarObrasExternas_errorRed_guardaMensajeError() = runTest {
        coEvery { remoteRepo.obtenerObrasExternas(any()) } throws IOException("Timeout")
        val vm = crearVm()
        vm.cargarObrasExternas("peru")
        advanceUntilIdle()
        vm.errorObrasExternas.value!! shouldContain "Timeout"
    }
    @Test fun cargarTasasDeCambio_actualizaMapa() = runTest {
        coEvery { remoteRepo.obtenerTasasDeCambio() } returns mapOf("USD" to 1.0, "CLP" to 960.0)
        val vm = crearVm()
        vm.cargarTasasDeCambio()
        advanceUntilIdle()
        vm.tasasCambio.value["CLP"] shouldBe 960.0
    }
    @Test fun cargarTasasDeCambio_mapaVacio_mantieneRespaldo() = runTest {
        coEvery { remoteRepo.obtenerTasasDeCambio() } returns emptyMap()
        val vm = crearVm()
        vm.cargarTasasDeCambio()
        advanceUntilIdle()
        vm.tasasCambio.value["CLP"] shouldBe 950.0
    }
    @Test fun cargarTasasDeCambio_errorRed_noLanzaExcepcion() = runTest {
        coEvery { remoteRepo.obtenerTasasDeCambio() } throws IOException("Offline")
        val vm = crearVm()
        vm.cargarTasasDeCambio()
        advanceUntilIdle()
        vm.tasasCambio.value["USD"] shouldBe 1.0
    }
    @Test fun formatearPrecio_usd() {
        val vm = crearVm()
        vm.setMonedaSeleccionada("USD")
        vm.formatearPrecio(10.0) shouldBe "USD 10.00"
    }
    @Test fun formatearPrecio_clp_redondeaSinDecimales() {
        val vm = crearVm()
        vm.setMonedaSeleccionada("CLP")
        vm.formatearPrecio(10.0) shouldBe "CLP 9500"
    }
    @Test fun formatearPrecio_cop_redondeaSinDecimales() {
        val vm = crearVm()
        vm.setMonedaSeleccionada("COP")
        vm.formatearPrecio(2.0) shouldBe "COP 8200"
    }
    @Test fun formatearPrecio_ars_redondeaSinDecimales() {
        val vm = crearVm()
        vm.setMonedaSeleccionada("ARS")
        vm.formatearPrecio(1.0) shouldBe "ARS 980"
    }
    @Test fun formatearPrecio_eur_dosDecimales() {
        val vm = crearVm()
        vm.setMonedaSeleccionada("EUR")
        vm.formatearPrecio(10.0) shouldBe "EUR 9.20"
    }
    @Test fun formatearPrecio_penYmxn() {
        val vm = crearVm()
        vm.setMonedaSeleccionada("PEN")
        vm.formatearPrecio(10.0) shouldBe "PEN 37.50"
        vm.setMonedaSeleccionada("MXN")
        vm.formatearPrecio(10.0) shouldBe "MXN 195.00"
    }
    @Test fun formatearPrecio_monedaDesconocida_usaFactorUno() {
        val vm = crearVm()
        vm.setMonedaSeleccionada("XYZ")
        vm.formatearPrecio(10.0) shouldBe "XYZ 10.00"
    }

    // --- CRUD Museos & Catálogo General (16 tests) ---
    @Test fun seleccionarMuseo_navegaADetalleMuseo() {
        val vm = crearVm()
        vm.seleccionarMuseo(museoDemo)
        vm.museoSeleccionado.value shouldBe museoDemo
        vm.currentScreen.value shouldBe Screen.DETALLE_MUSEO
    }
    @Test fun setFiltroPaisMapa_actualizaEstado() {
        val vm = crearVm()
        vm.setFiltroPaisMapa("Perú")
        vm.filtroPaisMapa.value shouldBe "Perú"
    }
    @Test fun toggleFavorito_actualizaSeleccionadoYRecarga() = runTest {
        coEvery { remoteRepo.loginRemoto(any(), any()) } returns clienteUser
        val vm = crearVm()
        vm.loginRapido(Rol.CLIENTE)
        advanceUntilIdle()
        vm.seleccionarMuseo(museoDemo)
        vm.toggleFavorito(museoDemo)
        advanceUntilIdle()
        coVerify(exactly = 1) { localRepo.toggleFavorito(3L, 1L) }
    }
    @Test fun crearMuseo_exitoso_agregaALista() = runTest {
        coEvery { remoteRepo.crearMuseoRemoto(museoDemo) } returns museoDemo
        val vm = crearVm()
        var ok = false
        vm.crearMuseo(museoDemo) { b, _ -> ok = b }
        advanceUntilIdle()
        ok shouldBe true
        vm.museos.value shouldBe listOf(museoDemo)
    }
    @Test fun crearMuseo_error_retornaFalse() = runTest {
        coEvery { remoteRepo.crearMuseoRemoto(any()) } throws IOException("Error")
        val vm = crearVm()
        var ok = true
        vm.crearMuseo(museoDemo) { b, _ -> ok = b }
        advanceUntilIdle()
        ok shouldBe false
    }
    @Test fun guardarEdicionMuseo_remotoExitoso_actualizaLista() = runTest {
        coEvery { remoteRepo.crearMuseoRemoto(museoDemo) } returns museoDemo
        val editado = museoDemo.copy(nombre = "Museo Editado")
        coEvery { remoteRepo.actualizarMuseoRemoto(editado) } returns editado

        val vm = crearVm()
        vm.crearMuseo(museoDemo)
        advanceUntilIdle()
        vm.guardarEdicionMuseo(editado)
        advanceUntilIdle()

        vm.museoSeleccionado.value!!.nombre shouldBe "Museo Editado"
        vm.museos.value.first().nombre shouldBe "Museo Editado"
    }
    @Test fun guardarEdicionMuseo_offline_usaRepositorioLocal() = runTest {
        coEvery { remoteRepo.actualizarMuseoRemoto(any()) } throws IOException("Offline")
        val vm = crearVm()
        vm.guardarEdicionMuseo(museoDemo)
        advanceUntilIdle()
        coVerify(exactly = 1) { localRepo.actualizarMuseo(museoDemo) }
    }
    @Test fun eliminarMuseo_exitoso_limpiaListaYSeleccion() = runTest {
        coEvery { remoteRepo.crearMuseoRemoto(museoDemo) } returns museoDemo
        coJustRun { remoteRepo.eliminarMuseoRemoto(1L) }

        val vm = crearVm()
        vm.crearMuseo(museoDemo)
        advanceUntilIdle()
        vm.seleccionarMuseo(museoDemo)

        var ok = false
        vm.eliminarMuseo(1L) { b, _ -> ok = b }
        advanceUntilIdle()

        ok shouldBe true
        vm.museos.value.shouldBeEmpty()
        vm.museoSeleccionado.value.shouldBeNull()
    }
    @Test fun eliminarMuseo_error_retornaFalse() = runTest {
        coEvery { remoteRepo.eliminarMuseoRemoto(1L) } throws RuntimeException("404")
        val vm = crearVm()
        var ok = true
        vm.eliminarMuseo(1L) { b, _ -> ok = b }
        advanceUntilIdle()
        ok shouldBe false
    }
    @Test fun cargarCatalogoGeneral_actualizaLista() = runTest {
        coEvery { remoteRepo.obtenerCatalogoRemoto() } returns listOf(catalogoDemo)
        val vm = crearVm()
        vm.cargarCatalogoGeneral()
        advanceUntilIdle()
        vm.catalogoGeneral.value shouldBe listOf(catalogoDemo)
    }
    @Test fun crearCatalogoItem_exitoso_agregaItem() = runTest {
        coEvery { remoteRepo.crearCatalogoItemRemoto(catalogoDemo) } returns catalogoDemo
        val vm = crearVm()
        var ok = false
        vm.crearCatalogoItem(catalogoDemo) { b, _ -> ok = b }
        advanceUntilIdle()
        ok shouldBe true
        vm.catalogoGeneral.value shouldBe listOf(catalogoDemo)
    }
    @Test fun crearCatalogoItem_error_retornaFalse() = runTest {
        coEvery { remoteRepo.crearCatalogoItemRemoto(any()) } throws IOException("Fail")
        val vm = crearVm()
        var ok = true
        vm.crearCatalogoItem(catalogoDemo) { b, _ -> ok = b }
        advanceUntilIdle()
        ok shouldBe false
    }
    @Test fun actualizarCatalogoItem_exitoso_actualizaLista() = runTest {
        coEvery { remoteRepo.crearCatalogoItemRemoto(catalogoDemo) } returns catalogoDemo
        val mod = catalogoDemo.copy(titulo = "Actualizado")
        coEvery { remoteRepo.actualizarCatalogoItemRemoto(mod) } returns mod

        val vm = crearVm()
        vm.crearCatalogoItem(catalogoDemo)
        advanceUntilIdle()
        var ok = false
        vm.actualizarCatalogoItem(mod) { b, _ -> ok = b }
        advanceUntilIdle()

        ok shouldBe true
        vm.catalogoGeneral.value.first().titulo shouldBe "Actualizado"
    }
    @Test fun actualizarCatalogoItem_error_retornaFalse() = runTest {
        coEvery { remoteRepo.actualizarCatalogoItemRemoto(any()) } throws IOException("Error")
        val vm = crearVm()
        var ok = true
        vm.actualizarCatalogoItem(catalogoDemo) { b, _ -> ok = b }
        advanceUntilIdle()
        ok shouldBe false
    }
    @Test fun eliminarCatalogoItem_exitoso_remueveItem() = runTest {
        coEvery { remoteRepo.crearCatalogoItemRemoto(catalogoDemo) } returns catalogoDemo
        coJustRun { remoteRepo.eliminarCatalogoItemRemoto(1L) }
        val vm = crearVm()
        vm.crearCatalogoItem(catalogoDemo)
        advanceUntilIdle()

        var ok = false
        vm.eliminarCatalogoItem(1L) { b, _ -> ok = b }
        advanceUntilIdle()
        ok shouldBe true
        vm.catalogoGeneral.value.shouldBeEmpty()
    }
    @Test fun eliminarCatalogoItem_error_retornaFalse() = runTest {
        coEvery { remoteRepo.eliminarCatalogoItemRemoto(1L) } throws IOException("Error")
        val vm = crearVm()
        var ok = true
        vm.eliminarCatalogoItem(1L) { b, _ -> ok = b }
        advanceUntilIdle()
        ok shouldBe false
    }

    // --- CRUD Productos & Filtros Catálogo (10 tests) ---
    @Test fun filtrosCatalogo_actualizanEstados() {
        val vm = crearVm()
        vm.setFiltroCategoriaCatalogo("Cursos")
        vm.setBusquedaCatalogo("Curaduría")
        vm.filtroCategoriaCatalogo.value shouldBe "Cursos"
        vm.busquedaCatalogo.value shouldBe "Curaduría"
    }
    @Test fun seleccionarProducto_navegaADetalleProducto() {
        val vm = crearVm()
        vm.seleccionarProducto(cursoDemo)
        vm.productoSeleccionado.value shouldBe cursoDemo
        vm.currentScreen.value shouldBe Screen.DETALLE_PRODUCTO
    }
    @Test fun crearProducto_exitoso_agregaProducto() = runTest {
        coEvery { remoteRepo.crearProductoRemoto(cursoDemo) } returns cursoDemo
        val vm = crearVm()
        var ok = false
        vm.crearProducto(cursoDemo) { b, _ -> ok = b }
        advanceUntilIdle()
        ok shouldBe true
        vm.productos.value shouldBe listOf(cursoDemo)
    }
    @Test fun crearProducto_error_retornaFalse() = runTest {
        coEvery { remoteRepo.crearProductoRemoto(any()) } throws IOException("Error")
        val vm = crearVm()
        var ok = true
        vm.crearProducto(cursoDemo) { b, _ -> ok = b }
        advanceUntilIdle()
        ok shouldBe false
    }
    @Test fun actualizarProducto_exitoso_actualizaListaYSeleccion() = runTest {
        coEvery { remoteRepo.crearProductoRemoto(cursoDemo) } returns cursoDemo
        val mod = cursoDemo.copy(precioUsd = 55.0)
        coEvery { remoteRepo.actualizarProductoRemoto(mod) } returns mod

        val vm = crearVm()
        vm.crearProducto(cursoDemo)
        advanceUntilIdle()
        vm.seleccionarProducto(cursoDemo)

        var ok = false
        vm.actualizarProducto(mod) { b, _ -> ok = b }
        advanceUntilIdle()

        ok shouldBe true
        vm.productos.value.first().precioUsd shouldBe 55.0
        vm.productoSeleccionado.value!!.precioUsd shouldBe 55.0
    }
    @Test fun actualizarProducto_error_retornaFalse() = runTest {
        coEvery { remoteRepo.actualizarProductoRemoto(any()) } throws IOException("Error")
        val vm = crearVm()
        var ok = true
        vm.actualizarProducto(cursoDemo) { b, _ -> ok = b }
        advanceUntilIdle()
        ok shouldBe false
    }
    @Test fun eliminarProducto_exitoso_limpiaListaYSeleccion() = runTest {
        coEvery { remoteRepo.crearProductoRemoto(cursoDemo) } returns cursoDemo
        coJustRun { remoteRepo.eliminarProductoRemoto(1L) }

        val vm = crearVm()
        vm.crearProducto(cursoDemo)
        advanceUntilIdle()
        vm.seleccionarProducto(cursoDemo)

        var ok = false
        vm.eliminarProducto(1L) { b, _ -> ok = b }
        advanceUntilIdle()

        ok shouldBe true
        vm.productos.value.shouldBeEmpty()
        vm.productoSeleccionado.value.shouldBeNull()
    }
    @Test fun eliminarProducto_error_retornaFalse() = runTest {
        coEvery { remoteRepo.eliminarProductoRemoto(1L) } throws RuntimeException("404")
        val vm = crearVm()
        var ok = true
        vm.eliminarProducto(1L) { b, _ -> ok = b }
        advanceUntilIdle()
        ok shouldBe false
    }
    @Test fun cargarCatalogoGeneral_errorRed_noFalla() = runTest {
        coEvery { remoteRepo.obtenerCatalogoRemoto() } throws IOException("Error")
        val vm = crearVm()
        vm.cargarCatalogoGeneral()
        advanceUntilIdle()
        vm.catalogoGeneral.value.shouldBeEmpty()
    }
    @Test fun toggleFavorito_sinUsuario_noHaceNada() {
        val vm = crearVm()
        vm.toggleFavorito(museoDemo)
        coVerify(exactly = 0) { localRepo.toggleFavorito(any(), any()) }
    }

    // --- Carrito, Envíos, Pagos y Boletas (14 tests) ---
    @Test fun carrito_agregarAcumularModificarYEliminar() {
        val vm = crearVm()
        vm.agregarAlCarrito(libroDemo, 1)
        vm.agregarAlCarrito(libroDemo, 2)
        vm.carrito.value.first().cantidad shouldBe 3

        vm.modificarCantidadCarrito(libroDemo.id, -1)
        vm.carrito.value.first().cantidad shouldBe 2

        vm.modificarCantidadCarrito(libroDemo.id, -2)
        vm.carrito.value.shouldBeEmpty()

        vm.agregarAlCarrito(cursoDemo, 1)
        vm.eliminarDelCarrito(cursoDemo.id)
        vm.carrito.value.shouldBeEmpty()
    }
    @Test fun modificarCantidadCarrito_idInexistente_noCambiaCarrito() {
        val vm = crearVm()
        vm.modificarCantidadCarrito(999L, 1)
        vm.carrito.value.shouldBeEmpty()
    }
    @Test fun calcularCostoEnvio_carritoVacioOSoloCursos_esCero() {
        val vm = crearVm()
        vm.calcularCostoEnvio() shouldBe 0.0
        vm.agregarAlCarrito(cursoDemo, 1)
        vm.calcularCostoEnvio() shouldBe 0.0
    }
    @Test fun calcularCostoEnvio_chileYAndinos_estandarYExpress() {
        val vm = crearVm()
        vm.agregarAlCarrito(libroDemo, 1)
        vm.setPaisEnvio("Chile")
        vm.setTipoEnvio("Estándar (7-14 días)")
        vm.calcularCostoEnvio() shouldBe 4.0
        vm.setTipoEnvio("Express (3-5 días)")
        vm.calcularCostoEnvio() shouldBe 8.0

        vm.setPaisEnvio("Perú")
        vm.calcularCostoEnvio() shouldBe 16.0
        vm.setTipoEnvio("Estándar (7-14 días)")
        vm.calcularCostoEnvio() shouldBe 10.0
    }
    @Test fun calcularCostoEnvio_mexicoEspanaYOtrosPaises() {
        val vm = crearVm()
        vm.agregarAlCarrito(libroDemo, 1)
        vm.setPaisEnvio("México")
        vm.setTipoEnvio("Estándar (7-14 días)")
        vm.calcularCostoEnvio() shouldBe 12.0
        vm.setTipoEnvio("Express (3-5 días)")
        vm.calcularCostoEnvio() shouldBe 24.0

        vm.setPaisEnvio("Francia")
        vm.calcularCostoEnvio() shouldBe 28.0
        vm.setTipoEnvio("Estándar (7-14 días)")
        vm.calcularCostoEnvio() shouldBe 15.0
    }
    @Test fun confirmarPagoYGenerarBoleta_carritoVacio_retornaFalse() = runTest {
        coEvery { remoteRepo.loginRemoto(any(), any()) } returns clienteUser
        val vm = crearVm()
        vm.loginRapido(Rol.CLIENTE)
        advanceUntilIdle()

        var ok = true
        vm.confirmarPagoYGenerarBoleta("Tarjeta", "Dir") { b, _, _ -> ok = b }
        ok shouldBe false
    }
    @Test fun confirmarPagoYGenerarBoleta_remotoExitoso_emiteBoletaAprobada() = runTest {
        coEvery { remoteRepo.loginRemoto(any(), any()) } returns clienteUser
        val bolRemota = Boleta(10L, "BOL-2026-011111", "#2026-11111", 3L, "María", "maria@email.com", "Av. Providencia 1234", "Hoy", "WebPay", "1x Libro Arte", 35.0, 4.0, 7.41, 39.0, "Pago Aprobado")
        val solRemota = Solicitud(10L, "#2026-11111", 3L, "María", "Hoy", "1x Libro Arte", 35.0, 4.0, 39.0, "Chile", "Estándar", "Confirmado")
        coEvery { remoteRepo.crearPedidoConBoletaRemoto(any<CrearPedidoPayload>()) } returns PedidoBoletaApiResponse(solRemota, bolRemota)

        val vm = crearVm()
        vm.loginRapido(Rol.CLIENTE)
        advanceUntilIdle()
        vm.agregarAlCarrito(libroDemo, 1)

        var boletaRes: Boleta? = null
        var ok = false
        vm.confirmarPagoYGenerarBoleta("WebPay", "") { b, _, bol -> ok = b; boletaRes = bol }
        advanceUntilIdle()

        ok shouldBe true
        boletaRes shouldBe bolRemota
        vm.ultimaBoletaGenerada.value shouldBe bolRemota
        vm.carrito.value.shouldBeEmpty()

        vm.limpiarUltimaBoleta()
        vm.ultimaBoletaGenerada.value.shouldBeNull()
    }
    @Test fun confirmarPagoYGenerarBoleta_offline_guardaEnSqlLocal() = runTest {
        coEvery { remoteRepo.loginRemoto(any(), any()) } returns clienteUser
        coEvery { remoteRepo.crearPedidoConBoletaRemoto(any()) } throws IOException("Offline")
        coEvery { localRepo.crearSolicitudYBoleta(any(), any()) } returns Pair(1L, 1L)

        val vm = crearVm()
        vm.loginRapido(Rol.CLIENTE)
        advanceUntilIdle()
        vm.agregarAlCarrito(libroDemo, 2)

        var ok = false
        var bol: Boleta? = null
        vm.confirmarPagoYGenerarBoleta("Transferencia", "Calle 50") { b, _, res -> ok = b; bol = res }
        advanceUntilIdle()

        ok shouldBe true
        bol!!.total shouldBe 74.0
        bol!!.estadoPago shouldBe "Pago Aprobado"
        coVerify(exactly = 1) { localRepo.crearSolicitudYBoleta(any(), any()) }
    }
    @Test fun confirmarPedido_rapido_delegaAConfirmarPago() = runTest {
        coEvery { remoteRepo.loginRemoto(any(), any()) } returns clienteUser
        coEvery { remoteRepo.crearPedidoConBoletaRemoto(any()) } throws IOException("Offline")

        val vm = crearVm()
        vm.loginRapido(Rol.CLIENTE)
        advanceUntilIdle()
        vm.agregarAlCarrito(cursoDemo, 1)

        var ok = false
        vm.confirmarPedido { b, _ -> ok = b }
        advanceUntilIdle()
        ok shouldBe true
    }

    // --- Solicitudes, Boletas, Notificaciones y QR (10 tests) ---
    @Test fun filtrosHistorialYBoletas_funcionanCorrectamente() = runTest {
        val admin = clienteUser.copy(id = 1L, rol = Rol.ADMINISTRADOR)
        val b1 = Boleta(1L, "BOL-1", "#1", 2L, "Elena", "e@m.org", "Madrid", "Hoy", "Tarjeta", "Kit", 120.0, 24.0, 27.36, 144.0)
        val b2 = Boleta(2L, "BOL-2", "#2", 3L, "María", "m@e.cl", "Stgo", "Hoy", "WebPay", "Curso", 49.0, 0.0, 9.31, 49.0)
        coEvery { remoteRepo.loginRemoto(any(), any()) } returns admin
        coEvery { remoteRepo.obtenerBoletasRemotas(null) } returns listOf(b1, b2)

        val vm = crearVm()
        vm.loginRapido(Rol.ADMINISTRADOR)
        advanceUntilIdle()

        vm.setTabHistorial(1)
        vm.setFiltroEstadoSolicitud("Confirmado")
        vm.tabHistorialSeleccionada.value shouldBe 1
        vm.filtroEstadoSolicitud.value shouldBe "Confirmado"
        vm.obtenerBoletasFiltradas().size shouldBe 2

        vm.setFiltroUsuarioBoleta(3L)
        vm.obtenerBoletasFiltradas().map { it.folio } shouldBe listOf("BOL-2")
    }
    @Test fun actualizarEstadoSolicitud_remotoYFallbackLocal() = runTest {
        coEvery { remoteRepo.loginRemoto(any(), any()) } returns clienteUser
        val vm = crearVm()
        vm.loginRapido(Rol.CLIENTE)
        advanceUntilIdle()

        vm.actualizarEstadoSolicitud(1L, "Enviado")
        advanceUntilIdle()
        coVerify(exactly = 1) { remoteRepo.actualizarEstadoPedidoRemoto(1L, "Enviado") }

        coEvery { remoteRepo.actualizarEstadoPedidoRemoto(2L, "Entregado") } throws IOException("Offline")
        vm.actualizarEstadoSolicitud(2L, "Entregado")
        advanceUntilIdle()
        coVerify(exactly = 1) { localRepo.actualizarEstadoSolicitud(2L, "Entregado") }
    }
    @Test fun notificaciones_filtroYCreacionRemotaYLocal() = runTest {
        coEvery { remoteRepo.loginRemoto(any(), any()) } returns clienteUser
        val vm = crearVm()
        vm.loginRapido(Rol.CLIENTE)
        advanceUntilIdle()

        vm.setFiltroNotificaciones("Envíos")
        vm.filtroNotificaciones.value shouldBe "Envíos"

        vm.agregarNotificacionPrueba("Tit", "Desc", "Envíos")
        advanceUntilIdle()
        coVerify(exactly = 1) { remoteRepo.crearNotificacionRemota(any()) }

        coEvery { remoteRepo.crearNotificacionRemota(any()) } throws IOException("Offline")
        vm.agregarNotificacionPrueba("Tit2", "Desc2", "Exhibiciones")
        advanceUntilIdle()
        coVerify(exactly = 1) { localRepo.agregarNotificacion(any()) }
    }
    @Test fun procesarTextoQr_jsonValido_parseaYNavegaAResultadoQr() = runTest {
        coEvery { remoteRepo.loginRemoto(any(), any()) } returns clienteUser
        val vm = crearVm()
        vm.loginRapido(Rol.CLIENTE)
        advanceUntilIdle()

        vm.simularQrEjemplo("Museo")
        advanceUntilIdle()

        vm.qrResultado.value!!.tipo shouldBe "Museo"
        vm.qrResultado.value!!.titulo shouldContain "Colonial"
        vm.currentScreen.value shouldBe Screen.RESULTADO_QR
        coVerify(exactly = 1) { localRepo.guardarHistorialQr(3L, any(), any(), "Museo", any()) }
    }
    @Test fun simularQrEjemplo_cursoYPublicacion_funcionan() = runTest {
        coEvery { remoteRepo.loginRemoto(any(), any()) } returns clienteUser
        val vm = crearVm()
        vm.loginRapido(Rol.CLIENTE)
        advanceUntilIdle()

        vm.simularQrEjemplo("Curso")
        advanceUntilIdle()
        vm.qrResultado.value!!.tipo shouldBe "Curso"

        vm.simularQrEjemplo("Otro")
        advanceUntilIdle()
        vm.qrResultado.value!!.tipo shouldBe "Publicación"
    }
    @Test fun procesarTextoQr_textoNoJson_usaFallbackPublicacion() = runTest {
        coEvery { remoteRepo.loginRemoto(any(), any()) } returns clienteUser
        val vm = crearVm()
        vm.loginRapido(Rol.CLIENTE)
        advanceUntilIdle()

        vm.procesarTextoQr("TEXTO_PLANO_QR")
        advanceUntilIdle()

        vm.qrResultado.value!!.codigo shouldBe "TEXTO_PLANO_QR"
        vm.qrResultado.value!!.tipo shouldBe "Publicación"
    }
    @Test fun procesarTextoQr_sinUsuario_noHaceNada() {
        val vm = crearVm()
        vm.procesarTextoQr("ABC")
        vm.qrResultado.value.shouldBeNull()
    }
    @Test fun confirmarPagoYGenerarBoleta_sinUsuario_noHaceNada() {
        val vm = crearVm()
        vm.agregarAlCarrito(libroDemo, 1)
        vm.confirmarPagoYGenerarBoleta("Tarjeta", "Dir") { _, _, _ -> }
        vm.ultimaBoletaGenerada.value.shouldBeNull()
    }
    @Test fun confirmarPedido_sinUsuario_noHaceNada() {
        val vm = crearVm()
        vm.confirmarPedido { _, _ -> }
        vm.ultimaBoletaGenerada.value.shouldBeNull()
    }
    @Test fun recargarDatosUsuario_actualizaFavoritosSegunRemoto() = runTest {
        coEvery { remoteRepo.loginRemoto(any(), any()) } returns clienteUser
        coEvery { remoteRepo.obtenerMuseosRemotos() } returns listOf(museoDemo)
        coEvery { localRepo.obtenerFavoritos(3L) } returns listOf(museoDemo)

        val vm = crearVm()
        vm.loginRapido(Rol.CLIENTE)
        advanceUntilIdle()

        vm.museos.value.first().esFavorito shouldBe true
        vm.favoritos.value.size shouldBe 1
    }
}
