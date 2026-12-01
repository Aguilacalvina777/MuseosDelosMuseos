package com.museo.museos.MuseoTest

import android.content.Context
import com.museo.museos.data.local.MuseoLocalDataSource
import com.museo.museos.data.model.*
import com.museo.museos.data.remote.RemoteDataRepository
import com.museo.museos.ui.navigation.Screen
import com.museo.museos.viewmodel.MuseoViewModel
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.string.shouldContain
import io.mockk.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Before
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class MuseoViewModelAuthPerfilTest {

    private val localRepo = mockk<MuseoLocalDataSource>(relaxed = true)
    private val remoteRepo = mockk<RemoteDataRepository>(relaxed = true)

    private val adminUser = Usuario(1L, "Admin", "admin@museo.org", "admin123", "avatar1", Rol.ADMINISTRADOR, "+5691", "Chile", "Santiago", "Dir Admin 1")
    private val invesUser = Usuario(2L, "Elena", "investigador@museo.org", "inves123", "avatar2", Rol.INVESTIGADOR, "+3461", "España", "Madrid", "Prado s/n")
    private val clienteUser = Usuario(3L, "María", "maria@email.com", "cliente123", "avatar3", Rol.CLIENTE, "+5694", "Chile", "Santiago", "Providencia 1234")

    @Before fun setUp() {
        Dispatchers.setMain(StandardTestDispatcher())
    }

    @After fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun crearVm(autoCargar: Boolean = false) = MuseoViewModel(localRepo, remoteRepo, autoCargar)

    // --- Init & Sincronización (6 tests) ---
    @Test fun init_autoCargarTrue_sincronizaConApiGateway() = runTest {
        coEvery { remoteRepo.obtenerProductosRemotos() } returns listOf(Producto(1L, "P1", "D", "Cursos", 10.0, 5, true))
        coEvery { remoteRepo.obtenerMuseosRemotos() } returns emptyList()
        coEvery { remoteRepo.obtenerCatalogoRemoto() } returns emptyList()
        coEvery { remoteRepo.obtenerNotificacionesRemotas(0L) } returns emptyList()

        val vm = crearVm(autoCargar = true)
        advanceUntilIdle()

        vm.backendConectado.value shouldBe true
        vm.estadoBackend.value shouldContain "API Gateway"
        vm.productos.value.size shouldBe 1
    }
    @Test fun init_cuandoFallaApiGateway_usaFallbackLocalYMarcaError() = runTest {
        coEvery { remoteRepo.obtenerProductosRemotos() } throws IOException("Gateway down")
        coEvery { localRepo.obtenerProductos() } returns listOf(Producto(1L, "Local", "D", "Libros", 15.0, 2, false))

        val vm = crearVm(autoCargar = true)
        advanceUntilIdle()

        vm.backendConectado.value shouldBe false
        vm.errorBackend.value!! shouldContain "Gateway down"
        vm.productos.value.first().titulo shouldBe "Local"
    }
    @Test fun factory_creaInstanciaViewModel() {
        val ctx = mockk<Context>(relaxed = true)
        every { ctx.applicationContext } returns ctx
        val factory = MuseoViewModel.factory(ctx)
        factory.create(MuseoViewModel::class.java) shouldNotBe null
    }
    @Test fun sincronizarConBackend_actualizaCatalogoYNotificaciones() = runTest {
        coEvery { remoteRepo.obtenerCatalogoRemoto() } returns listOf(CatalogoItem(1L, "Cat 1", "Desc"))
        coEvery { remoteRepo.obtenerNotificacionesRemotas(0L) } returns listOf(Notificacion(1L, 0L, "N1", "D", "Exhibiciones", "Ahora", "MAPA"))

        val vm = crearVm()
        vm.sincronizarConBackend()
        advanceUntilIdle()

        vm.catalogoGeneral.value.size shouldBe 1
        vm.notificaciones.value.size shouldBe 1
        vm.errorBackend.value.shouldBeNull()
    }
    @Test fun sincronizarConBackend_sinDatosPrevios_cargaNotificacionesLocalesAlFallar() = runTest {
        coEvery { remoteRepo.obtenerProductosRemotos() } throws RuntimeException("Error")
        coEvery { localRepo.obtenerNotificaciones(0) } returns listOf(Notificacion(1L, 0L, "Local", "D", "Envíos", "Hoy", "INICIO"))

        val vm = crearVm()
        vm.sincronizarConBackend()
        advanceUntilIdle()

        vm.notificaciones.value.first().titulo shouldBe "Local"
    }
    @Test fun estadoInicial_sinSesion_pantallaEsBienvenida() {
        val vm = crearVm()
        vm.currentScreen.value shouldBe Screen.BIENVENIDA
        vm.usuarioActivo.value.shouldBeNull()
    }

    // --- Navegación (6 tests) ---
    @Test fun navegarA_cambiaPantallaYGuardaHistorial() {
        val vm = crearVm()
        vm.navegarA(Screen.LOGIN)
        vm.currentScreen.value shouldBe Screen.LOGIN
        vm.navegarA(Screen.CATALOGO)
        vm.currentScreen.value shouldBe Screen.CATALOGO
        vm.navegarAtras()
        vm.currentScreen.value shouldBe Screen.LOGIN
    }
    @Test fun navegarA_mismaPantalla_noDuplicaHistorial() {
        val vm = crearVm()
        vm.navegarA(Screen.LOGIN)
        vm.navegarA(Screen.LOGIN)
        vm.navegarAtras()
        vm.currentScreen.value shouldBe Screen.BIENVENIDA
    }
    @Test fun navegarAtras_sinHistorialYSinUsuario_vaABienvenida() {
        val vm = crearVm()
        vm.navegarAtras()
        vm.currentScreen.value shouldBe Screen.BIENVENIDA
    }
    @Test fun navegarAtras_sinHistorialYConUsuario_vaADashboard() = runTest {
        coEvery { remoteRepo.loginRemoto(any(), any()) } returns clienteUser
        val vm = crearVm()
        vm.loginRapido(Rol.CLIENTE)
        advanceUntilIdle()
        vm.navegarAtras()
        vm.currentScreen.value shouldBe Screen.DASHBOARD
    }
    @Test fun cerrarSesion_limpiaEstadoYRegresaABienvenida() = runTest {
        coEvery { remoteRepo.loginRemoto(any(), any()) } returns clienteUser
        val vm = crearVm()
        vm.loginRapido(Rol.CLIENTE)
        advanceUntilIdle()
        vm.agregarAlCarrito(Producto(1L, "P", "D", "Libros", 10.0, 1, false))
        vm.setFiltroUsuarioBoleta(3L)

        vm.cerrarSesion()

        vm.usuarioActivo.value.shouldBeNull()
        vm.carrito.value.shouldBeEmpty()
        vm.filtroUsuarioBoletaId.value.shouldBeNull()
        vm.currentScreen.value shouldBe Screen.BIENVENIDA
    }
    @Test fun navegarA_todasLasPantallasPrincipales() {
        val vm = crearVm()
        vm.navegarA(Screen.MAPA)
        vm.currentScreen.value shouldBe Screen.MAPA
        vm.navegarA(Screen.PERFIL)
        vm.currentScreen.value shouldBe Screen.PERFIL
    }

    // --- Login y Login Rápido (8 tests) ---
    @Test fun login_exitosoViaApiGateway_estableceSesionYDashboard() = runTest {
        coEvery { remoteRepo.loginRemoto("maria@email.com", "cliente123") } returns clienteUser
        val vm = crearVm()
        var ok = false
        var msg = ""
        vm.login("maria@email.com", "cliente123") { b, m -> ok = b; msg = m }
        advanceUntilIdle()

        ok shouldBe true
        msg shouldContain "María"
        vm.usuarioActivo.value shouldBe clienteUser
        vm.currentScreen.value shouldBe Screen.DASHBOARD
        vm.backendConectado.value shouldBe true
    }
    @Test fun login_cuandoFallaGateway_usaFallbackLocal() = runTest {
        coEvery { remoteRepo.loginRemoto(any(), any()) } throws IOException("Offline")
        coEvery { remoteRepo.obtenerMuseosRemotos() } throws IOException("Offline")
        coEvery { localRepo.login("maria@email.com", "cliente123") } returns clienteUser
        val vm = crearVm()
        var ok = false
        vm.login("maria@email.com", "cliente123") { b, _ -> ok = b }
        advanceUntilIdle()

        ok shouldBe true
        vm.backendConectado.value shouldBe false
        vm.usuarioActivo.value shouldBe clienteUser
    }
    @Test fun login_credencialesIncorrectas_retornaFalse() = runTest {
        coEvery { remoteRepo.loginRemoto(any(), any()) } throws RuntimeException("401")
        coEvery { localRepo.login(any(), any()) } returns null
        val vm = crearVm()
        var ok = true
        var msg = ""
        vm.login("no@existe.cl", "bad") { b, m -> ok = b; msg = m }
        advanceUntilIdle()

        ok shouldBe false
        msg shouldContain "incorrectas"
    }
    @Test fun loginRapido_administrador_cargaUsuariosRemotos() = runTest {
        coEvery { remoteRepo.loginRemoto("admin@museo.org", "admin123") } returns adminUser
        coEvery { remoteRepo.listarUsuariosRemotos() } returns listOf(adminUser, clienteUser)
        val vm = crearVm()
        vm.loginRapido(Rol.ADMINISTRADOR)
        advanceUntilIdle()

        vm.usuarioActivo.value shouldBe adminUser
        vm.usuariosRegistrados.value.size shouldBe 2
    }
    @Test fun loginRapido_investigador_establecePaisEnvio() = runTest {
        coEvery { remoteRepo.loginRemoto("investigador@museo.org", "inves123") } returns invesUser
        val vm = crearVm()
        vm.loginRapido(Rol.INVESTIGADOR)
        advanceUntilIdle()

        vm.usuarioActivo.value!!.rol shouldBe Rol.INVESTIGADOR
        vm.paisEnvio.value shouldBe "España"
    }
    @Test fun loginRapido_clienteOffline_usaLocal() = runTest {
        coEvery { remoteRepo.loginRemoto(any(), any()) } throws IOException("Offline")
        coEvery { localRepo.obtenerUsuarioPorRol(Rol.CLIENTE) } returns clienteUser
        val vm = crearVm()
        vm.loginRapido(Rol.CLIENTE)
        advanceUntilIdle()

        vm.usuarioActivo.value shouldBe clienteUser
    }
    @Test fun loginRapido_sinUsuarioLocalNiRemoto_noCambiaPantalla() = runTest {
        coEvery { remoteRepo.loginRemoto(any(), any()) } throws IOException("Offline")
        coEvery { localRepo.obtenerUsuarioPorRol(Rol.CLIENTE) } returns null
        val vm = crearVm()
        vm.loginRapido(Rol.CLIENTE)
        advanceUntilIdle()

        vm.usuarioActivo.value.shouldBeNull()
        vm.currentScreen.value shouldBe Screen.BIENVENIDA
    }
    @Test fun recargarDatosUsuario_comoAdminOffline_cargaLocales() = runTest {
        coEvery { remoteRepo.loginRemoto(any(), any()) } throws IOException("Offline")
        coEvery { localRepo.obtenerUsuarioPorRol(Rol.ADMINISTRADOR) } returns adminUser
        coEvery { localRepo.obtenerTodosLosUsuarios() } returns listOf(adminUser, clienteUser)
        coEvery { remoteRepo.obtenerMuseosRemotos() } throws IOException("Offline")

        val vm = crearVm()
        vm.loginRapido(Rol.ADMINISTRADOR)
        advanceUntilIdle()

        vm.usuariosRegistrados.value.size shouldBe 2
    }

    // --- Validación y Registro Completo (14 tests) ---
    @Test fun validarRegistro_nombreCorto_retornaError() {
        crearVm().validarRegistro("Ab", "a@b.cl", "1234567", "Chile", "Stgo", "Calle 1", "123456", "123456", true)!! shouldContain "nombre"
    }
    @Test fun validarRegistro_correoInvalido_retornaError() {
        crearVm().validarRegistro("Ana Perez", "malo", "1234567", "Chile", "Stgo", "Calle 1", "123456", "123456", true)!! shouldContain "correo"
    }
    @Test fun validarRegistro_telefonoCorto_retornaError() {
        crearVm().validarRegistro("Ana Perez", "a@b.cl", "123", "Chile", "Stgo", "Calle 1", "123456", "123456", true)!! shouldContain "teléfono"
    }
    @Test fun validarRegistro_paisVacio_retornaError() {
        crearVm().validarRegistro("Ana Perez", "a@b.cl", "1234567", "", "Stgo", "Calle 1", "123456", "123456", true)!! shouldContain "País"
    }
    @Test fun validarRegistro_ciudadVacia_retornaError() {
        crearVm().validarRegistro("Ana Perez", "a@b.cl", "1234567", "Chile", "", "Calle 1", "123456", "123456", true)!! shouldContain "ciudad"
    }
    @Test fun validarRegistro_direccionCorta_retornaError() {
        crearVm().validarRegistro("Ana Perez", "a@b.cl", "1234567", "Chile", "Stgo", "123", "123456", "123456", true)!! shouldContain "dirección"
    }
    @Test fun validarRegistro_claveCorta_retornaError() {
        crearVm().validarRegistro("Ana Perez", "a@b.cl", "1234567", "Chile", "Stgo", "Calle 1", "123", "123", true)!! shouldContain "6 caracteres"
    }
    @Test fun validarRegistro_clavesDistintas_retornaError() {
        crearVm().validarRegistro("Ana Perez", "a@b.cl", "1234567", "Chile", "Stgo", "Calle 1", "123456", "654321", true)!! shouldContain "coinciden"
    }
    @Test fun validarRegistro_sinAceptarTerminos_retornaError() {
        crearVm().validarRegistro("Ana Perez", "a@b.cl", "1234567", "Chile", "Stgo", "Calle 1", "123456", "123456", false)!! shouldContain "términos"
    }
    @Test fun validarRegistro_datosValidos_retornaNull() {
        crearVm().validarRegistro("Ana Perez", "a@b.cl", "+56912345678", "Chile", "Santiago", "Av. O'Higgins 100", "clave123", "clave123", true).shouldBeNull()
    }
    @Test fun registrarCompleto_exitosoRemoto_iniciaSesion() = runTest {
        coEvery { remoteRepo.registrarRemoto(any()) } returns clienteUser
        val vm = crearVm()
        var ok = false
        var msg = ""
        vm.registrarCompleto("María", "maria@email.com", "+5691234567", "Chile", "Santiago", "Dir 1234", "clave123", "clave123", Rol.CLIENTE, "av1", true) { b, m ->
            ok = b; msg = m
        }
        advanceUntilIdle()

        ok shouldBe true
        msg shouldContain "PostgreSQL"
        vm.usuarioActivo.value shouldBe clienteUser
    }
    @Test fun registrarCompleto_fallaValidacion_noLlamaRepo() = runTest {
        val vm = crearVm()
        var ok = true
        vm.registrarCompleto("A", "bad", "1", "Chile", "Stgo", "D", "1", "2", Rol.CLIENTE, "", false) { b, _ -> ok = b }
        ok shouldBe false
        coVerify(exactly = 0) { remoteRepo.registrarRemoto(any()) }
    }
    @Test fun registrarCompleto_offlineCorreoDuplicado_retornaError() = runTest {
        coEvery { remoteRepo.registrarRemoto(any()) } throws IOException("Offline")
        coEvery { localRepo.existeCorreo("maria@email.com") } returns true
        val vm = crearVm()
        var ok = true
        var msg = ""
        vm.registrarCompleto("María", "maria@email.com", "+5691234567", "Chile", "Santiago", "Dir 1234", "clave123", "clave123", Rol.CLIENTE, "av1", true) { b, m ->
            ok = b; msg = m
        }
        advanceUntilIdle()

        ok shouldBe false
        msg shouldContain "registrado"
    }
    @Test fun registrar_rapido_delegaARegistrarCompleto() = runTest {
        coEvery { remoteRepo.registrarRemoto(any()) } returns clienteUser
        val vm = crearVm()
        var ok = false
        vm.registrar("María", "maria@email.com", "clave123", "av3") { b, _ -> ok = b }
        advanceUntilIdle()
        ok shouldBe true
    }

    // --- Perfil, Contraseña y CRUD Usuarios Admin (18 tests) ---
    @Test fun actualizarAvatarUsuario_remoto_actualizaUsuario() = runTest {
        coEvery { remoteRepo.loginRemoto(any(), any()) } returns clienteUser
        val mod = clienteUser.copy(avatarUri = "content://foto.jpg")
        coEvery { remoteRepo.actualizarUsuarioRemoto(any()) } returns mod

        val vm = crearVm()
        vm.loginRapido(Rol.CLIENTE)
        advanceUntilIdle()
        vm.actualizarAvatarUsuario("content://foto.jpg")
        advanceUntilIdle()

        vm.usuarioActivo.value!!.avatarUri shouldBe "content://foto.jpg"
    }
    @Test fun actualizarAvatarUsuario_sinSesion_noHaceNada() {
        val vm = crearVm()
        vm.actualizarAvatarUsuario("av2")
        vm.usuarioActivo.value.shouldBeNull()
    }
    @Test fun actualizarAvatarUsuario_offline_usaRepositorioLocal() = runTest {
        coEvery { remoteRepo.loginRemoto(any(), any()) } returns clienteUser
        coEvery { remoteRepo.actualizarUsuarioRemoto(any()) } throws IOException("Offline")
        val vm = crearVm()
        vm.loginRapido(Rol.CLIENTE)
        advanceUntilIdle()
        vm.actualizarAvatarUsuario("avatar4")
        advanceUntilIdle()

        coVerify(exactly = 1) { localRepo.actualizarPerfil(match { it.avatarUri == "avatar4" }) }
    }
    @Test fun actualizarDatosPerfil_nombreCorto_retornaError() = runTest {
        coEvery { remoteRepo.loginRemoto(any(), any()) } returns clienteUser
        val vm = crearVm()
        vm.loginRapido(Rol.CLIENTE)
        advanceUntilIdle()

        var ok = true
        vm.actualizarDatosPerfil("Ab", "maria@email.com", "123", "Chile", "Stgo", "Dir 123") { b, _ -> ok = b }
        ok shouldBe false
    }
    @Test fun actualizarDatosPerfil_correoInvalido_retornaError() = runTest {
        coEvery { remoteRepo.loginRemoto(any(), any()) } returns clienteUser
        val vm = crearVm()
        vm.loginRapido(Rol.CLIENTE)
        advanceUntilIdle()

        var ok = true
        vm.actualizarDatosPerfil("María", "malo", "123", "Chile", "Stgo", "Dir 123") { b, _ -> ok = b }
        ok shouldBe false
    }
    @Test fun actualizarDatosPerfil_direccionCorta_retornaError() = runTest {
        coEvery { remoteRepo.loginRemoto(any(), any()) } returns clienteUser
        val vm = crearVm()
        vm.loginRapido(Rol.CLIENTE)
        advanceUntilIdle()

        var ok = true
        vm.actualizarDatosPerfil("María", "maria@email.com", "123", "Chile", "Stgo", "12") { b, _ -> ok = b }
        ok shouldBe false
    }
    @Test fun actualizarDatosPerfil_remotoExitoso_actualizaUsuarioYPais() = runTest {
        coEvery { remoteRepo.loginRemoto(any(), any()) } returns clienteUser
        val mod = clienteUser.copy(nombre = "María Editada", pais = "Perú", direccion = "Av. Larco 500")
        coEvery { remoteRepo.actualizarUsuarioRemoto(any()) } returns mod

        val vm = crearVm()
        vm.loginRapido(Rol.CLIENTE)
        advanceUntilIdle()

        var ok = false
        vm.actualizarDatosPerfil("María Editada", "maria@email.com", "+569", "Perú", "Lima", "Av. Larco 500") { b, _ -> ok = b }
        advanceUntilIdle()

        ok shouldBe true
        vm.usuarioActivo.value!!.nombre shouldBe "María Editada"
        vm.paisEnvio.value shouldBe "Perú"
    }
    @Test fun actualizarDatosPerfil_offlineCorreoDuplicado_retornaError() = runTest {
        coEvery { remoteRepo.loginRemoto(any(), any()) } returns clienteUser
        coEvery { remoteRepo.actualizarUsuarioRemoto(any()) } throws IOException("Offline")
        coEvery { localRepo.existeCorreo("otro@email.com", 3L) } returns true

        val vm = crearVm()
        vm.loginRapido(Rol.CLIENTE)
        advanceUntilIdle()

        var ok = true
        vm.actualizarDatosPerfil("María", "otro@email.com", "+569", "Chile", "Stgo", "Dir 1234") { b, _ -> ok = b }
        advanceUntilIdle()
        ok shouldBe false
    }
    @Test fun cambiarContrasena_claveActualErronea_retornaError() = runTest {
        coEvery { remoteRepo.loginRemoto(any(), any()) } returns clienteUser
        val vm = crearVm()
        vm.loginRapido(Rol.CLIENTE)
        advanceUntilIdle()

        var ok = true
        vm.cambiarContrasena("wrong", "nueva123", "nueva123") { b, _ -> ok = b }
        ok shouldBe false
    }
    @Test fun cambiarContrasena_nuevaCorta_retornaError() = runTest {
        coEvery { remoteRepo.loginRemoto(any(), any()) } returns clienteUser
        val vm = crearVm()
        vm.loginRapido(Rol.CLIENTE)
        advanceUntilIdle()

        var ok = true
        vm.cambiarContrasena("cliente123", "123", "123") { b, _ -> ok = b }
        ok shouldBe false
    }
    @Test fun cambiarContrasena_noCoinciden_retornaError() = runTest {
        coEvery { remoteRepo.loginRemoto(any(), any()) } returns clienteUser
        val vm = crearVm()
        vm.loginRapido(Rol.CLIENTE)
        advanceUntilIdle()

        var ok = true
        vm.cambiarContrasena("cliente123", "nueva123", "otra1234") { b, _ -> ok = b }
        ok shouldBe false
    }
    @Test fun cambiarContrasena_remotoExitoso_actualizaPassword() = runTest {
        coEvery { remoteRepo.loginRemoto(any(), any()) } returns clienteUser
        val mod = clienteUser.copy(password = "nueva123")
        coEvery { remoteRepo.actualizarUsuarioRemoto(any()) } returns mod

        val vm = crearVm()
        vm.loginRapido(Rol.CLIENTE)
        advanceUntilIdle()

        var ok = false
        vm.cambiarContrasena("cliente123", "nueva123", "nueva123") { b, _ -> ok = b }
        advanceUntilIdle()

        ok shouldBe true
        vm.usuarioActivo.value!!.password shouldBe "nueva123"
    }
    @Test fun cambiarContrasena_offline_actualizaLocalmente() = runTest {
        coEvery { remoteRepo.loginRemoto(any(), any()) } returns clienteUser
        coEvery { remoteRepo.actualizarUsuarioRemoto(any()) } throws IOException("Offline")

        val vm = crearVm()
        vm.loginRapido(Rol.CLIENTE)
        advanceUntilIdle()

        var ok = false
        vm.cambiarContrasena("cliente123", "nueva123", "nueva123") { b, _ -> ok = b }
        advanceUntilIdle()

        ok shouldBe true
        coVerify(exactly = 1) { localRepo.actualizarPerfil(match { it.password == "nueva123" }) }
    }
    @Test fun crearUsuarioAdmin_exitoso_agregaALista() = runTest {
        coEvery { remoteRepo.crearUsuarioRemoto(any()) } returns clienteUser
        val vm = crearVm()
        var ok = false
        vm.crearUsuarioAdmin(clienteUser) { b, _ -> ok = b }
        advanceUntilIdle()

        ok shouldBe true
        vm.usuariosRegistrados.value shouldBe listOf(clienteUser)
    }
    @Test fun crearUsuarioAdmin_error_retornaFalse() = runTest {
        coEvery { remoteRepo.crearUsuarioRemoto(any()) } throws RuntimeException("Error 409")
        val vm = crearVm()
        var ok = true
        vm.crearUsuarioAdmin(clienteUser) { b, _ -> ok = b }
        advanceUntilIdle()

        ok shouldBe false
    }
    @Test fun eliminarUsuario_exitoso_remueveDeLista() = runTest {
        coEvery { remoteRepo.crearUsuarioRemoto(any()) } returns clienteUser
        coJustRun { remoteRepo.eliminarUsuarioRemoto(3L) }

        val vm = crearVm()
        vm.crearUsuarioAdmin(clienteUser) { _, _ -> }
        advanceUntilIdle()

        var ok = false
        vm.eliminarUsuario(3L) { b, _ -> ok = b }
        advanceUntilIdle()

        ok shouldBe true
        vm.usuariosRegistrados.value.shouldBeEmpty()
    }
    @Test fun eliminarUsuario_error_retornaFalse() = runTest {
        coEvery { remoteRepo.eliminarUsuarioRemoto(99L) } throws IOException("No encontrado")
        val vm = crearVm()
        var ok = true
        vm.eliminarUsuario(99L) { b, _ -> ok = b }
        advanceUntilIdle()

        ok shouldBe false
    }
    @Test fun actualizarDatosPerfil_sinUsuario_noHaceNada() {
        val vm = crearVm()
        vm.actualizarDatosPerfil("A", "a@b.cl", "1", "C", "S", "Dir 1") { _, _ -> }
        vm.usuarioActivo.value.shouldBeNull()
    }
}
