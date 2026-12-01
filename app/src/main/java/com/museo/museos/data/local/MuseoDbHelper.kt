package com.museo.museos.data.local

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.museo.museos.data.model.Rol

/**
 * Persistencia nativa con SQLite que actúa como caché y respaldo offline
 * del caso de estudio "Museo de los Museos".
 */
class MuseoDbHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        const val DATABASE_NAME = "museo_de_los_museos.db"
        const val DATABASE_VERSION = 2

        @Volatile
        private var INSTANCE: MuseoDbHelper? = null

        fun getInstance(context: Context): MuseoDbHelper {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: MuseoDbHelper(context.applicationContext).also { INSTANCE = it }
            }
        }
    }

    override fun onCreate(db: SQLiteDatabase) {
        // 1. Tabla Usuarios (ampliada con teléfono, país, ciudad y dirección)
        db.execSQL("""
            CREATE TABLE usuarios (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                nombre TEXT NOT NULL,
                email TEXT UNIQUE NOT NULL,
                password TEXT NOT NULL,
                avatar_uri TEXT,
                rol TEXT NOT NULL,
                telefono TEXT DEFAULT '',
                pais TEXT DEFAULT 'Chile',
                ciudad TEXT DEFAULT 'Santiago',
                direccion TEXT DEFAULT ''
            );
        """.trimIndent())

        // 2. Tabla Museos
        db.execSQL("""
            CREATE TABLE museos (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                nombre TEXT NOT NULL,
                pais TEXT NOT NULL,
                ciudad TEXT NOT NULL,
                descripcion TEXT NOT NULL,
                categoria TEXT NOT NULL,
                rating REAL DEFAULT 4.8,
                resenas_count INTEGER DEFAULT 120,
                virtual_url TEXT NOT NULL,
                latitud REAL NOT NULL,
                longitud REAL NOT NULL,
                publicado INTEGER DEFAULT 1
            );
        """.trimIndent())

        // 3. Tabla Productos / Cursos
        db.execSQL("""
            CREATE TABLE productos (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                titulo TEXT NOT NULL,
                descripcion TEXT NOT NULL,
                categoria TEXT NOT NULL,
                precio REAL NOT NULL,
                stock INTEGER DEFAULT 10,
                es_curso INTEGER DEFAULT 0,
                rating REAL DEFAULT 4.8
            );
        """.trimIndent())

        // 4. Tabla Favoritos (separados por usuario)
        db.execSQL("""
            CREATE TABLE favoritos (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                user_id INTEGER NOT NULL,
                museo_id INTEGER NOT NULL,
                UNIQUE(user_id, museo_id)
            );
        """.trimIndent())

        // 5. Tabla Solicitudes / Órdenes
        db.execSQL("""
            CREATE TABLE solicitudes (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                codigo_orden TEXT NOT NULL,
                user_id INTEGER NOT NULL,
                user_name TEXT NOT NULL,
                fecha TEXT NOT NULL,
                items_resumen TEXT NOT NULL,
                subtotal REAL NOT NULL,
                costo_envio REAL NOT NULL,
                total REAL NOT NULL,
                pais_destino TEXT NOT NULL,
                tipo_envio TEXT NOT NULL,
                estado TEXT NOT NULL,
                direccion_envio TEXT DEFAULT '',
                metodo_pago TEXT DEFAULT 'Tarjeta de Crédito',
                boleta_folio TEXT DEFAULT ''
            );
        """.trimIndent())

        // 6. Tabla Boletas Electrónicas
        db.execSQL("""
            CREATE TABLE boletas (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                folio TEXT UNIQUE NOT NULL,
                codigo_orden TEXT NOT NULL,
                user_id INTEGER NOT NULL,
                user_name TEXT NOT NULL,
                user_email TEXT NOT NULL,
                direccion_envio TEXT NOT NULL,
                fecha_hora TEXT NOT NULL,
                metodo_pago TEXT NOT NULL,
                items_resumen TEXT NOT NULL,
                subtotal REAL NOT NULL,
                costo_envio REAL NOT NULL,
                impuesto_iva REAL NOT NULL,
                total REAL NOT NULL,
                estado_pago TEXT NOT NULL
            );
        """.trimIndent())

        // 7. Tabla Notificaciones
        db.execSQL("""
            CREATE TABLE notificaciones (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                user_id INTEGER DEFAULT 0,
                titulo TEXT NOT NULL,
                descripcion TEXT NOT NULL,
                categoria TEXT NOT NULL,
                tiempo_relativo TEXT NOT NULL,
                pantalla_destino TEXT DEFAULT 'INICIO',
                leida INTEGER DEFAULT 0
            );
        """.trimIndent())

        // 8. Tabla Historial QR
        db.execSQL("""
            CREATE TABLE historial_qr (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                user_id INTEGER NOT NULL,
                codigo TEXT NOT NULL,
                titulo TEXT NOT NULL,
                tipo TEXT NOT NULL,
                fecha TEXT NOT NULL,
                UNIQUE(user_id, codigo)
            );
        """.trimIndent())

        poblarDatosIniciales(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS historial_qr")
        db.execSQL("DROP TABLE IF EXISTS notificaciones")
        db.execSQL("DROP TABLE IF EXISTS boletas")
        db.execSQL("DROP TABLE IF EXISTS solicitudes")
        db.execSQL("DROP TABLE IF EXISTS favoritos")
        db.execSQL("DROP TABLE IF EXISTS productos")
        db.execSQL("DROP TABLE IF EXISTS museos")
        db.execSQL("DROP TABLE IF EXISTS usuarios")
        onCreate(db)
    }

    private fun poblarDatosIniciales(db: SQLiteDatabase) {
        // Cuentas académicas de prueba para los 3 roles
        insertarUsuario(
            db, "Administrador Principal", "admin@museo.org", "admin123", "", Rol.ADMINISTRADOR,
            "+56 9 8000 1000", "Chile", "Santiago", "Av. Libertador Bernardo O'Higgins 651"
        )
        val investigadorId = insertarUsuario(
            db, "Dra. Elena Ruiz (Investigadora)", "investigador@museo.org", "inves123", "", Rol.INVESTIGADOR,
            "+34 612 345 678", "España", "Madrid", "Paseo del Prado s/n, 28014"
        )
        val clienteId = insertarUsuario(
            db, "María Fernanda López", "maria@email.com", "cliente123", "", Rol.CLIENTE,
            "+56 9 4567 8910", "Chile", "Santiago", "Av. Providencia 1234, Depto 502"
        )

        // Museos virtuales de Iberoamérica
        val m1 = insertarMuseo(db, "Museo Nacional de Arte Colonial", "Colombia", "Bogotá",
            "Recorre siglos de historia a través de nuestras colecciones de arte colonial iberoamericano. Explora salas virtuales, exposiciones y material educativo.",
            "Arte colonial", 4.8, 120, "https://museocolonial.gov.co/", 4.5955, -74.0754)

        val m2 = insertarMuseo(db, "Museo de Arte Moderno", "México", "Ciudad de México",
            "Referente cultural con colecciones del siglo XX, obras maestras de artistas mexicanos e internacionales con recorridos inmersivos en 360 grados.",
            "Arte moderno", 4.7, 95, "https://mam.inba.gob.mx/", 19.4246, -99.1793)

        val m3 = insertarMuseo(db, "Museo del Prado Virtual", "España", "Madrid",
            "Galería magistral que reúne las obras cumbres de Velázquez, Goya, El Greco y los grandes maestros de la pintura universal en alta resolución.",
            "Pintura clásica", 4.9, 310, "https://www.museodelprado.es/", 40.4138, -3.6921)

        insertarMuseo(db, "Museo de Arte de Lima (MALI)", "Perú", "Lima",
            "Más de 3.000 años de arte peruano, desde el período prehispánico, colonial, republicano hasta creaciones contemporáneas.",
            "Historia y arte", 4.6, 84, "https://mali.pe/", -12.0601, -77.0371)

        insertarMuseo(db, "Museo Nacional de Bellas Artes", "Chile", "Santiago",
            "Principal centro de difusión de las artes visuales en Chile, con patrimonio artístico nacional y latinoamericano fundado en 1880.",
            "Bellas artes", 4.8, 142, "https://www.mnba.gob.cl/", -33.4363, -70.6433)

        insertarMuseo(db, "Museo Histórico Nacional", "Argentina", "Buenos Aires",
            "Un viaje por los momentos fundacionales de Sudamérica, objetos históricos, documentos de la emancipación y testimonios patrimoniales.",
            "Historia", 4.5, 67, "https://museohistoriconacional.cultura.gob.ar/", -34.6272, -58.3705)

        // Catálogo de Productos y Cursos
        insertarProducto(db, "Curso de Curaduría Virtual",
            "Aprende diseño de exhibiciones interactivas, narrativas museográficas y catalogación digital para audiencias globales.",
            "Cursos", 49.0, 25, esCurso = true, rating = 4.9)

        insertarProducto(db, "Historia del Arte Iberoamericano",
            "Un recorrido completo por el desarrollo del arte en Iberoamérica, con análisis de obras, contextos históricos y perspectivas contemporáneas.",
            "Libros", 35.0, 18, esCurso = false, rating = 4.7)

        insertarProducto(db, "Kit de Conservación de Documentos",
            "Herramientas especializadas para protección preventiva de papel, tintas orgánicas, sellos y textiles históricos.",
            "Materiales", 120.0, 8, esCurso = false, rating = 4.8)

        insertarProducto(db, "Curso Museos y Comunidad",
            "Metodologías participativas para vincular los espacios culturales con las comunidades locales y nuevos públicos.",
            "Cursos", 39.0, 30, esCurso = true, rating = 4.6)

        insertarProducto(db, "Manual de Museología Práctica",
            "Guía integral sobre registro, embalaje, climatización de depósitos y montaje de exposiciones.",
            "Libros", 28.0, 15, esCurso = false, rating = 4.5)

        insertarProducto(db, "Set de Conservación Preventiva",
            "Cajas libres de ácido, papel japonés y adhesivos neutros para archivos y colecciones privadas.",
            "Materiales", 65.0, 12, esCurso = false, rating = 4.7)

        // Favoritos iniciales para el cliente
        insertarFavorito(db, clienteId, m1)
        insertarFavorito(db, clienteId, m2)
        insertarFavorito(db, clienteId, m3)

        // Solicitudes y Boletas de prueba
        insertarSolicitud(db, "#2026-00123", clienteId, "María Fernanda López", "15 mar 2026",
            "2 productos: 1x Historia del Arte Iberoamericano, 1x Curso de Curaduría Virtual",
            84.0, 0.0, 84.0, "Chile", "Estándar (7-14 días)", "Entregado",
            "Av. Providencia 1234, Santiago, Chile", "Tarjeta de Crédito", "BOL-2026-000123")
        insertarBoleta(db, "BOL-2026-000123", "#2026-00123", clienteId, "María Fernanda López",
            "maria@email.com", "Av. Providencia 1234, Santiago, Chile", "15/03/2026 14:22",
            "Tarjeta de Crédito", "1x Historia del Arte Iberoamericano, 1x Curso de Curaduría Virtual",
            84.0, 0.0, 15.96, 84.0, "Pago Aprobado")

        insertarSolicitud(db, "#2026-00122", clienteId, "María Fernanda López", "02 mar 2026",
            "1 producto: 1x Curso de Curaduría Virtual",
            49.0, 0.0, 49.0, "Chile", "Digital (Inmediato)", "Enviado",
            "Av. Providencia 1234, Santiago, Chile", "WebPay / Débito", "BOL-2026-000122")
        insertarBoleta(db, "BOL-2026-000122", "#2026-00122", clienteId, "María Fernanda López",
            "maria@email.com", "Av. Providencia 1234, Santiago, Chile", "02/03/2026 11:05",
            "WebPay / Débito", "1x Curso de Curaduría Virtual",
            49.0, 0.0, 9.31, 49.0, "Pago Aprobado")

        insertarSolicitud(db, "#2026-00121", clienteId, "María Fernanda López", "20 feb 2026",
            "1 producto: 1x Historia del Arte Iberoamericano",
            35.0, 10.0, 45.0, "Colombia", "Estándar (7-14 días)", "Confirmado",
            "Carrera 7 #22-44, Bogotá, Colombia", "Transferencia Bancaria", "BOL-2026-000121")
        insertarBoleta(db, "BOL-2026-000121", "#2026-00121", clienteId, "María Fernanda López",
            "maria@email.com", "Carrera 7 #22-44, Bogotá, Colombia", "20/02/2026 18:40",
            "Transferencia Bancaria", "1x Historia del Arte Iberoamericano",
            35.0, 10.0, 8.55, 45.0, "Pago Aprobado")

        insertarSolicitud(db, "#2026-00120", investigadorId, "Dra. Elena Ruiz (Investigadora)", "05 feb 2026",
            "1 producto: 1x Kit de Conservación de Documentos",
            120.0, 24.0, 144.0, "España", "Express (3-5 días)", "Pendiente",
            "Paseo del Prado s/n, Madrid, España", "Tarjeta de Crédito", "BOL-2026-000120")
        insertarBoleta(db, "BOL-2026-000120", "#2026-00120", investigadorId, "Dra. Elena Ruiz (Investigadora)",
            "investigador@museo.org", "Paseo del Prado s/n, Madrid, España", "05/02/2026 09:15",
            "Tarjeta de Crédito", "1x Kit de Conservación de Documentos",
            120.0, 24.0, 27.36, 144.0, "Pago Aprobado")

        // Notificaciones iniciales
        insertarNotificacion(db, 0, "Nuevo curso disponible", "Curso de Museología Digital y Nuevas Audiencias", "Cursos", "10 min", "CATALOGO")
        insertarNotificacion(db, 0, "Nuevo museo virtual", "Museo de Arte Contemporáneo se suma a la red", "Museos", "1 h", "MAPA")
        insertarNotificacion(db, clienteId, "Estado de tu pedido", "Tu pedido #2026-00122 ha sido enviado con éxito", "Pedidos", "3 h", "HISTORIAL")
        insertarNotificacion(db, 0, "Nueva publicación", "El Arte Colonial en Iberoamérica ya disponible", "General", "1 día", "CATALOGO")
        insertarNotificacion(db, 0, "Evento próximo", "Charla en vivo: Museos y Comunidades el viernes", "General", "2 días", "INICIO")
    }

    private fun insertarUsuario(
        db: SQLiteDatabase, nombre: String, email: String, pass: String, avatar: String, rol: Rol,
        telefono: String, pais: String, ciudad: String, direccion: String
    ): Long {
        val cv = ContentValues().apply {
            put("nombre", nombre)
            put("email", email)
            put("password", pass)
            put("avatar_uri", avatar)
            put("rol", rol.name)
            put("telefono", telefono)
            put("pais", pais)
            put("ciudad", ciudad)
            put("direccion", direccion)
        }
        return db.insert("usuarios", null, cv)
    }

    private fun insertarMuseo(db: SQLiteDatabase, nombre: String, pais: String, ciudad: String, desc: String,
                              cat: String, rating: Double, resenas: Int, url: String, lat: Double, lon: Double): Long {
        val cv = ContentValues().apply {
            put("nombre", nombre)
            put("pais", pais)
            put("ciudad", ciudad)
            put("descripcion", desc)
            put("categoria", cat)
            put("rating", rating)
            put("resenas_count", resenas)
            put("virtual_url", url)
            put("latitud", lat)
            put("longitud", lon)
            put("publicado", 1)
        }
        return db.insert("museos", null, cv)
    }

    private fun insertarProducto(db: SQLiteDatabase, titulo: String, desc: String, cat: String, precio: Double, stock: Int, esCurso: Boolean, rating: Double): Long {
        val cv = ContentValues().apply {
            put("titulo", titulo)
            put("descripcion", desc)
            put("categoria", cat)
            put("precio", precio)
            put("stock", stock)
            put("es_curso", if (esCurso) 1 else 0)
            put("rating", rating)
        }
        return db.insert("productos", null, cv)
    }

    private fun insertarFavorito(db: SQLiteDatabase, userId: Long, museoId: Long) {
        val cv = ContentValues().apply {
            put("user_id", userId)
            put("museo_id", museoId)
        }
        db.insertWithOnConflict("favoritos", null, cv, SQLiteDatabase.CONFLICT_IGNORE)
    }

    private fun insertarSolicitud(
        db: SQLiteDatabase, cod: String, userId: Long, userName: String, fecha: String,
        resumen: String, subtotal: Double, envio: Double, total: Double, pais: String, tipo: String,
        estado: String, direccionEnvio: String, metodoPago: String, boletaFolio: String
    ) {
        val cv = ContentValues().apply {
            put("codigo_orden", cod)
            put("user_id", userId)
            put("user_name", userName)
            put("fecha", fecha)
            put("items_resumen", resumen)
            put("subtotal", subtotal)
            put("costo_envio", envio)
            put("total", total)
            put("pais_destino", pais)
            put("tipo_envio", tipo)
            put("estado", estado)
            put("direccion_envio", direccionEnvio)
            put("metodo_pago", metodoPago)
            put("boleta_folio", boletaFolio)
        }
        db.insert("solicitudes", null, cv)
    }

    private fun insertarBoleta(
        db: SQLiteDatabase, folio: String, codigoOrden: String, userId: Long, userName: String,
        userEmail: String, direccionEnvio: String, fechaHora: String, metodoPago: String,
        itemsResumen: String, subtotal: Double, costoEnvio: Double, impuestoIva: Double,
        total: Double, estadoPago: String
    ) {
        val cv = ContentValues().apply {
            put("folio", folio)
            put("codigo_orden", codigoOrden)
            put("user_id", userId)
            put("user_name", userName)
            put("user_email", userEmail)
            put("direccion_envio", direccionEnvio)
            put("fecha_hora", fechaHora)
            put("metodo_pago", metodoPago)
            put("items_resumen", itemsResumen)
            put("subtotal", subtotal)
            put("costo_envio", costoEnvio)
            put("impuesto_iva", impuestoIva)
            put("total", total)
            put("estado_pago", estadoPago)
        }
        db.insert("boletas", null, cv)
    }

    private fun insertarNotificacion(db: SQLiteDatabase, userId: Long, tit: String, desc: String, cat: String, tiempo: String, dest: String) {
        val cv = ContentValues().apply {
            put("user_id", userId)
            put("titulo", tit)
            put("descripcion", desc)
            put("categoria", cat)
            put("tiempo_relativo", tiempo)
            put("pantalla_destino", dest)
            put("leida", 0)
        }
        db.insert("notificaciones", null, cv)
    }
}
