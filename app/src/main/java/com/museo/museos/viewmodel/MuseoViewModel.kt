package com.museo.museos.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.museo.museos.data.local.MuseoLocalDataSource
import com.museo.museos.data.local.MuseoRepository
import com.museo.museos.data.model.*
import com.museo.museos.data.remote.CrearPedidoPayload
import com.museo.museos.data.remote.RemoteDataRepository
import com.museo.museos.ui.navigation.Screen
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

/**
 * ViewModel principal bajo patrón MVVM + UDF.
 * Conecta con el API Gateway de Spring Boot (vía RemoteDataRepository + Retrofit)
 * para operar CRUD completo contra PostgreSQL, manteniendo respaldo local cuando se requiere.
 */
class MuseoViewModel(
    private val repository: MuseoLocalDataSource,
    private val remote: RemoteDataRepository = RemoteDataRepository(),
    autoCargar: Boolean = true
) : ViewModel() {

    companion object {
        private val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

        fun factory(context: Context): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return MuseoViewModel(
                    repository = MuseoRepository(context.applicationContext),
                    remote = RemoteDataRepository()
                ) as T
            }
        }
    }

    // ==========================================
    // NAVEGACIÓN Y SESIÓN
    // ==========================================
    private val _currentScreen = MutableStateFlow(Screen.BIENVENIDA)
    val currentScreen: StateFlow<Screen> = _currentScreen.asStateFlow()

    private val _screenHistory = mutableListOf<Screen>()

    private val _usuarioActivo = MutableStateFlow<Usuario?>(null)
    val usuarioActivo: StateFlow<Usuario?> = _usuarioActivo.asStateFlow()

    private val _usuariosRegistrados = MutableStateFlow<List<Usuario>>(emptyList())
    val usuariosRegistrados: StateFlow<List<Usuario>> = _usuariosRegistrados.asStateFlow()

    // ==========================================
    // CONEXIÓN API GATEWAY SPRING BOOT & APIS EXTERNAS
    // ==========================================
    private val _backendConectado = MutableStateFlow(false)
    val backendConectado: StateFlow<Boolean> = _backendConectado.asStateFlow()

    private val _estadoBackend = MutableStateFlow("Conectando al API Gateway...")
    val estadoBackend: StateFlow<String> = _estadoBackend.asStateFlow()

    private val _errorBackend = MutableStateFlow<String?>(null)
    val errorBackend: StateFlow<String?> = _errorBackend.asStateFlow()

    private val _obrasExternas = MutableStateFlow<List<ObraExterna>>(emptyList())
    val obrasExternas: StateFlow<List<ObraExterna>> = _obrasExternas.asStateFlow()

    private val _cargandoObrasExternas = MutableStateFlow(false)
    val cargandoObrasExternas: StateFlow<Boolean> = _cargandoObrasExternas.asStateFlow()

    private val _errorObrasExternas = MutableStateFlow<String?>(null)
    val errorObrasExternas: StateFlow<String?> = _errorObrasExternas.asStateFlow()

    private val _tasasCambio = MutableStateFlow(
        mapOf(
            "USD" to 1.0,
            "CLP" to 950.0,
            "COP" to 4100.0,
            "MXN" to 19.5,
            "EUR" to 0.92,
            "PEN" to 3.75,
            "ARS" to 980.0
        )
    )
    val tasasCambio: StateFlow<Map<String, Double>> = _tasasCambio.asStateFlow()

    private val _monedaSeleccionada = MutableStateFlow("USD")
    val monedaSeleccionada: StateFlow<String> = _monedaSeleccionada.asStateFlow()

    // ==========================================
    // MUSEOS, CATÁLOGO GENERAL Y MAPAS
    // ==========================================
    private val _museos = MutableStateFlow<List<Museo>>(emptyList())
    val museos: StateFlow<List<Museo>> = _museos.asStateFlow()

    private val _catalogoGeneral = MutableStateFlow<List<CatalogoItem>>(emptyList())
    val catalogoGeneral: StateFlow<List<CatalogoItem>> = _catalogoGeneral.asStateFlow()

    private val _filtroPaisMapa = MutableStateFlow("Todos")
    val filtroPaisMapa: StateFlow<String> = _filtroPaisMapa.asStateFlow()

    private val _museoSeleccionado = MutableStateFlow<Museo?>(null)
    val museoSeleccionado: StateFlow<Museo?> = _museoSeleccionado.asStateFlow()

    private val _favoritos = MutableStateFlow<List<Museo>>(emptyList())
    val favoritos: StateFlow<List<Museo>> = _favoritos.asStateFlow()

    // ==========================================
    // PRODUCTOS Y CARRITO
    // ==========================================
    private val _productos = MutableStateFlow<List<Producto>>(emptyList())
    val productos: StateFlow<List<Producto>> = _productos.asStateFlow()

    private val _filtroCategoriaCatalogo = MutableStateFlow("Todos")
    val filtroCategoriaCatalogo: StateFlow<String> = _filtroCategoriaCatalogo.asStateFlow()

    private val _busquedaCatalogo = MutableStateFlow("")
    val busquedaCatalogo: StateFlow<String> = _busquedaCatalogo.asStateFlow()

    private val _productoSeleccionado = MutableStateFlow<Producto?>(null)
    val productoSeleccionado: StateFlow<Producto?> = _productoSeleccionado.asStateFlow()

    private val _carrito = MutableStateFlow<List<ItemCarrito>>(emptyList())
    val carrito: StateFlow<List<ItemCarrito>> = _carrito.asStateFlow()

    private val _paisEnvio = MutableStateFlow("Chile")
    val paisEnvio: StateFlow<String> = _paisEnvio.asStateFlow()

    private val _tipoEnvio = MutableStateFlow("Estándar (7-14 días)")
    val tipoEnvio: StateFlow<String> = _tipoEnvio.asStateFlow()

    // ==========================================
    // SOLICITUDES, BOLETAS, NOTIFICACIONES Y QR
    // ==========================================
    private val _solicitudes = MutableStateFlow<List<Solicitud>>(emptyList())
    val solicitudes: StateFlow<List<Solicitud>> = _solicitudes.asStateFlow()

    private val _filtroEstadoSolicitud = MutableStateFlow("Todas")
    val filtroEstadoSolicitud: StateFlow<String> = _filtroEstadoSolicitud.asStateFlow()

    private val _boletas = MutableStateFlow<List<Boleta>>(emptyList())
    val boletas: StateFlow<List<Boleta>> = _boletas.asStateFlow()

    private val _ultimaBoletaGenerada = MutableStateFlow<Boleta?>(null)
    val ultimaBoletaGenerada: StateFlow<Boleta?> = _ultimaBoletaGenerada.asStateFlow()

    private val _filtroUsuarioBoletaId = MutableStateFlow<Long?>(null)
    val filtroUsuarioBoletaId: StateFlow<Long?> = _filtroUsuarioBoletaId.asStateFlow()

    private val _tabHistorialSeleccionada = MutableStateFlow(0) // 0: Solicitudes, 1: Boletas
    val tabHistorialSeleccionada: StateFlow<Int> = _tabHistorialSeleccionada.asStateFlow()

    private val _notificaciones = MutableStateFlow<List<Notificacion>>(emptyList())
    val notificaciones: StateFlow<List<Notificacion>> = _notificaciones.asStateFlow()

    private val _filtroNotificaciones = MutableStateFlow("Todas")
    val filtroNotificaciones: StateFlow<String> = _filtroNotificaciones.asStateFlow()

    private val _qrResultado = MutableStateFlow<QrResultado?>(null)
    val qrResultado: StateFlow<QrResultado?> = _qrResultado.asStateFlow()

    private val _historialQr = MutableStateFlow<List<HistorialLecturaQr>>(emptyList())
    val historialQr: StateFlow<List<HistorialLecturaQr>> = _historialQr.asStateFlow()

    init {
        if (autoCargar) {
            sincronizarConBackend()
            cargarObrasExternas()
            cargarTasasDeCambio()
        }
    }

    fun sincronizarConBackend() {
        viewModelScope.launch {
            _errorBackend.value = null
            try {
                val productosRemotos = remote.obtenerProductosRemotos()
                val museosRemotos = remote.obtenerMuseosRemotos()
                val catalogoRemoto = remote.obtenerCatalogoRemoto()
                val notifRemotas = remote.obtenerNotificacionesRemotas(0L)

                _productos.value = productosRemotos
                _museos.value = museosRemotos
                _catalogoGeneral.value = catalogoRemoto
                _notificaciones.value = notifRemotas
                _backendConectado.value = true
                _estadoBackend.value = "Conectado al API Gateway (:8080)"
            } catch (e: Exception) {
                _backendConectado.value = false
                _estadoBackend.value = "Error de conexión con API Gateway"
                _errorBackend.value = e.message ?: "No se pudo conectar con Spring Cloud Gateway"
                if (_productos.value.isEmpty()) {
                    _productos.value = repository.obtenerProductos()
                }
                if (_notificaciones.value.isEmpty()) {
                    _notificaciones.value = repository.obtenerNotificaciones(0)
                }
            }
        }
    }

    fun cargarObrasExternas(consulta: String = "latin america") {
        _cargandoObrasExternas.value = true
        _errorObrasExternas.value = null
        viewModelScope.launch {
            try {
                val obras = remote.obtenerObrasExternas(consulta)
                _obrasExternas.value = obras
            } catch (e: Exception) {
                _errorObrasExternas.value = e.message ?: "No se pudo conectar con Art Institute API"
            } finally {
                _cargandoObrasExternas.value = false
            }
        }
    }

    fun cargarTasasDeCambio() {
        viewModelScope.launch {
            try {
                val rates = remote.obtenerTasasDeCambio()
                if (rates.isNotEmpty()) {
                    _tasasCambio.value = rates
                }
            } catch (_: Exception) {
                // Mantiene las tasas por defecto si la API externa falla
            }
        }
    }

    fun setMonedaSeleccionada(moneda: String) {
        _monedaSeleccionada.value = moneda
    }

    fun formatearPrecio(montoUsd: Double): String {
        val moneda = _monedaSeleccionada.value
        val tasa = _tasasCambio.value[moneda] ?: 1.0
        val convertido = montoUsd * tasa
        return when (moneda) {
            "CLP", "COP", "ARS" -> "$moneda ${convertido.roundToInt()}"
            else -> "$moneda ${String.format(Locale.US, "%.2f", convertido)}"
        }
    }

    fun navegarA(pantalla: Screen) {
        if (_currentScreen.value != pantalla) {
            _screenHistory.add(_currentScreen.value)
            _currentScreen.value = pantalla
        }
    }

    fun navegarAtras() {
        if (_screenHistory.isNotEmpty()) {
            _currentScreen.value = _screenHistory.removeAt(_screenHistory.size - 1)
        } else {
            _currentScreen.value = if (_usuarioActivo.value != null) Screen.DASHBOARD else Screen.BIENVENIDA
        }
    }

    // ==========================================
    // AUTENTICACIÓN Y CRUD USUARIOS (ms-usuarios vía API Gateway)
    // ==========================================

    fun login(email: String, pass: String, onResultado: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            var user: Usuario? = null
            try {
                user = remote.loginRemoto(email, pass)
                _backendConectado.value = true
                _estadoBackend.value = "Conectado al API Gateway (:8080)"
            } catch (_: Exception) {
                _backendConectado.value = false
                user = repository.login(email, pass)
            }
            if (user != null) {
                establecerSesion(user)
                onResultado(true, "Bienvenido/a, ${user.nombre}")
            } else {
                onResultado(false, "Credenciales incorrectas. Verifique correo y contraseña.")
            }
        }
    }

    fun loginRapido(rol: Rol) {
        viewModelScope.launch {
            val emailRol = when (rol) {
                Rol.ADMINISTRADOR -> "admin@museo.org"
                Rol.INVESTIGADOR -> "investigador@museo.org"
                Rol.CLIENTE -> "maria@email.com"
            }
            val passRol = when (rol) {
                Rol.ADMINISTRADOR -> "admin123"
                Rol.INVESTIGADOR -> "inves123"
                Rol.CLIENTE -> "cliente123"
            }
            val user = try {
                val u = remote.loginRemoto(emailRol, passRol)
                _backendConectado.value = true
                _estadoBackend.value = "Conectado al API Gateway (:8080)"
                u
            } catch (_: Exception) {
                repository.obtenerUsuarioPorRol(rol)
            }
            if (user != null) {
                establecerSesion(user)
            }
        }
    }

    fun registrar(nombre: String, email: String, pass: String, avatarUri: String, onResultado: (Boolean, String) -> Unit) {
        registrarCompleto(
            nombre = nombre,
            email = email,
            telefono = "+56 9 0000 0000",
            pais = "Chile",
            ciudad = "Santiago",
            direccion = "Dirección por definir",
            pass = pass,
            confirmPass = pass,
            rol = Rol.CLIENTE,
            avatarUri = avatarUri,
            aceptaTerminos = true,
            onResultado = onResultado
        )
    }

    fun validarRegistro(
        nombre: String,
        email: String,
        telefono: String,
        pais: String,
        ciudad: String,
        direccion: String,
        pass: String,
        confirmPass: String,
        aceptaTerminos: Boolean
    ): String? {
        if (nombre.trim().length < 3) return "Ingresa tu nombre completo (mínimo 3 caracteres)."
        if (!EMAIL_REGEX.matches(email.trim())) return "El formato del correo electrónico no es válido."
        if (telefono.filter { it.isDigit() }.length < 7) return "Ingresa un teléfono válido (mínimo 7 dígitos)."
        if (pais.isBlank() || ciudad.isBlank()) return "País y ciudad son obligatorios."
        if (direccion.trim().length < 5) return "Ingresa una dirección válida (mínimo 5 caracteres)."
        if (pass.length < 6) return "La contraseña debe tener al menos 6 caracteres."
        if (pass != confirmPass) return "Las contraseñas no coinciden."
        if (!aceptaTerminos) return "Debes aceptar los términos y condiciones."
        return null
    }

    fun registrarCompleto(
        nombre: String,
        email: String,
        telefono: String,
        pais: String,
        ciudad: String,
        direccion: String,
        pass: String,
        confirmPass: String,
        rol: Rol,
        avatarUri: String,
        aceptaTerminos: Boolean,
        onResultado: (Boolean, String) -> Unit
    ) {
        val errorValidacion = validarRegistro(nombre, email, telefono, pais, ciudad, direccion, pass, confirmPass, aceptaTerminos)
        if (errorValidacion != null) {
            onResultado(false, errorValidacion)
            return
        }

        val nuevoUsuario = Usuario(
            nombre = nombre.trim(),
            email = email.trim(),
            password = pass,
            avatarUri = avatarUri,
            rol = rol,
            telefono = telefono.trim(),
            pais = pais.trim(),
            ciudad = ciudad.trim(),
            direccion = direccion.trim()
        )

        viewModelScope.launch {
            try {
                val creadoRemoto = remote.registrarRemoto(nuevoUsuario)
                _backendConectado.value = true
                _estadoBackend.value = "Conectado al API Gateway (:8080)"
                establecerSesion(creadoRemoto)
                onResultado(true, "Registro exitoso en PostgreSQL. ¡Bienvenido/a, ${creadoRemoto.nombre}!")
            } catch (e: Exception) {
                try {
                    if (repository.existeCorreo(email)) {
                        onResultado(false, "El correo ya se encuentra registrado.")
                        return@launch
                    }
                    val nuevoLocal = repository.registrarUsuario(
                        nombre = nombre,
                        email = email,
                        pass = pass,
                        avatar = avatarUri,
                        rol = rol,
                        telefono = telefono,
                        pais = pais,
                        ciudad = ciudad,
                        direccion = direccion
                    )
                    establecerSesion(nuevoLocal)
                    onResultado(true, "Registro exitoso. ¡Bienvenido/a, ${nuevoLocal.nombre}!")
                } catch (_: Exception) {
                    onResultado(false, "No se pudo completar el registro.")
                }
            }
        }
    }

    private fun establecerSesion(user: Usuario) {
        _usuarioActivo.value = user
        if (user.pais.isNotBlank()) {
            _paisEnvio.value = user.pais
        }
        recargarDatosUsuario(user.id)
        _currentScreen.value = Screen.DASHBOARD
    }

    fun cerrarSesion() {
        _usuarioActivo.value = null
        _screenHistory.clear()
        _carrito.value = emptyList()
        _ultimaBoletaGenerada.value = null
        _filtroUsuarioBoletaId.value = null
        _currentScreen.value = Screen.BIENVENIDA
    }

    fun recargarDatosUsuario(userId: Long) {
        viewModelScope.launch {
            val esAdmin = _usuarioActivo.value?.rol == Rol.ADMINISTRADOR
            try {
                val museosRemotos = remote.obtenerMuseosRemotos()
                val favoritosLocales = repository.obtenerFavoritos(userId).map { it.id }.toSet()
                _museos.value = museosRemotos.map { it.copy(esFavorito = favoritosLocales.contains(it.id)) }
                _favoritos.value = _museos.value.filter { it.esFavorito }
                _catalogoGeneral.value = remote.obtenerCatalogoRemoto()
                _productos.value = remote.obtenerProductosRemotos()
                _solicitudes.value = remote.obtenerPedidosRemotos(userId, esAdmin)
                _boletas.value = remote.obtenerBoletasRemotas(if (esAdmin) null else userId)
                _notificaciones.value = remote.obtenerNotificacionesRemotas(userId)
                if (esAdmin) {
                    _usuariosRegistrados.value = remote.listarUsuariosRemotos()
                }
                _backendConectado.value = true
                _estadoBackend.value = "Conectado al API Gateway (:8080)"
            } catch (_: Exception) {
                _backendConectado.value = false
                _museos.value = repository.obtenerMuseos(userId)
                _favoritos.value = repository.obtenerFavoritos(userId)
                _solicitudes.value = repository.obtenerSolicitudes(userId, esAdmin)
                _boletas.value = repository.obtenerBoletas(userId, esAdmin)
                _notificaciones.value = repository.obtenerNotificaciones(userId)
                if (esAdmin) {
                    _usuariosRegistrados.value = repository.obtenerTodosLosUsuarios()
                }
            }
            _historialQr.value = repository.obtenerHistorialQr(userId)
        }
    }

    fun crearUsuarioAdmin(usuario: Usuario, onResultado: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            try {
                val creado = remote.crearUsuarioRemoto(usuario)
                _usuariosRegistrados.value = _usuariosRegistrados.value + creado
                onResultado(true, "Usuario creado en ms-usuarios.")
            } catch (e: Exception) {
                onResultado(false, e.message ?: "Error al crear usuario")
            }
        }
    }

    fun eliminarUsuario(userId: Long, onResultado: (Boolean, String) -> Unit = { _, _ -> }) {
        viewModelScope.launch {
            try {
                remote.eliminarUsuarioRemoto(userId)
                _usuariosRegistrados.value = _usuariosRegistrados.value.filterNot { it.id == userId }
                onResultado(true, "Usuario eliminado correctamente.")
            } catch (e: Exception) {
                onResultado(false, e.message ?: "Error al eliminar usuario")
            }
        }
    }

    fun actualizarAvatarUsuario(uri: String) {
        val user = _usuarioActivo.value ?: return
        val modificado = user.copy(avatarUri = uri)
        _usuarioActivo.value = modificado
        viewModelScope.launch {
            try {
                _usuarioActivo.value = remote.actualizarUsuarioRemoto(modificado)
            } catch (_: Exception) {
                repository.actualizarPerfil(modificado)
            }
        }
    }

    fun actualizarDatosPerfil(
        nombre: String,
        email: String,
        telefono: String,
        pais: String,
        ciudad: String,
        direccion: String,
        onResultado: (Boolean, String) -> Unit
    ) {
        val user = _usuarioActivo.value ?: return
        if (nombre.trim().length < 3) {
            onResultado(false, "El nombre debe tener al menos 3 caracteres.")
            return
        }
        if (!EMAIL_REGEX.matches(email.trim())) {
            onResultado(false, "El formato del correo electrónico no es válido.")
            return
        }
        if (direccion.trim().length < 4) {
            onResultado(false, "La dirección debe tener al menos 4 caracteres.")
            return
        }

        viewModelScope.launch {
            val actualizado = user.copy(
                nombre = nombre.trim(),
                email = email.trim(),
                telefono = telefono.trim(),
                pais = pais.trim(),
                ciudad = ciudad.trim(),
                direccion = direccion.trim()
            )
            try {
                val remoto = remote.actualizarUsuarioRemoto(actualizado)
                _usuarioActivo.value = remoto
                _paisEnvio.value = remoto.pais.ifBlank { "Chile" }
                onResultado(true, "Datos personales actualizados correctamente.")
            } catch (_: Exception) {
                if (repository.existeCorreo(email, excluirUserId = user.id)) {
                    onResultado(false, "Ese correo ya pertenece a otra cuenta.")
                    return@launch
                }
                repository.actualizarPerfil(actualizado)
                _usuarioActivo.value = actualizado
                _paisEnvio.value = actualizado.pais.ifBlank { "Chile" }
                onResultado(true, "Datos personales actualizados correctamente.")
            }
        }
    }

    fun cambiarContrasena(
        claveActual: String,
        nuevaClave: String,
        confirmarClave: String,
        onResultado: (Boolean, String) -> Unit
    ) {
        val user = _usuarioActivo.value ?: return
        if (claveActual != user.password) {
            onResultado(false, "La contraseña actual es incorrecta.")
            return
        }
        if (nuevaClave.length < 6) {
            onResultado(false, "La nueva contraseña debe tener al menos 6 caracteres.")
            return
        }
        if (nuevaClave != confirmarClave) {
            onResultado(false, "Las contraseñas nuevas no coinciden.")
            return
        }

        val actualizado = user.copy(password = nuevaClave)
        _usuarioActivo.value = actualizado
        viewModelScope.launch {
            try {
                _usuarioActivo.value = remote.actualizarUsuarioRemoto(actualizado)
            } catch (_: Exception) {
                repository.actualizarPerfil(actualizado)
            }
            onResultado(true, "Contraseña actualizada exitosamente.")
        }
    }

    // ==========================================
    // CRUD MUSEOS Y CATÁLOGO GENERAL (ms-catalogo vía API Gateway)
    // ==========================================

    fun seleccionarMuseo(museo: Museo) {
        _museoSeleccionado.value = museo
        navegarA(Screen.DETALLE_MUSEO)
    }

    fun setFiltroPaisMapa(pais: String) {
        _filtroPaisMapa.value = pais
    }

    fun toggleFavorito(museo: Museo) {
        val user = _usuarioActivo.value ?: return
        viewModelScope.launch {
            repository.toggleFavorito(user.id, museo.id)
            recargarDatosUsuario(user.id)
            if (_museoSeleccionado.value?.id == museo.id) {
                _museoSeleccionado.value = _museoSeleccionado.value?.copy(esFavorito = !museo.esFavorito)
            }
        }
    }

    fun crearMuseo(museo: Museo, onResultado: (Boolean, String) -> Unit = { _, _ -> }) {
        viewModelScope.launch {
            try {
                val creado = remote.crearMuseoRemoto(museo)
                _museos.value = _museos.value + creado
                onResultado(true, "Museo creado en PostgreSQL.")
            } catch (e: Exception) {
                onResultado(false, e.message ?: "Error al crear museo")
            }
        }
    }

    fun guardarEdicionMuseo(museo: Museo) {
        viewModelScope.launch {
            try {
                val actualizado = remote.actualizarMuseoRemoto(museo)
                _museoSeleccionado.value = actualizado
                _museos.value = _museos.value.map { if (it.id == actualizado.id) actualizado else it }
            } catch (_: Exception) {
                repository.actualizarMuseo(museo)
                _museoSeleccionado.value = museo
            }
            _usuarioActivo.value?.let { recargarDatosUsuario(it.id) }
        }
    }

    fun eliminarMuseo(museoId: Long, onResultado: (Boolean, String) -> Unit = { _, _ -> }) {
        viewModelScope.launch {
            try {
                remote.eliminarMuseoRemoto(museoId)
                _museos.value = _museos.value.filterNot { it.id == museoId }
                if (_museoSeleccionado.value?.id == museoId) _museoSeleccionado.value = null
                onResultado(true, "Museo eliminado.")
            } catch (e: Exception) {
                onResultado(false, e.message ?: "Error al eliminar museo")
            }
        }
    }

    fun cargarCatalogoGeneral() {
        viewModelScope.launch {
            try {
                _catalogoGeneral.value = remote.obtenerCatalogoRemoto()
            } catch (_: Exception) {
            }
        }
    }

    fun crearCatalogoItem(item: CatalogoItem, onResultado: (Boolean, String) -> Unit = { _, _ -> }) {
        viewModelScope.launch {
            try {
                val creado = remote.crearCatalogoItemRemoto(item)
                _catalogoGeneral.value = _catalogoGeneral.value + creado
                onResultado(true, "Ítem de catálogo creado.")
            } catch (e: Exception) {
                onResultado(false, e.message ?: "Error al crear ítem de catálogo")
            }
        }
    }

    fun actualizarCatalogoItem(item: CatalogoItem, onResultado: (Boolean, String) -> Unit = { _, _ -> }) {
        viewModelScope.launch {
            try {
                val actualizado = remote.actualizarCatalogoItemRemoto(item)
                _catalogoGeneral.value = _catalogoGeneral.value.map { if (it.id == actualizado.id) actualizado else it }
                onResultado(true, "Ítem de catálogo actualizado.")
            } catch (e: Exception) {
                onResultado(false, e.message ?: "Error al actualizar ítem de catálogo")
            }
        }
    }

    fun eliminarCatalogoItem(id: Long, onResultado: (Boolean, String) -> Unit = { _, _ -> }) {
        viewModelScope.launch {
            try {
                remote.eliminarCatalogoItemRemoto(id)
                _catalogoGeneral.value = _catalogoGeneral.value.filterNot { it.id == id }
                onResultado(true, "Ítem de catálogo eliminado.")
            } catch (e: Exception) {
                onResultado(false, e.message ?: "Error al eliminar ítem de catálogo")
            }
        }
    }

    // ==========================================
    // CRUD PRODUCTOS (ms-productos) + CARRITO Y BOLETA
    // ==========================================

    fun setFiltroCategoriaCatalogo(cat: String) {
        _filtroCategoriaCatalogo.value = cat
    }

    fun setBusquedaCatalogo(query: String) {
        _busquedaCatalogo.value = query
    }

    fun seleccionarProducto(producto: Producto) {
        _productoSeleccionado.value = producto
        navegarA(Screen.DETALLE_PRODUCTO)
    }

    fun crearProducto(producto: Producto, onResultado: (Boolean, String) -> Unit = { _, _ -> }) {
        viewModelScope.launch {
            try {
                val creado = remote.crearProductoRemoto(producto)
                _productos.value = _productos.value + creado
                onResultado(true, "Producto creado en PostgreSQL.")
            } catch (e: Exception) {
                onResultado(false, e.message ?: "Error al crear producto")
            }
        }
    }

    fun actualizarProducto(producto: Producto, onResultado: (Boolean, String) -> Unit = { _, _ -> }) {
        viewModelScope.launch {
            try {
                val actualizado = remote.actualizarProductoRemoto(producto)
                _productos.value = _productos.value.map { if (it.id == actualizado.id) actualizado else it }
                if (_productoSeleccionado.value?.id == actualizado.id) _productoSeleccionado.value = actualizado
                onResultado(true, "Producto actualizado.")
            } catch (e: Exception) {
                onResultado(false, e.message ?: "Error al actualizar producto")
            }
        }
    }

    fun eliminarProducto(productoId: Long, onResultado: (Boolean, String) -> Unit = { _, _ -> }) {
        viewModelScope.launch {
            try {
                remote.eliminarProductoRemoto(productoId)
                _productos.value = _productos.value.filterNot { it.id == productoId }
                if (_productoSeleccionado.value?.id == productoId) _productoSeleccionado.value = null
                onResultado(true, "Producto eliminado.")
            } catch (e: Exception) {
                onResultado(false, e.message ?: "Error al eliminar producto")
            }
        }
    }

    fun agregarAlCarrito(producto: Producto, cantidad: Int = 1) {
        val actual = _carrito.value.toMutableList()
        val index = actual.indexOfFirst { it.producto.id == producto.id }
        if (index >= 0) {
            actual[index] = actual[index].copy(cantidad = actual[index].cantidad + cantidad)
        } else {
            actual.add(ItemCarrito(producto, cantidad))
        }
        _carrito.value = actual
    }

    fun modificarCantidadCarrito(productoId: Long, delta: Int) {
        val actual = _carrito.value.toMutableList()
        val index = actual.indexOfFirst { it.producto.id == productoId }
        if (index >= 0) {
            val nuevaCantidad = actual[index].cantidad + delta
            if (nuevaCantidad > 0) {
                actual[index] = actual[index].copy(cantidad = nuevaCantidad)
            } else {
                actual.removeAt(index)
            }
            _carrito.value = actual
        }
    }

    fun eliminarDelCarrito(productoId: Long) {
        _carrito.value = _carrito.value.filter { it.producto.id != productoId }
    }

    fun setPaisEnvio(pais: String) {
        _paisEnvio.value = pais
    }

    fun setTipoEnvio(tipo: String) {
        _tipoEnvio.value = tipo
    }

    fun calcularCostoEnvio(): Double {
        val todosCursos = _carrito.value.all { it.producto.esCurso }
        if (todosCursos || _carrito.value.isEmpty()) return 0.0

        val esExpress = _tipoEnvio.value.contains("Express")
        return when (_paisEnvio.value) {
            "Chile" -> if (esExpress) 8.0 else 4.0
            "Colombia", "Perú", "Argentina" -> if (esExpress) 16.0 else 10.0
            "México", "España" -> if (esExpress) 24.0 else 12.0
            else -> if (esExpress) 28.0 else 15.0
        }
    }

    fun confirmarPedido(onResultado: (Boolean, String) -> Unit) {
        val user = _usuarioActivo.value ?: return
        val dir = user.direccion.ifBlank { "${user.ciudad}, ${_paisEnvio.value}" }
        confirmarPagoYGenerarBoleta("Tarjeta de Crédito", dir) { exito, mensaje, _ ->
            onResultado(exito, mensaje)
        }
    }

    fun confirmarPagoYGenerarBoleta(
        metodoPago: String,
        direccionEnvio: String,
        onResultado: (Boolean, String, Boleta?) -> Unit
    ) {
        val user = _usuarioActivo.value ?: return
        val items = _carrito.value
        if (items.isEmpty()) {
            onResultado(false, "El carrito se encuentra vacío.", null)
            return
        }
        val dirLimpia = direccionEnvio.trim().ifBlank { "${user.ciudad}, ${_paisEnvio.value}" }

        val subtotal = items.sumOf { it.producto.precioUsd * it.cantidad }
        val costoEnvio = calcularCostoEnvio()
        val total = subtotal + costoEnvio
        val iva = ((total * 0.19) * 100.0).roundToInt() / 100.0

        val ahora = Date()
        val fecha = SimpleDateFormat("dd MMM yyyy", Locale.forLanguageTag("es-ES")).format(ahora)
        val fechaHora = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(ahora)
        val numeroAleatorio = (10000..99999).random()
        val codOrden = "#2026-$numeroAleatorio"
        val folioBoleta = "BOL-2026-0$numeroAleatorio"
        val resumen = items.joinToString(", ") { "${it.cantidad}x ${it.producto.titulo}" }

        val nuevaSolicitud = Solicitud(
            codigoOrden = codOrden,
            userId = user.id,
            userName = user.nombre,
            fecha = fecha,
            itemsResumen = "${items.size} producto(s): $resumen",
            subtotal = subtotal,
            costoEnvio = costoEnvio,
            total = total,
            paisDestino = _paisEnvio.value,
            tipoEnvio = _tipoEnvio.value,
            estado = "Confirmado",
            direccionEnvio = dirLimpia,
            metodoPago = metodoPago,
            boletaFolio = folioBoleta
        )

        val nuevaBoleta = Boleta(
            folio = folioBoleta,
            codigoOrden = codOrden,
            userId = user.id,
            userName = user.nombre,
            userEmail = user.email,
            direccionEnvio = dirLimpia,
            fechaHora = fechaHora,
            metodoPago = metodoPago,
            itemsResumen = resumen,
            subtotal = subtotal,
            costoEnvio = costoEnvio,
            impuestoIva = iva,
            total = total,
            estadoPago = "Pago Aprobado"
        )

        viewModelScope.launch {
            var boletaFinal = nuevaBoleta
            try {
                val resp = remote.crearPedidoConBoletaRemoto(
                    CrearPedidoPayload(
                        userId = user.id,
                        userName = user.nombre,
                        userEmail = user.email,
                        direccionEnvio = dirLimpia,
                        paisDestino = _paisEnvio.value,
                        tipoEnvio = _tipoEnvio.value,
                        metodoPago = metodoPago,
                        itemsResumen = resumen,
                        subtotal = subtotal,
                        costoEnvio = costoEnvio
                    )
                )
                boletaFinal = resp.boleta
            } catch (_: Exception) {
                repository.crearSolicitudYBoleta(nuevaSolicitud, nuevaBoleta)
            }

            _carrito.value = emptyList()
            _ultimaBoletaGenerada.value = boletaFinal
            recargarDatosUsuario(user.id)
            onResultado(true, "¡Pago aprobado! Boleta ${boletaFinal.folio} emitida.", boletaFinal)
        }
    }

    fun limpiarUltimaBoleta() {
        _ultimaBoletaGenerada.value = null
    }

    // ==========================================
    // SOLICITUDES, BOLETAS Y NOTIFICACIONES
    // ==========================================

    fun setTabHistorial(index: Int) {
        _tabHistorialSeleccionada.value = index
    }

    fun setFiltroEstadoSolicitud(estado: String) {
        _filtroEstadoSolicitud.value = estado
    }

    fun setFiltroUsuarioBoleta(userId: Long?) {
        _filtroUsuarioBoletaId.value = userId
    }

    fun obtenerBoletasFiltradas(): List<Boleta> {
        val todas = _boletas.value
        val filtroUser = _filtroUsuarioBoletaId.value
        return if (filtroUser == null) todas else todas.filter { it.userId == filtroUser }
    }

    fun actualizarEstadoSolicitud(solicitudId: Long, nuevoEstado: String) {
        viewModelScope.launch {
            try {
                remote.actualizarEstadoPedidoRemoto(solicitudId, nuevoEstado)
            } catch (_: Exception) {
                repository.actualizarEstadoSolicitud(solicitudId, nuevoEstado)
            }
            _usuarioActivo.value?.let { recargarDatosUsuario(it.id) }
        }
    }

    fun setFiltroNotificaciones(cat: String) {
        _filtroNotificaciones.value = cat
    }

    fun agregarNotificacionPrueba(titulo: String, desc: String, categoria: String) {
        viewModelScope.launch {
            val nueva = Notificacion(
                userId = 0,
                titulo = titulo,
                descripcion = desc,
                categoria = categoria,
                tiempoRelativo = "Ahora",
                pantallaDestino = "INICIO"
            )
            try {
                remote.crearNotificacionRemota(nueva)
            } catch (_: Exception) {
                repository.agregarNotificacion(nueva)
            }
            _usuarioActivo.value?.let { recargarDatosUsuario(it.id) }
        }
    }

    // ==========================================
    // ESCÁNER Y LECTURA QR
    // ==========================================

    fun procesarTextoQr(textoCrudo: String) {
        val user = _usuarioActivo.value ?: return
        val fecha = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())

        val resultado: QrResultado = try {
            val json = Gson().fromJson(textoCrudo, JsonObject::class.java)
            val tipo = json.get("tipo")?.asString ?: "Museo"
            val tit = json.get("titulo")?.asString ?: "Elemento Identificado"
            val desc = json.get("descripcion")?.asString ?: "Información obtenida mediante escaneo."
            val refId = json.get("id")?.asLong ?: 1L
            val url = json.get("url")?.asString ?: ""
            val sub = json.get("subtitulo")?.asString ?: "Museo de los Museos"
            QrResultado(
                codigo = textoCrudo.take(25) + "...",
                titulo = tit,
                tipo = tipo,
                subtitulo = sub,
                descripcion = desc,
                idReferencia = refId,
                urlExterna = url
            )
        } catch (e: Exception) {
            QrResultado(
                codigo = textoCrudo,
                titulo = "El Arte Colonial en Iberoamérica",
                tipo = "Publicación",
                subtitulo = "Libro de difusión cultural",
                descripcion = "Libro digital sobre la historia del arte colonial en la región iberoamericana y su preservación.",
                idReferencia = 2L,
                urlExterna = "https://museocolonial.gov.co/"
            )
        }

        _qrResultado.value = resultado
        viewModelScope.launch {
            repository.guardarHistorialQr(user.id, resultado.codigo, resultado.titulo, resultado.tipo, fecha)
            _historialQr.value = repository.obtenerHistorialQr(user.id)
            navegarA(Screen.RESULTADO_QR)
        }
    }

    fun simularQrEjemplo(tipo: String) {
        when (tipo) {
            "Museo" -> procesarTextoQr("""{"tipo":"Museo","titulo":"Museo Nacional de Arte Colonial","subtitulo":"Bogotá, Colombia","descripcion":"Colecciones patrimoniales coloniales de Iberoamérica.","id":1,"url":"https://museocolonial.gov.co/"}""")
            "Curso" -> procesarTextoQr("""{"tipo":"Curso","titulo":"Curso de Curaduría Virtual","subtitulo":"Aprende con expertos","descripcion":"Diseño de exhibiciones interactivas y museografía digital.","id":1,"url":""}""")
            else -> procesarTextoQr("""{"tipo":"Publicación","titulo":"El Arte Colonial en Iberoamérica","subtitulo":"Museo de los Museos","descripcion":"Libro digital sobre la historia del arte colonial en la región iberoamericana.","id":2,"url":"https://museocolonial.gov.co/"}""")
        }
    }
}
