package com.museo.museos.MuseoTest

import com.museo.museos.data.model.*
import com.museo.museos.data.remote.*
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import org.junit.Test

class ModelsAndDtosTest {

    // --- Rol (4 tests) ---
    @Test fun rol_administrador_tieneTituloYDescripcion() {
        Rol.ADMINISTRADOR.titulo shouldBe "Administrador"
        Rol.ADMINISTRADOR.descripcion shouldNotBe ""
    }
    @Test fun rol_investigador_tieneTituloYDescripcion() {
        Rol.INVESTIGADOR.titulo shouldBe "Investigador"
        Rol.INVESTIGADOR.descripcion shouldNotBe ""
    }
    @Test fun rol_cliente_tieneTituloYDescripcion() {
        Rol.CLIENTE.titulo shouldBe "Cliente"
        Rol.CLIENTE.descripcion shouldNotBe ""
    }
    @Test fun rol_values_contieneTresRoles() {
        Rol.entries.size shouldBe 3
    }

    // --- Usuario (6 tests) ---
    @Test fun usuario_valoresPorDefecto_sonConsistentes() {
        val u = Usuario(1L, "Ana", "ana@museo.org", "123456")
        u.avatarUri shouldBe ""
        u.rol shouldBe Rol.CLIENTE
        u.pais shouldBe "Chile"
        u.ciudad shouldBe "Santiago"
    }
    @Test fun usuario_copy_modificaSoloCamposIndicados() {
        val u = Usuario(1L, "Ana", "ana@museo.org", "123456")
        val editado = u.copy(nombre = "Ana Editada", rol = Rol.ADMINISTRADOR)
        editado.nombre shouldBe "Ana Editada"
        editado.rol shouldBe Rol.ADMINISTRADOR
        editado.email shouldBe "ana@museo.org"
    }
    @Test fun usuario_equalsYHashCode_funcionanCorrectamente() {
        val u1 = Usuario(1L, "Ana", "ana@museo.org", "123456")
        val u2 = Usuario(1L, "Ana", "ana@museo.org", "123456")
        u1 shouldBe u2
        u1.hashCode() shouldBe u2.hashCode()
    }
    @Test fun usuario_conDireccionYTelefono_conservaDatos() {
        val u = Usuario(2L, "Luis", "luis@museo.org", "clave1", "av1", Rol.INVESTIGADOR, "+56911112222", "Perú", "Lima", "Av. Arequipa 100")
        u.telefono shouldBe "+56911112222"
        u.pais shouldBe "Perú"
        u.ciudad shouldBe "Lima"
        u.direccion shouldBe "Av. Arequipa 100"
    }
    @Test fun usuario_toString_contieneNombreYCorreo() {
        val u = Usuario(1L, "Carlos", "carlos@museo.org", "pass")
        u.toString().contains("Carlos") shouldBe true
        u.toString().contains("carlos@museo.org") shouldBe true
    }
    @Test fun usuario_destructuring_funciona() {
        val u = Usuario(5L, "Eva", "eva@museo.org", "clave")
        val (id, nombre, email) = u
        id shouldBe 5L
        nombre shouldBe "Eva"
        email shouldBe "eva@museo.org"
    }

    // --- Museo (5 tests) ---
    @Test fun museo_valoresPorDefecto_estaPublicadoYNoFavorito() {
        val m = Museo(1L, "Prado", "España", "Madrid", "Desc", "Arte", 4.9, 100, "url", 40.4, -3.6)
        m.esFavorito shouldBe false
        m.estaPublicado shouldBe true
    }
    @Test fun museo_copy_cambiaFavorito() {
        val m = Museo(1L, "Prado", "España", "Madrid", "Desc", "Arte", 4.9, 100, "url", 40.4, -3.6)
        m.copy(esFavorito = true).esFavorito shouldBe true
    }
    @Test fun museo_coordenadas_seAlmacenanConPrecision() {
        val m = Museo(2L, "Larco", "Perú", "Lima", "Desc", "Arqueología", 4.8, 50, "", -12.0722, -77.0706)
        m.latitud shouldBe -12.0722
        m.longitud shouldBe -77.0706
    }
    @Test fun museo_equals_comparaPorValor() {
        val m1 = Museo(1L, "MNBA", "Chile", "Santiago", "Desc", "Arte", 4.6, 10, "", -33.4, -70.6)
        val m2 = m1.copy()
        m1 shouldBe m2
    }
    @Test fun museo_publicadoFalse_seRespeta() {
        val m = Museo(1L, "Borrador", "Chile", "Santiago", "Desc", "Arte", 4.0, 0, "", 0.0, 0.0, estaPublicado = false)
        m.estaPublicado shouldBe false
    }

    // --- CatalogoItem (5 tests) ---
    @Test fun catalogoItem_valoresPorDefecto_sonCorrectos() {
        val item = CatalogoItem(titulo = "Archivo", descripcion = "Desc")
        item.id shouldBe 0L
        item.tipo shouldBe "Colección"
        item.museoId shouldBe 1L
        item.paisOrigen shouldBe "Chile"
        item.activo shouldBe true
    }
    @Test fun catalogoItem_copy_actualizaCampos() {
        val item = CatalogoItem(1L, "Archivo", "Desc", "Exposición", 2L, "México", true)
        val mod = item.copy(titulo = "Nuevo", activo = false)
        mod.titulo shouldBe "Nuevo"
        mod.activo shouldBe false
        mod.paisOrigen shouldBe "México"
    }
    @Test fun catalogoItem_equals_comparaPropiedades() {
        val a = CatalogoItem(1L, "A", "B")
        val b = CatalogoItem(1L, "A", "B")
        a shouldBe b
    }
    @Test fun catalogoItem_hashCode_coincideEnIguales() {
        val a = CatalogoItem(1L, "A", "B")
        val b = CatalogoItem(1L, "A", "B")
        a.hashCode() shouldBe b.hashCode()
    }
    @Test fun catalogoItem_toString_incluyeTitulo() {
        CatalogoItem(1L, "Virreinal", "Desc").toString().contains("Virreinal") shouldBe true
    }

    // --- Producto y ItemCarrito (6 tests) ---
    @Test fun producto_defaultRating_es4Punto7() {
        val p = Producto(1L, "Libro", "Desc", "Libros", 25.0, 10, false)
        p.rating shouldBe 4.7
    }
    @Test fun producto_esCursoTrue_seConserva() {
        val p = Producto(2L, "Curso", "Desc", "Cursos", 49.0, 99, true, 4.9)
        p.esCurso shouldBe true
        p.rating shouldBe 4.9
    }
    @Test fun producto_copy_actualizaPrecioYStock() {
        val p = Producto(1L, "Libro", "Desc", "Libros", 25.0, 10, false)
        val mod = p.copy(precioUsd = 30.0, stock = 5)
        mod.precioUsd shouldBe 30.0
        mod.stock shouldBe 5
    }
    @Test fun itemCarrito_cantidadPorDefecto_esUno() {
        val p = Producto(1L, "Libro", "Desc", "Libros", 25.0, 10, false)
        val item = ItemCarrito(p)
        item.cantidad shouldBe 1
    }
    @Test fun itemCarrito_copy_incrementaCantidad() {
        val p = Producto(1L, "Libro", "Desc", "Libros", 25.0, 10, false)
        val item = ItemCarrito(p, 2).copy(cantidad = 5)
        item.cantidad shouldBe 5
    }
    @Test fun itemCarrito_calculoSubtotal_manual() {
        val p = Producto(1L, "Libro", "Desc", "Libros", 15.5, 10, false)
        val item = ItemCarrito(p, 3)
        (item.producto.precioUsd * item.cantidad) shouldBe 46.5
    }

    // --- Solicitud y Boleta (8 tests) ---
    @Test fun solicitud_defaults_metodoPagoYDireccion() {
        val s = Solicitud(1L, "#1", 1L, "Ana", "Hoy", "1x Libro", 20.0, 4.0, 24.0, "Chile", "Estándar", "Confirmado")
        s.direccionEnvio shouldBe ""
        s.metodoPago shouldBe "Tarjeta de Crédito"
        s.boletaFolio shouldBe ""
    }
    @Test fun solicitud_copy_cambiaEstado() {
        val s = Solicitud(1L, "#1", 1L, "Ana", "Hoy", "1x Libro", 20.0, 4.0, 24.0, "Chile", "Estándar", "Pendiente")
        s.copy(estado = "Entregado").estado shouldBe "Entregado"
    }
    @Test fun boleta_estadoPagoPorDefecto_esPagoAprobado() {
        val b = Boleta(1L, "BOL-1", "#1", 1L, "Ana", "a@b.cl", "Dir", "Hoy", "WebPay", "Item", 10.0, 0.0, 1.9, 10.0)
        b.estadoPago shouldBe "Pago Aprobado"
    }
    @Test fun boleta_equalsYCopy_funcionan() {
        val b1 = Boleta(1L, "BOL-1", "#1", 1L, "Ana", "a@b.cl", "Dir", "Hoy", "WebPay", "Item", 10.0, 0.0, 1.9, 10.0)
        val b2 = b1.copy(folio = "BOL-2")
        b2.folio shouldBe "BOL-2"
        b1.folio shouldBe "BOL-1"
    }
    @Test fun notificacion_leidaPorDefecto_esFalse() {
        val n = Notificacion(1L, 0L, "Tit", "Desc", "Exhibiciones", "Ahora", "MAPA")
        n.leida shouldBe false
    }
    @Test fun notificacion_copy_marcaLeida() {
        val n = Notificacion(1L, 0L, "Tit", "Desc", "Exhibiciones", "Ahora", "MAPA")
        n.copy(leida = true).leida shouldBe true
    }
    @Test fun historialLecturaQr_campos_sonCorrectos() {
        val h = HistorialLecturaQr(1L, 3L, "QR-1", "Museo", "Museo", "Hoy")
        h.userId shouldBe 3L
        h.codigo shouldBe "QR-1"
    }
    @Test fun qrResultado_defaultUrlExterna_esVacia() {
        val q = QrResultado("COD", "Tit", "Tipo", "Sub", "Desc", 1L)
        q.urlExterna shouldBe ""
    }

    // --- CampoFormulario y ExternalModels (7 tests) ---
    @Test fun campoFormulario_defaults_sonCorrectos() {
        val c = CampoFormulario("Ana")
        c.valor shouldBe "Ana"
        c.error shouldBe null
        c.esValido shouldBe true
    }
    @Test fun campoFormulario_conError_noEsValido() {
        val c = CampoFormulario("x", error = "Inválido")
        c.error shouldBe "Inválido"
        c.esValido shouldBe false
    }
    @Test fun obraExterna_defaults_sonValoresPorDefecto() {
        val o = ObraExterna(1, "Obra")
        o.artistDisplay shouldBe "Artista desconocido"
        o.dateDisplay shouldBe "S/F"
        o.placeOfOrigin shouldBe "Internacional"
        o.artworkType shouldBe "Obra de arte"
    }
    @Test fun obraExterna_completa_conservaDatos() {
        val o = ObraExterna(10, "Sol", "Miró", "1940", "España", "Pintura")
        o.artistDisplay shouldBe "Miró"
        o.placeOfOrigin shouldBe "España"
    }
    @Test fun articResponse_defaultData_esListaVacia() {
        ArticResponse().data shouldBe emptyList()
    }
    @Test fun exchangeRateResponse_defaults_sonCorrectos() {
        val r = ExchangeRateResponse()
        r.result shouldBe ""
        r.baseCode shouldBe "USD"
        r.rates shouldBe emptyMap()
    }
    @Test fun exchangeRateResponse_conTasas_conservaValores() {
        val r = ExchangeRateResponse("success", "USD", mapOf("CLP" to 950.0))
        r.rates["CLP"] shouldBe 950.0
    }

    // --- DTOs de SpringBootApiService (14 tests) ---
    @Test fun loginPayload_campos() {
        val p = LoginPayload("a@b.cl", "123")
        p.email shouldBe "a@b.cl"
        p.password shouldBe "123"
    }
    @Test fun registroPayload_defaults() {
        val p = RegistroPayload("Ana", "a@b.cl", "123456")
        p.rol shouldBe "CLIENTE"
        p.pais shouldBe "Chile"
        p.ciudad shouldBe "Santiago"
    }
    @Test fun registroPayload_copy() {
        val p = RegistroPayload("Ana", "a@b.cl", "123456").copy(rol = "INVESTIGADOR")
        p.rol shouldBe "INVESTIGADOR"
    }
    @Test fun actualizarUsuarioPayload_campos() {
        val p = ActualizarUsuarioPayload("Ana", "a@b.cl", "123", "av", "ADMIN", "1234", "Chile", "Santiago", "Dir")
        p.rol shouldBe "ADMIN"
        p.direccion shouldBe "Dir"
    }
    @Test fun actualizarUsuarioPayload_defaultRol() {
        val p = ActualizarUsuarioPayload("Ana", "a@b.cl", "123", "av", telefono = "1234", pais = "Chile", ciudad = "Santiago", direccion = "Dir")
        p.rol shouldBe "CLIENTE"
    }
    @Test fun crearPedidoPayload_campos() {
        val p = CrearPedidoPayload(1L, "Ana", "a@b.cl", "Dir", "Chile", "Express", "Tarjeta", "1x Libro", 35.0, 8.0)
        p.subtotal shouldBe 35.0
        p.costoEnvio shouldBe 8.0
    }
    @Test fun pedidoBoletaApiResponse_campos() {
        val s = Solicitud(1L, "#1", 1L, "Ana", "Hoy", "Item", 10.0, 0.0, 10.0, "Chile", "Estándar", "Confirmado")
        val b = Boleta(1L, "BOL-1", "#1", 1L, "Ana", "a@b.cl", "Dir", "Hoy", "Tarjeta", "Item", 10.0, 0.0, 1.9, 10.0)
        val r = PedidoBoletaApiResponse(s, b)
        r.solicitud.codigoOrden shouldBe "#1"
        r.boleta.folio shouldBe "BOL-1"
    }
    @Test fun estadoPayload_campo() {
        EstadoPayload("Enviado").estado shouldBe "Enviado"
    }
    @Test fun retrofitInstance_baseUrl_apuntaApiGateway() {
        RetrofitInstance.SPRING_BOOT_BASE_URL shouldBe "http://localhost:8080/api/"
    }
    @Test fun retrofitInstance_clientes_noSonNulos() {
        RetrofitInstance.springBootApi shouldNotBe null
        RetrofitInstance.articApi shouldNotBe null
        RetrofitInstance.exchangeApi shouldNotBe null
    }
    @Test fun boleta_valoresNumericos_sonPrecisos() {
        val b = Boleta(1L, "BOL-9", "#9", 2L, "E", "e@m.org", "D", "F", "M", "I", 100.0, 10.0, 20.9, 110.0)
        b.subtotal shouldBe 100.0
        b.costoEnvio shouldBe 10.0
        b.impuestoIva shouldBe 20.9
        b.total shouldBe 110.0
    }
    @Test fun solicitud_toString_contieneCodigoOrden() {
        val s = Solicitud(1L, "#2026-888", 1L, "Ana", "Hoy", "Item", 10.0, 0.0, 10.0, "Chile", "Estándar", "Confirmado")
        s.toString().contains("#2026-888") shouldBe true
    }
    @Test fun museo_toString_contieneNombre() {
        val m = Museo(1L, "MALBA", "Argentina", "Buenos Aires", "D", "Arte", 4.8, 10, "", 0.0, 0.0)
        m.toString().contains("MALBA") shouldBe true
    }
    @Test fun producto_toString_contieneTitulo() {
        val p = Producto(1L, "Fotogrametría", "D", "Cursos", 65.0, 50, true)
        p.toString().contains("Fotogrametría") shouldBe true
    }
}
