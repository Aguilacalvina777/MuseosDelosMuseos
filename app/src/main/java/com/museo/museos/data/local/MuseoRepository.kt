package com.museo.museos.data.local

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import com.museo.museos.data.model.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class MuseoRepository(context: Context) : MuseoLocalDataSource {

    private val dbHelper = MuseoDbHelper.getInstance(context)

    // ==========================================
    // USUARIOS Y AUTENTICACIÓN
    // ==========================================

    override suspend fun login(email: String, pass: String): Usuario? = withContext(Dispatchers.IO) {
        val db = dbHelper.readableDatabase
        val cursor = db.query(
            "usuarios", null,
            "email = ? AND password = ?", arrayOf(email.trim(), pass.trim()),
            null, null, null
        )
        cursor.use {
            if (it.moveToFirst()) mapearUsuario(it) else null
        }
    }

    override suspend fun obtenerUsuarioPorRol(rol: Rol): Usuario? = withContext(Dispatchers.IO) {
        val db = dbHelper.readableDatabase
        val cursor = db.query(
            "usuarios", null,
            "rol = ?", arrayOf(rol.name),
            null, null, null, "1"
        )
        cursor.use {
            if (it.moveToFirst()) mapearUsuario(it) else null
        }
    }

    override suspend fun existeCorreo(email: String, excluirUserId: Long): Boolean = withContext(Dispatchers.IO) {
        val db = dbHelper.readableDatabase
        val cursor = db.query(
            "usuarios", arrayOf("id"),
            "LOWER(email) = LOWER(?) AND id != ?",
            arrayOf(email.trim(), excluirUserId.toString()),
            null, null, null
        )
        cursor.use { it.count > 0 }
    }

    override suspend fun registrarUsuario(
        nombre: String,
        email: String,
        pass: String,
        avatar: String,
        rol: Rol,
        telefono: String,
        pais: String,
        ciudad: String,
        direccion: String
    ): Usuario = withContext(Dispatchers.IO) {
        val db = dbHelper.writableDatabase
        val cv = ContentValues().apply {
            put("nombre", nombre.trim())
            put("email", email.trim())
            put("password", pass.trim())
            put("avatar_uri", avatar)
            put("rol", rol.name)
            put("telefono", telefono.trim())
            put("pais", pais.trim())
            put("ciudad", ciudad.trim())
            put("direccion", direccion.trim())
        }
        val id = db.insertOrThrow("usuarios", null, cv)
        Usuario(
            id = id,
            nombre = nombre.trim(),
            email = email.trim(),
            password = pass.trim(),
            avatarUri = avatar,
            rol = rol,
            telefono = telefono.trim(),
            pais = pais.trim(),
            ciudad = ciudad.trim(),
            direccion = direccion.trim()
        )
    }

    override suspend fun actualizarPerfil(usuario: Usuario) = withContext(Dispatchers.IO) {
        val db = dbHelper.writableDatabase
        val cv = ContentValues().apply {
            put("nombre", usuario.nombre.trim())
            put("email", usuario.email.trim())
            put("password", usuario.password)
            put("avatar_uri", usuario.avatarUri)
            put("telefono", usuario.telefono.trim())
            put("pais", usuario.pais.trim())
            put("ciudad", usuario.ciudad.trim())
            put("direccion", usuario.direccion.trim())
        }
        db.update("usuarios", cv, "id = ?", arrayOf(usuario.id.toString()))
    }

    override suspend fun obtenerTodosLosUsuarios(): List<Usuario> = withContext(Dispatchers.IO) {
        val db = dbHelper.readableDatabase
        val lista = mutableListOf<Usuario>()
        val cursor = db.query("usuarios", null, null, null, null, null, "nombre ASC")
        cursor.use {
            while (it.moveToNext()) {
                lista.add(mapearUsuario(it))
            }
        }
        lista
    }

    // ==========================================
    // MUSEOS Y FAVORITOS
    // ==========================================

    override suspend fun obtenerMuseos(userId: Long): List<Museo> = withContext(Dispatchers.IO) {
        val db = dbHelper.readableDatabase
        val favoritosIds = obtenerFavoritosIds(db, userId)
        val museos = mutableListOf<Museo>()
        val cursor = db.query("museos", null, null, null, null, null, "nombre ASC")
        cursor.use {
            while (it.moveToNext()) {
                val museo = mapearMuseo(it)
                museos.add(museo.copy(esFavorito = favoritosIds.contains(museo.id)))
            }
        }
        museos
    }

    override suspend fun toggleFavorito(userId: Long, museoId: Long): Boolean = withContext(Dispatchers.IO) {
        val db = dbHelper.writableDatabase
        val cursor = db.query("favoritos", null, "user_id = ? AND museo_id = ?",
            arrayOf(userId.toString(), museoId.toString()), null, null, null)
        val existe = cursor.use { it.count > 0 }
        if (existe) {
            db.delete("favoritos", "user_id = ? AND museo_id = ?",
                arrayOf(userId.toString(), museoId.toString()))
            false
        } else {
            val cv = ContentValues().apply {
                put("user_id", userId)
                put("museo_id", museoId)
            }
            db.insert("favoritos", null, cv)
            true
        }
    }

    override suspend fun obtenerFavoritos(userId: Long): List<Museo> = withContext(Dispatchers.IO) {
        val db = dbHelper.readableDatabase
        val sql = """
            SELECT m.* FROM museos m
            INNER JOIN favoritos f ON m.id = f.museo_id
            WHERE f.user_id = ?
            ORDER BY m.nombre ASC
        """.trimIndent()
        val cursor = db.rawQuery(sql, arrayOf(userId.toString()))
        val lista = mutableListOf<Museo>()
        cursor.use {
            while (it.moveToNext()) {
                lista.add(mapearMuseo(it).copy(esFavorito = true))
            }
        }
        lista
    }

    override suspend fun actualizarMuseo(museo: Museo) = withContext(Dispatchers.IO) {
        val db = dbHelper.writableDatabase
        val cv = ContentValues().apply {
            put("nombre", museo.nombre)
            put("pais", museo.pais)
            put("ciudad", museo.ciudad)
            put("descripcion", museo.descripcion)
            put("categoria", museo.categoria)
            put("virtual_url", museo.recorridoVirtualUrl)
            put("latitud", museo.latitud)
            put("longitud", museo.longitud)
            put("publicado", if (museo.estaPublicado) 1 else 0)
        }
        db.update("museos", cv, "id = ?", arrayOf(museo.id.toString()))
    }

    // ==========================================
    // CATÁLOGO DE PRODUCTOS Y CURSOS
    // ==========================================

    override suspend fun obtenerProductos(): List<Producto> = withContext(Dispatchers.IO) {
        val db = dbHelper.readableDatabase
        val lista = mutableListOf<Producto>()
        val cursor = db.query("productos", null, null, null, null, null, "id ASC")
        cursor.use {
            while (it.moveToNext()) {
                lista.add(mapearProducto(it))
            }
        }
        lista
    }

    override suspend fun agregarProducto(p: Producto): Long = withContext(Dispatchers.IO) {
        val db = dbHelper.writableDatabase
        val cv = ContentValues().apply {
            put("titulo", p.titulo)
            put("descripcion", p.descripcion)
            put("categoria", p.categoria)
            put("precio", p.precioUsd)
            put("stock", p.stock)
            put("es_curso", if (p.esCurso) 1 else 0)
            put("rating", p.rating)
        }
        db.insert("productos", null, cv)
    }

    // ==========================================
    // SOLICITUDES Y BOLETAS ELECTRÓNICAS
    // ==========================================

    override suspend fun crearSolicitudYBoleta(sol: Solicitud, boleta: Boleta): Pair<Long, Long> = withContext(Dispatchers.IO) {
        val db = dbHelper.writableDatabase
        db.beginTransaction()
        try {
            val cvSol = ContentValues().apply {
                put("codigo_orden", sol.codigoOrden)
                put("user_id", sol.userId)
                put("user_name", sol.userName)
                put("fecha", sol.fecha)
                put("items_resumen", sol.itemsResumen)
                put("subtotal", sol.subtotal)
                put("costo_envio", sol.costoEnvio)
                put("total", sol.total)
                put("pais_destino", sol.paisDestino)
                put("tipo_envio", sol.tipoEnvio)
                put("estado", sol.estado)
                put("direccion_envio", sol.direccionEnvio)
                put("metodo_pago", sol.metodoPago)
                put("boleta_folio", sol.boletaFolio)
            }
            val solId = db.insert("solicitudes", null, cvSol)

            val cvBol = ContentValues().apply {
                put("folio", boleta.folio)
                put("codigo_orden", boleta.codigoOrden)
                put("user_id", boleta.userId)
                put("user_name", boleta.userName)
                put("user_email", boleta.userEmail)
                put("direccion_envio", boleta.direccionEnvio)
                put("fecha_hora", boleta.fechaHora)
                put("metodo_pago", boleta.metodoPago)
                put("items_resumen", boleta.itemsResumen)
                put("subtotal", boleta.subtotal)
                put("costo_envio", boleta.costoEnvio)
                put("impuesto_iva", boleta.impuestoIva)
                put("total", boleta.total)
                put("estado_pago", boleta.estadoPago)
            }
            val bolId = db.insert("boletas", null, cvBol)
            db.setTransactionSuccessful()
            Pair(solId, bolId)
        } finally {
            db.endTransaction()
        }
    }

    override suspend fun obtenerSolicitudes(userId: Long, esAdmin: Boolean): List<Solicitud> = withContext(Dispatchers.IO) {
        val db = dbHelper.readableDatabase
        val cursor = if (esAdmin) {
            db.query("solicitudes", null, null, null, null, null, "id DESC")
        } else {
            db.query("solicitudes", null, "user_id = ?", arrayOf(userId.toString()), null, null, "id DESC")
        }
        val lista = mutableListOf<Solicitud>()
        cursor.use {
            while (it.moveToNext()) {
                lista.add(mapearSolicitud(it))
            }
        }
        lista
    }

    override suspend fun obtenerBoletas(userId: Long, esAdmin: Boolean): List<Boleta> = withContext(Dispatchers.IO) {
        val db = dbHelper.readableDatabase
        val cursor = if (esAdmin) {
            db.query("boletas", null, null, null, null, null, "id DESC")
        } else {
            db.query("boletas", null, "user_id = ?", arrayOf(userId.toString()), null, null, "id DESC")
        }
        val lista = mutableListOf<Boleta>()
        cursor.use {
            while (it.moveToNext()) {
                lista.add(mapearBoleta(it))
            }
        }
        lista
    }

    override suspend fun actualizarEstadoSolicitud(id: Long, nuevoEstado: String) = withContext(Dispatchers.IO) {
        val db = dbHelper.writableDatabase
        val cv = ContentValues().apply {
            put("estado", nuevoEstado)
        }
        db.update("solicitudes", cv, "id = ?", arrayOf(id.toString()))
    }

    // ==========================================
    // NOTIFICACIONES
    // ==========================================

    override suspend fun obtenerNotificaciones(userId: Long): List<Notificacion> = withContext(Dispatchers.IO) {
        val db = dbHelper.readableDatabase
        val cursor = db.query(
            "notificaciones", null,
            "user_id = 0 OR user_id = ?", arrayOf(userId.toString()),
            null, null, "id DESC"
        )
        val lista = mutableListOf<Notificacion>()
        cursor.use {
            while (it.moveToNext()) {
                lista.add(mapearNotificacion(it))
            }
        }
        lista
    }

    override suspend fun agregarNotificacion(notif: Notificacion): Long = withContext(Dispatchers.IO) {
        val db = dbHelper.writableDatabase
        val cv = ContentValues().apply {
            put("user_id", notif.userId)
            put("titulo", notif.titulo)
            put("descripcion", notif.descripcion)
            put("categoria", notif.categoria)
            put("tiempo_relativo", notif.tiempoRelativo)
            put("pantalla_destino", notif.pantallaDestino)
            put("leida", 0)
        }
        db.insert("notificaciones", null, cv)
    }

    // ==========================================
    // HISTORIAL QR
    // ==========================================

    override suspend fun guardarHistorialQr(userId: Long, codigo: String, titulo: String, tipo: String, fecha: String) {
        withContext(Dispatchers.IO) {
            val db = dbHelper.writableDatabase
            val cv = ContentValues().apply {
                put("user_id", userId)
                put("codigo", codigo)
                put("titulo", titulo)
                put("tipo", tipo)
                put("fecha", fecha)
            }
            db.insertWithOnConflict("historial_qr", null, cv, SQLiteDatabase.CONFLICT_REPLACE)
        }
    }

    override suspend fun obtenerHistorialQr(userId: Long): List<HistorialLecturaQr> = withContext(Dispatchers.IO) {
        val db = dbHelper.readableDatabase
        val cursor = db.query("historial_qr", null, "user_id = ?", arrayOf(userId.toString()), null, null, "id DESC")
        val lista = mutableListOf<HistorialLecturaQr>()
        cursor.use {
            while (it.moveToNext()) {
                lista.add(
                    HistorialLecturaQr(
                        id = it.getLong(it.getColumnIndexOrThrow("id")),
                        userId = it.getLong(it.getColumnIndexOrThrow("user_id")),
                        codigo = it.getString(it.getColumnIndexOrThrow("codigo")),
                        titulo = it.getString(it.getColumnIndexOrThrow("titulo")),
                        tipo = it.getString(it.getColumnIndexOrThrow("tipo")),
                        fecha = it.getString(it.getColumnIndexOrThrow("fecha"))
                    )
                )
            }
        }
        lista
    }

    // ==========================================
    // MAPEOS AUXILIARES
    // ==========================================

    private fun obtenerFavoritosIds(db: SQLiteDatabase, userId: Long): Set<Long> {
        val ids = mutableSetOf<Long>()
        val cursor = db.query("favoritos", arrayOf("museo_id"), "user_id = ?", arrayOf(userId.toString()), null, null, null)
        cursor.use {
            while (it.moveToNext()) {
                ids.add(it.getLong(0))
            }
        }
        return ids
    }

    private fun mapearUsuario(c: Cursor) = Usuario(
        id = c.getLong(c.getColumnIndexOrThrow("id")),
        nombre = c.getString(c.getColumnIndexOrThrow("nombre")),
        email = c.getString(c.getColumnIndexOrThrow("email")),
        password = c.getString(c.getColumnIndexOrThrow("password")),
        avatarUri = c.getString(c.getColumnIndexOrThrow("avatar_uri")) ?: "",
        rol = Rol.valueOf(c.getString(c.getColumnIndexOrThrow("rol"))),
        telefono = c.getString(c.getColumnIndexOrThrow("telefono")) ?: "",
        pais = c.getString(c.getColumnIndexOrThrow("pais")) ?: "Chile",
        ciudad = c.getString(c.getColumnIndexOrThrow("ciudad")) ?: "Santiago",
        direccion = c.getString(c.getColumnIndexOrThrow("direccion")) ?: ""
    )

    private fun mapearMuseo(c: Cursor) = Museo(
        id = c.getLong(c.getColumnIndexOrThrow("id")),
        nombre = c.getString(c.getColumnIndexOrThrow("nombre")),
        pais = c.getString(c.getColumnIndexOrThrow("pais")),
        ciudad = c.getString(c.getColumnIndexOrThrow("ciudad")),
        descripcion = c.getString(c.getColumnIndexOrThrow("descripcion")),
        categoria = c.getString(c.getColumnIndexOrThrow("categoria")),
        rating = c.getDouble(c.getColumnIndexOrThrow("rating")),
        resenasCount = c.getInt(c.getColumnIndexOrThrow("resenas_count")),
        recorridoVirtualUrl = c.getString(c.getColumnIndexOrThrow("virtual_url")),
        latitud = c.getDouble(c.getColumnIndexOrThrow("latitud")),
        longitud = c.getDouble(c.getColumnIndexOrThrow("longitud")),
        estaPublicado = c.getInt(c.getColumnIndexOrThrow("publicado")) == 1
    )

    private fun mapearProducto(c: Cursor) = Producto(
        id = c.getLong(c.getColumnIndexOrThrow("id")),
        titulo = c.getString(c.getColumnIndexOrThrow("titulo")),
        descripcion = c.getString(c.getColumnIndexOrThrow("descripcion")),
        categoria = c.getString(c.getColumnIndexOrThrow("categoria")),
        precioUsd = c.getDouble(c.getColumnIndexOrThrow("precio")),
        stock = c.getInt(c.getColumnIndexOrThrow("stock")),
        esCurso = c.getInt(c.getColumnIndexOrThrow("es_curso")) == 1,
        rating = c.getDouble(c.getColumnIndexOrThrow("rating"))
    )

    private fun mapearSolicitud(c: Cursor) = Solicitud(
        id = c.getLong(c.getColumnIndexOrThrow("id")),
        codigoOrden = c.getString(c.getColumnIndexOrThrow("codigo_orden")),
        userId = c.getLong(c.getColumnIndexOrThrow("user_id")),
        userName = c.getString(c.getColumnIndexOrThrow("user_name")),
        fecha = c.getString(c.getColumnIndexOrThrow("fecha")),
        itemsResumen = c.getString(c.getColumnIndexOrThrow("items_resumen")),
        subtotal = c.getDouble(c.getColumnIndexOrThrow("subtotal")),
        costoEnvio = c.getDouble(c.getColumnIndexOrThrow("costo_envio")),
        total = c.getDouble(c.getColumnIndexOrThrow("total")),
        paisDestino = c.getString(c.getColumnIndexOrThrow("pais_destino")),
        tipoEnvio = c.getString(c.getColumnIndexOrThrow("tipo_envio")),
        estado = c.getString(c.getColumnIndexOrThrow("estado")),
        direccionEnvio = c.getString(c.getColumnIndexOrThrow("direccion_envio")) ?: "",
        metodoPago = c.getString(c.getColumnIndexOrThrow("metodo_pago")) ?: "Tarjeta de Crédito",
        boletaFolio = c.getString(c.getColumnIndexOrThrow("boleta_folio")) ?: ""
    )

    private fun mapearBoleta(c: Cursor) = Boleta(
        id = c.getLong(c.getColumnIndexOrThrow("id")),
        folio = c.getString(c.getColumnIndexOrThrow("folio")),
        codigoOrden = c.getString(c.getColumnIndexOrThrow("codigo_orden")),
        userId = c.getLong(c.getColumnIndexOrThrow("user_id")),
        userName = c.getString(c.getColumnIndexOrThrow("user_name")),
        userEmail = c.getString(c.getColumnIndexOrThrow("user_email")),
        direccionEnvio = c.getString(c.getColumnIndexOrThrow("direccion_envio")),
        fechaHora = c.getString(c.getColumnIndexOrThrow("fecha_hora")),
        metodoPago = c.getString(c.getColumnIndexOrThrow("metodo_pago")),
        itemsResumen = c.getString(c.getColumnIndexOrThrow("items_resumen")),
        subtotal = c.getDouble(c.getColumnIndexOrThrow("subtotal")),
        costoEnvio = c.getDouble(c.getColumnIndexOrThrow("costo_envio")),
        impuestoIva = c.getDouble(c.getColumnIndexOrThrow("impuesto_iva")),
        total = c.getDouble(c.getColumnIndexOrThrow("total")),
        estadoPago = c.getString(c.getColumnIndexOrThrow("estado_pago"))
    )

    private fun mapearNotificacion(c: Cursor) = Notificacion(
        id = c.getLong(c.getColumnIndexOrThrow("id")),
        userId = c.getLong(c.getColumnIndexOrThrow("user_id")),
        titulo = c.getString(c.getColumnIndexOrThrow("titulo")),
        descripcion = c.getString(c.getColumnIndexOrThrow("descripcion")),
        categoria = c.getString(c.getColumnIndexOrThrow("categoria")),
        tiempoRelativo = c.getString(c.getColumnIndexOrThrow("tiempo_relativo")),
        pantallaDestino = c.getString(c.getColumnIndexOrThrow("pantalla_destino")),
        leida = c.getInt(c.getColumnIndexOrThrow("leida")) == 1
    )
}
