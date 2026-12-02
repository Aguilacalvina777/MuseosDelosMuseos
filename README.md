## 🏛️ Sistema Integral de Gestión de Museo — Microservicios & App Android

Backend distribuido desarrollado en **Spring Boot (Java 21)** bajo una arquitectura de microservicios con **PostgreSQL en Docker**, orquestado por **Eureka** y **API Gateway**, integrado con una aplicación móvil nativa en **Android**.

---

## 📋 1. Identificación del Proyecto e Integrantes

| Campo | Detalle |
| :--- | :--- |
| **Nombre del Proyecto** | Sistema Integral de Gestión de Museo (Backend Microservicios & App Android) |
| **Integrantes del Equipo** | • Vicente Colina• Benjamín Salinas• Simón Rutherford |
| **Sección** | `003D` |
| **Repositorio GitHub** | `https://github.com/Aguilacalvina777/MuseosDelosMuseos`front end ` https://github.com/Aguilacalvina777/backend-springboot ` backend|
| **Stack Tecnológico** | Java 21, Spring Boot 3.4, Gradle Multimódulo, Netflix Eureka, Spring Cloud Gateway, PostgreSQL (Docker), Swagger UI, Android SDK (ADB) |

---

## 🏗️ 2. Arquitectura y Endpoints Utilizados

El sistema utiliza un **API Gateway (`8080`)** como puerta única de entrada que enruta las peticiones hacia los microservicios registrados en **Netflix Eureka (`8761`)**.

| Microservicio / Puerto | Método | Endpoint (vía Gateway `:8080`) | Descripción / Operación |
| :--- | :---: | :--- | :--- |
| `eureka-server` (`8761`) | `GET` | `http://localhost:8761` | Panel de descubrimiento y estado de instancias (`UP`) |
| `ms-usuarios` (`8081`) | `POST` | `/api/usuarios/login` | Autenticación e inicio de sesión de usuario |
| `ms-usuarios` (`8081`) | `POST` | `/api/usuarios/registro` | Registro de nuevos visitantes o usuarios |
| `ms-usuarios` (`8081`) | `GET` | `/api/usuarios/{id}` | Consulta de datos del perfil de usuario |
| `ms-catalogo` (`8082`) | `GET` | `/api/catalogo` | Listado completo de obras, salas y exhibiciones |
| `ms-catalogo` (`8082`) | `GET` | `/api/catalogo/{id}` | Detalle de una obra o exhibición específica |
| `ms-productos` (`8083`) | `GET` | `/api/productos` | Listado de artículos y entradas disponibles |
| `ms-productos` (`8083`) | `POST` | `/api/productos/pagar` | Procesamiento de compra / pago y registro en BD |
| `Swagger UI` (`8081-83`) | `GET` | `http://localhost:808X/swagger-ui/index.html` | Documentación interactiva OpenAPI por microservicio |

---

## 📱 3. Pantallas de la Aplicación Móvil (Frontend Android)

La aplicación móvil desarrollada en Android consume los endpoints del API Gateway y cuenta con las siguientes pantallas principales:

| Nombre de la Pantalla | Microservicio Asociado | Funcionalidad Principal |
| :--- | :--- | :--- |
| **1. Inicio de Sesión / Registro**<br>(`LoginActivity` / `RegisterActivity`) | `ms-usuarios` (`8081`) | Validación de credenciales de acceso y creación de cuenta. |
| **2. Inicio / Menú Principal**<br>(`HomeActivity` / `MainActivity`) | General | Navegación central hacia el catálogo de obras, tienda y perfil. |
| **3. Catálogo de Exhibiciones**<br>(`CatalogoActivity` / `DetalleObra`) | `ms-catalogo` (`8082`) | Visualización de obras del museo, descripciones y salas. |
| **4. Tienda y Productos**<br>(`ProductosActivity` / `Carrito`) | `ms-productos` (`8083`) | Exploración de productos/entradas disponibles y selección. |
| **5. Proceso de Pago y Confirmación**<br>(`PagoActivity` / `Comprobante`) | `ms-productos` (`8083`) | Confirmación de compra en tiempo real con registro en PostgreSQL. |

---

## ⚙️ 4. Guía Completa de Ejecución, Pruebas y Apagado

Ejecutar todos los pasos en orden desde la terminal CMD en la carpeta raíz del backend (`backend-springboot`):

### Paso 1: Levantar Base de Datos PostgreSQL en Docker
```cmd
docker-compose up -d
```
### Paso 2: Iniciar Eureka Server, API Gateway y Microservicios
Abrir terminales separadas para cada módulo y ejecutar en orden:
```
:: 1. Servidor de Descubrimiento (Puerto 8761)
.\gradlew.bat :eureka-server:bootRun

:: 2. API Gateway (Puerto 8080)
.\gradlew.bat :api-gateway:bootRun

:: 3. Microservicios de Negocio (Puertos 8081, 8082 y 8083)
.\gradlew.bat :ms-usuarios:bootRun
.\gradlew.bat :ms-catalogo:bootRun
.\gradlew.bat :ms-productos:bootRun
```
Paso 3: Verificación en Eureka y Swagger UI
```
Eureka Dashboard: Abrir http://localhost:8761 y comprobar que todos los servicios aparezcan en estado UP.

Documentación y Pruebas Swagger UI:

Usuarios: http://localhost:8081/swagger-ui/index.html

Catálogo: http://localhost:8082/swagger-ui/index.html

Productos: http://localhost:8083/swagger-ui/index.html
```
Paso 4: Conectar Dispositivo Físico Android vía USB (ADB Reverse)
```
Conectar el teléfono por cable USB con depuración activa y redirigir el puerto 8080 del Gateway:
C:\platform-tools\platform-tools\adb.exe reverse tcp:8080 tcp:8080
```
Paso 5: Apagado Limpio del Entorno (al finalizar)
```
:: 1. Presionar Ctrl + C en cada terminal de Spring Boot
:: 2. Detener daemons de Gradle en segundo plano
.\gradlew.bat --stop

:: 3. Cerrar el túnel USB de Android
C:\platform-tools\platform-tools\adb.exe reverse --remove-all
C:\platform-tools\platform-tools\adb.exe kill-server

:: 4. Detener el contenedor de PostgreSQL sin borrar los datos guardados

docker-compose stop
```
Enlace de Trello: https://trello.com/b/2ypMRdnN
en trello se encuentra la captura de nuestra apk firmada 

### Ejecutar pruebas unitarias
**Las pruebas unitarias actuales están en MuseoTest. Para ejecutarlas y generar el reporte HTML de cobertura**
```
cd D:\MuseoDeLosMuseos 
$env:JAVA_HOME = "C:\Program Files\Java\jdk-21" 
 .\gradlew.bat testDebugUnitTest
 .\gradlew.bat jacocoTestReport 
 ```

 <img width="937" height="470" alt="image" src="https://github.com/user-attachments/assets/9444038f-b0c2-452e-bd70-be59cc78b0c1" />



**El reporte HTML se genera en index.html.**
