# Documentación Técnica del Proyecto: Museo de los Museos (Evaluación 3 / EFT)

## 1. Contexto y Alineación con Parámetros del EFT
**Museo de los Museos** es una solución móvil integral (Frontend Android + Backend Spring Boot) orientada a conectar a usuarios, investigadores y administradores con el patrimonio cultural iberoamericano. Alinea sus funcionalidades con los parámetros del **Examen Final Transversal (EFT)** de Desarrollo de Aplicaciones Móviles:

- **Problemática abordada**: Centralizar la exploración de museos virtuales 360°, la gestión de fichas museológicas mediante QR, la difusión de cursos/publicaciones culturales y el comercio electrónico con cálculo de envíos, pago aprobado y emisión de boletas electrónicas.
- **Roles definidos**:
  1. **Administrador (`ADMINISTRADOR`)**: Supervisa pedidos y boletas de todos los clientes, filtra boletas por usuario, actualiza estados de despacho, edita fichas museológicas y emite notificaciones.
  2. **Investigador (`INVESTIGADOR`)**: Consulta y edita fichas museológicas, vincula códigos QR y accede a recursos especializados.
  3. **Cliente (`CLIENTE`)**: Explora el mapa interactivo, guarda favoritos, compra cursos/libros/materiales en múltiples divisas, gestiona su perfil/clave y revisa su historial de pedidos y boletas.

---

## 2. Arquitectura General (Frontend + Backend)

### 2.1 Frontend Android (`app/`)
Desarrollado en **Kotlin** con **Jetpack Compose + Material 3** bajo arquitectura **MVVM (Model-View-ViewModel)** y **Unidirectional Data Flow (UDF)**:

- **`data/model/`** *(data classes separadas en archivos individuales)*:
  - `Rol.kt`, `Usuario.kt`, `Museo.kt`, `Producto.kt`, `ItemCarrito.kt`, `Solicitud.kt`, `Boleta.kt`, `Notificacion.kt`, `HistorialLecturaQr.kt`, `QrResultado.kt`, `CampoFormulario.kt`, `ExternalModels.kt`.
- **`data/local/`**:
  - `MuseoDbHelper.kt` (SQLite versión 2 con tablas `usuarios`, `museos`, `productos`, `favoritos`, `solicitudes`, `boletas`, `notificaciones`, `historial_qr`).
  - `MuseoLocalDataSource.kt` (interfaz que desacopla el ViewModel para pruebas unitarias en JVM).
  - `MuseoRepository.kt` (implementación SQLite que sirve como caché y respaldo offline).
- **`data/remote/`** *(Retrofit 2.11.0 + Gson)*:
  - `SpringBootApiService.kt`: Contrato HTTP hacia los microservicios propios en Spring Boot.
  - `ExternalApiService.kt`: Contrato HTTP hacia las APIs externas públicas.
  - `RetrofitInstance.kt`: Singleton de clientes Retrofit.
  - `RemoteDataRepository.kt`: Repositorio remoto inyectable para pruebas unitarias.
- **`viewmodel/MuseoViewModel.kt`**: Expone estados reactivos `StateFlow` y recibe `MuseoLocalDataSource` + `RemoteDataRepository` por inyección de dependencias.
- **`ui/screens/` y `ui/components/`**: 15 pantallas Compose con barras Material 3 (`100`), formularios validados (`102`), cámara/galería (`103`), mapa OpenStreetMap (`104`/`103 Mapas`), escáner ML Kit QR (`105`) y animaciones Compose (`106`).

### 2.2 Backend Microservicios Spring Boot (`backend-springboot/`)
Desarrollado en **Java 21 + Spring Boot 3.4.4 + Spring Data JPA + H2** sobre el puerto `8080`:

| Controlador | Endpoints REST | Responsabilidad |
|---|---|---|
| `AuthUsuarioController` | `POST /api/auth/login`, `POST /api/auth/register`, `GET /api/usuarios`, `GET/PUT /api/usuarios/{id}` | Autenticación, registro completo y edición de perfil/clave. |
| `MuseoController` | `GET /api/museos`, `GET/PUT /api/museos/{id}` | Catálogo georreferenciado de museos y edición de fichas. |
| `ProductoController` | `GET /api/productos`, `GET /api/productos/{id}` | Catálogo de cursos, libros y materiales. |
| `PedidoBoletaController` | `GET /api/pedidos`, `GET /api/pedidos/usuario/{userId}`, `POST /api/pedidos`, `PUT /api/pedidos/{id}/estado`, `GET /api/boletas?userId=`, `GET /api/boletas/usuario/{userId}` | Registro atómico de orden + pago aprobado + boleta electrónica, actualización de estados y filtrado por usuario para administrador. |
| `NotificacionController` | `GET /api/notificaciones`, `POST /api/notificaciones` | Gestión de avisos y novedades del sistema. |

---

## 3. Consumo de APIs Externas
1. **Art Institute of Chicago Public API** (`https://api.artic.edu/api/v1/artworks/search`):
   - Despliega en el Dashboard (*Colección Internacional*) obras reales consultadas vía Retrofit con indicador de carga, manejo de errores sin cierre de la app y botón **Reintentar**.
2. **Open Exchange Rates API** (`https://open.er-api.com/v6/latest/USD`):
   - Obtiene tasas de cambio reales para convertir los precios del catálogo y carrito entre `USD`, `CLP`, `COP`, `MXN`, `EUR`, `PEN` y `ARS` (con respaldo offline).

---

## 4. Mejoras y Correcciones Implementadas (EV2 → EV3)
- **Modelos separados**: Cada `data class` fue separada en su propio archivo dentro de `com.museo.museos.data.model`.
- **Registro de usuario completo (`Screen2Registro`)**: Incluye nombre, correo, teléfono, país, ciudad, dirección de envío, rol (Cliente/Investigador), contraseña, confirmación de contraseña, avatar y aceptación de términos con validación en tiempo real.
- **Edición de datos del usuario (`Screen15Perfil`)**: Permite modificar **nombre, correo, dirección, teléfono, país, ciudad**, actualizar foto de avatar desde **cámara o galería**, y **cambiar la contraseña** validando la clave actual.
- **Pago aprobado y Boleta Electrónica (`Screen12CarritoEnvio`)**: Al confirmar el pago se selecciona método de pago y dirección, se muestra la vista animada **¡Pago Aprobado!** con la **Boleta Electrónica** (`BOL-2026-...`, desglose de subtotal, envío, IVA 19% referencial y total).
- **Historial de Boletas y Filtro Admin por Usuario (`Screen13HistorialSolicitudes`)**: El usuario visualiza sus pedidos y boletas; el Administrador visualiza todos los pedidos y boletas, y dispone de un filtro por usuario para auditar las boletas por cliente.

---

## 5. Pruebas Unitarias
### Android (`app/src/test/java/com/museo/museos/`)
Implementadas con **JUnit 4**, **Kotest (`shouldBe`, `shouldThrow`)**, **MockK (`mockk`, `coEvery`, `coVerify`)** y **`kotlinx-coroutines-test` (`runTest`, `StandardTestDispatcher`, `runCurrent`, `advanceUntilIdle`)**:
- `RemoteDataRepositoryTest.kt`: Verifica llamadas a `ExternalApiService` y `SpringBootApiService`, propagación de `IOException` y filtrado de boletas por usuario.
- `MuseoViewModelTest.kt`: Verifica estados de carga/error al consumir la API externa, reglas de envío, validaciones del registro completo, flujo de pago aprobado con emisión de boleta, actualización de perfil/clave y filtrado de boletas por usuario en rol Administrador.

Ejecución en terminal:
```bash
./gradlew.bat testDebugUnitTest
```

### Spring Boot (`backend-springboot/src/test/java/com/museo/backend/`)
- `MuseoBackendTests.java`: Pruebas con `MockMvc` para login, registro completo, actualización de perfil, creación de pedido con boleta aprobada y consulta filtrada por `userId`.

Ejecución en terminal:
```bash
cd backend-springboot
./gradlew.bat test
```

---

## 6. Conexión Local con Spring Boot y Generación de APK Firmado

### Conectar dispositivo físico o emulador al backend Spring Boot
1. Iniciar el backend:
   ```bash
   cd backend-springboot
   ./gradlew.bat bootRun
   ```
2. Redirigir el puerto 8080 por cable USB (`adb reverse`):
   ```bash
   adb reverse tcp:8080 tcp:8080
   ```
   *(La URL base configurada en `RetrofitInstance.kt` es `http://localhost:8080/api/`).*

### Generación del APK Firmado (Modo Release)
- Keystore generado: `app/museo-release.jks` (alias `museo_release`, algoritmo RSA 2048).
- Configuración de firma declarada en `keystore.properties` y `signingConfigs.release` en `app/build.gradle.kts`.
- Comando de generación:
  ```bash
  ./gradlew.bat assembleRelease
  ```
- Salida generada: `app/build/outputs/apk/release/app-release.apk`.
