# ActivacionesApp — DSY1105 (007D)

Aplicación Android (Kotlin + Jetpack Compose) para la gestión móvil de oportunidades y activaciones comerciales.

## Integrantes

- Raysa Aguilera
- Carolina Quinan

Sección 007D · Docente: Vicente Zapata

## Funcionalidades

- **Inicio de sesión y registro** de usuarios, con validación de formularios.
- **Oportunidades:** crear, consultar, editar y eliminar, con filtros por texto, estado, prioridad, tipo, región, fecha, organización y responsable.
- **Seguimiento:** registro de acciones y próximos seguimientos en cada oportunidad.
- **Organizaciones y contactos:** administración de empresas e instituciones.
- **Alertas y notificaciones:** eventos próximos, seguimientos atrasados y oportunidades sin contacto o sin respuesta.
- **Cierre de oportunidades:** bandeja "Por cerrar" para el coordinador.
- **Supervisión:** resumen por estado, prioridad y responsable.
- **Catálogo de eventos:** crear, editar y eliminar eventos en MySQL mediante la API propia.
- **Eventos externos y Posts:** consulta del catálogo `eventos.json` con Retrofit. Si falla, se muestran datos de respaldo.
- **Recursos nativos:** cámara, lectura de QR, ubicación y notificaciones.

### Perfiles

| Perfil | Permisos principales |
|---|---|
| Ejecutivo comercial | Ve solo sus oportunidades |
| Supervisor comercial | Ve todas, asigna responsables y accede a Supervisión |
| Coordinador de activaciones | Ve todas, asigna responsables, y cierra o reabre oportunidades |

## Arquitectura

MVVM: Vista → ViewModel → Repository → Room (datos locales) o Retrofit (datos remotos).

## Endpoints utilizados

### API externa (GET)

`https://raw.githubusercontent.com/RayAguilera1407/AppOportunidadesP2/main/eventos.json`

### API propia (PHP + MySQL en XAMPP)

URL base desde el emulador: `http://10.0.2.2/activaciones_api/`

| Método | Endpoint | Acción |
|---|---|---|
| GET | `eventos.php` | Lista los eventos |
| GET | `eventos.php?id=1` | Obtiene un evento |
| POST | `eventos.php` | Crea un evento (JSON) |
| PUT | `eventos.php?id=1` | Actualiza un evento (JSON) |
| DELETE | `eventos.php?id=1` | Elimina un evento |

## Configuración y ejecución

### Requisitos

- Android Studio Koala (2024.1) o superior
- XAMPP
- Emulador o dispositivo con Android 8.0 (API 26) o superior
- Conexión a internet

### 1. Backend

1. Copia el **contenido** de `backend_xampp` en `C:\xampp\htdocs\activaciones_api\`.
2. En el panel de XAMPP inicia **Apache** y **MySQL**.
3. Abre `http://localhost/activaciones_api/eventos.php`. La primera vez crea la base de datos, la tabla y eventos de ejemplo.

### 2. Aplicación móvil

1. Clona el repositorio: `git clone https://github.com/RayAguilera1407/AppOportunidadesP2.git`
2. Abre la carpeta `AppOportunidadesP2` en Android Studio.
3. Espera a que termine el Gradle Sync.
4. Presiona **Run** en un emulador.

Para usar un dispositivo físico, conéctalo a la misma red Wi-Fi que el PC y reemplaza `10.0.2.2` por la IP del PC en `RetrofitInstance.kt` y en `res/xml/network_security_config.xml`.

### Usuarios de prueba (clave `1234`)

| Correo | Perfil |
|---|---|
| `ejecutivo@demo.cl` | Ejecutivo |
| `ejecutivo2@demo.cl` | Ejecutivo |
| `supervisor@demo.cl` | Supervisor |
| `coordinador@demo.cl` | Coordinador |

## Pruebas

- Unitarias: `./gradlew test`
- De interfaz (requiere emulador): `./gradlew connectedAndroidTest`