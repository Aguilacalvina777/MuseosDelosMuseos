# Museo de los Museos - App Móvil Android & Microservicios Spring Boot (EV3 / EFT)

Solución integral (**Frontend Android en Kotlin + Jetpack Compose + Material 3** y **Backend en Spring Boot 3.4 / Java 21**) desarrollada para el caso de estudio **"Museo de los Museos"**, alineada con los parámetros del **EFT** e integrando todas las guías **FUENTE**:


---

## 👥 Credenciales de Prueba Académica

| Rol | Correo Electrónico | Contraseña | Capacidades |
|---|---|---|---|
| **👑 Administrador** | `admin@museo.org` | `admin123` | Ve todos los pedidos y boletas, filtra boletas por usuario, cambia estados de pedidos, emite notificaciones. |
| **🔬 Investigador** | `investigador@museo.org` | `inves123` | Edita fichas museológicas, vincula códigos QR, explora catálogo. |
| **👤 Cliente** | `maria@email.com` | `cliente123` | Registro completo, edición de datos/clave, carrito, pago aprobado con boleta electrónica e historial de boletas. |

---

## 🚀 Cómo Ejecutar

### 1. Backend Spring Boot (Opcional si usas modo offline SQLite)
```bash
cd backend-springboot
gradlew.bat bootRun
```
Si pruebas en dispositivo físico o emulador por USB:
```bash
adb reverse tcp:8080 tcp:8080
```

### 2. Pruebas Unitarias (Android + Spring Boot)
```bash
gradlew.bat testDebugUnitTest
cd backend-springboot && gradlew.bat test
```

### 3. APK Firmado en Modo Release
```bash
gradlew.bat assembleRelease
```
El APK firmado se genera en `app/build/outputs/apk/release/app-release.apk` (firmado con `app/museo-release.jks`).

