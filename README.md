# 🐾 Veterinaria Asher

Aplicación Android para la **Veterinaria Asher** (Pereira). Los dueños de mascotas pueden registrar a sus animales con foto, agendar y administrar citas en línea, revisar el clima del día con recomendaciones de cuidado y pedir ayuda de emergencia agitando el teléfono.

**Problema:** en una veterinaria de barrio las citas se agendan por teléfono o WhatsApp, se pierden datos de las mascotas y el dueño no sabe qué hacer en una urgencia.
**Solución:** una app donde cada cliente tiene su cuenta, sus mascotas y sus citas, con información útil para cuidar a su mascota todos los días.

> Proyecto final, tercer corte · Desarrollo de Aplicativos Móviles
> Kotlin · Jetpack Compose · Room · Retrofit · Sensores · Cámara

---

## ✅ Requisitos del proyecto y dónde están

| Requisito | Implementación | Código |
|---|---|---|
| **API propia, CRUD remoto** | Citas en **MockAPI**: GET (listar/obtener), POST (agendar), PUT (editar), DELETE (cancelar) | `data/remote/CitaApi.kt`, `data/repository/CitaRepository.kt`, `ui/screens/citas/` |
| **Segunda API externa** | **Open-Meteo**: clima actual y de 3 días en Pereira, convertido en consejos de cuidado | `data/remote/ClimaApi.kt`, `data/repository/ClimaRepository.kt`, `ui/screens/clima/` |
| **Room** | Usuarios y mascotas (con la ruta de su foto) en `vetcare.db`; persisten al cerrar la app | `data/local/` |
| **Login y multiusuario** | 2 usuarios de prueba. Mascotas y citas dependen del usuario activo | `ui/screens/login/`, `data/session/SesionManager.kt` |
| **Sensor físico** | **Acelerómetro**: agitar el teléfono abre la pantalla de emergencia con veterinarias reales de Pereira | `ui/sensor/DetectorAgitado.kt`, `ui/screens/emergencia/` |
| **Cámara** | Foto de la mascota, guardada en el almacenamiento interno y asociada a su registro en Room | `ui/screens/mascotas/SeccionFoto.kt`, `data/local/AlmacenFotos.kt` |
| **Robustez** | Estados de carga/vacío/error, reintentos, validación, bloqueo de doble envío, permisos, sensor no disponible | ver sección *Robustez* |

---

## 👤 Usuarios de prueba

| Usuario | Contraseña | Nombre |
|---|---|---|
| `asher` | `1234` | Asher |
| `maria` | `1234` | María |

Se crean automáticamente en Room al abrir la app por primera vez. Cada usuario ve **solo sus mascotas y sus citas**. Al pulsar **Salir** se borra el historial de pantallas, y el siguiente usuario no ve nada del anterior. La sesión se mantiene al cerrar y reabrir la app.

---

## 🌐 APIs

### 1. API propia: citas en MockAPI (CRUD completo)

Recurso `citas` con este modelo:

```json
{
  "id": "1",
  "usuario": "asher",
  "mascota": "Toby",
  "servicio": "Vacunación",
  "fecha": "2026-12-05",
  "hora": "10:00",
  "notas": "Le toca refuerzo de rabia",
  "estado": "Pendiente"
}
```

| Operación | Endpoint | En la app |
|---|---|---|
| Consultar | `GET /citas?usuario={usuario}` | Pestaña **Citas** (deslizar hacia abajo para actualizar) |
| Consultar una | `GET /citas/{id}` | Al tocar **Editar** |
| Crear | `POST /citas` | **Agendar cita** (Inicio, detalle del servicio, Clima o pestaña Citas) |
| Actualizar | `PUT /citas/{id}` | **Editar** → Guardar cambios |
| Eliminar | `DELETE /citas/{id}` | **Cancelar cita** (con confirmación) |

#### Configurar MockAPI (una sola vez)

1. Crea una cuenta gratis en <https://mockapi.io> y un proyecto nuevo (por ejemplo `vetcare`).
2. Crea un recurso llamado **`citas`** con estos campos (todos tipo *String*):
   `usuario`, `mascota`, `servicio`, `fecha`, `hora`, `notas`, `estado`.
   El campo `id` lo crea MockAPI solo. Deja el número de registros de ejemplo en **0**.
3. Copia la URL del proyecto (algo como `https://6750a1b2c3d4e5f6a7b8c9d0.mockapi.io/api/v1/`).
4. Pégala en `app/src/main/java/com/example/veterinariaasher/data/remote/ApiConfig.kt`:
   ```kotlin
   const val MOCKAPI_BASE_URL = "https://TU_ID.mockapi.io/api/v1/"   // debe terminar en /
   ```

Si la URL no está configurada, la pestaña Citas lo indica con un mensaje en lugar de fallar.

### 2. API externa: Open-Meteo (clima)

- `GET https://api.open-meteo.com/v1/forecast?latitude=4.8133&longitude=-75.6961&current=...&daily=...`
- Gratis y **sin clave**. Es independiente de MockAPI.
- **Para qué sirve en el negocio:** el clima de Pereira se convierte en recomendaciones para el dueño:
  golpe de calor (≥ 28 °C), índice UV alto, lluvia (secar patas para evitar hongos), humedad alta (sugiere **Peluquería** con baño medicado) y frío (sugiere **Consulta General**). Los consejos con servicio tienen un botón que abre directamente el formulario de cita.
- Maneja los estados **cargando**, **sin datos** y **error** con botón *Reintentar*.

---

## 📳 Sensor: acelerómetro → emergencia

- Al **agitar el teléfono dos veces seguidas** (o con el botón **Ayuda** de Inicio) se abre la pantalla **Emergencia veterinaria**.
- **Para qué sirve:** en una urgencia el dueño está nervioso. Agitar el teléfono es más rápido que buscar el número.
- **Disponibilidad:** si el teléfono no tiene acelerómetro, la tarjeta de Inicio lo indica y queda el botón **Ayuda**.
- **Ciclo de vida:** el sensor se registra en `ON_RESUME` y se libera en `ON_PAUSE`, así no gasta batería en segundo plano. Solo funciona con sesión iniciada.
- Se piden dos sacudidas fuertes (> 2,5 g) en menos de 1 s, y hay una espera de 3 s entre avisos para evitar falsas alarmas.
- La pantalla lista **veterinarias reales de Pereira** con su WhatsApp, verificado en la página oficial de cada clínica (nov. 2026): MascoVet y Animales Mágicos (24 horas), ASVET, Clinimascotas y Felican. Los datos están en `data/model/Veterinarias.kt`.
- Orden para la urgencia: primero las **abiertas ahora** (según su horario) y luego la **más cercana**, usando la ubicación del teléfono si el usuario da permiso. Sin permiso, la app sigue funcionando.
- Cada clínica tiene **WhatsApp** (con el mensaje de urgencia ya escrito), **Llamar** (abre el marcador, sin permiso de llamadas) y **Cómo llegar** (Google Maps).
- Pestaña **Mapa** con OpenStreetMap (osmdroid, sin clave de API) que muestra solo estas veterinarias y la posición del usuario.

## 📷 Cámara: foto de la mascota

1. **Mascotas → Agregar mascota** (o toca una existente) → **📷 Tomar foto**.
2. La primera vez se pide el permiso de cámara. Si se niega, se explica por qué hace falta. Si se negó para siempre, aparece **Abrir ajustes**.
3. La foto se guarda en el almacenamiento interno (`files/fotos/`) mediante `FileProvider`, y Room guarda su ruta en la mascota.
4. La foto aparece en la lista y en el formulario, **también después de cerrar y reabrir la app**.
5. Se manejan estos casos: cancelar la cámara, dispositivo sin app de cámara, rotación de pantalla, y fotos reemplazadas o descartadas (se borran del disco).

---

## 🛡️ Robustez

| Situación | Comportamiento |
|---|---|
| Carga de datos | Indicador de progreso con mensaje |
| Listas vacías | Mensaje y acción sugerida (sin mascotas → "Registrar mascota") |
| Sin internet / error del servidor | Mensaje claro y botón **Reintentar**. Si ya había datos, se conservan y se avisa con un snackbar |
| Formularios | Campos obligatorios, edad de 0 a 40, fechas pasadas bloqueadas en el calendario, notas de máx. 200 caracteres |
| Envíos duplicados | Botones deshabilitados mientras se guarda (login, mascota, cita, cancelar) |
| Cambio de usuario | Se limpian las pantallas y los ViewModels; los datos se filtran por el usuario activo |
| Permiso de cámara denegado | Explicación y acceso a Ajustes |
| Sensor no disponible | Aviso y botón alternativo |
| Entrar/salir de cámara o sensor | La ruta de la foto sobrevive a la rotación; el sensor se libera al salir |

---

## 🏗️ Arquitectura

Pantallas Compose → **ViewModel** → **Repository** → (Room | Retrofit)

```
app/src/main/java/com/example/veterinariaasher/
├── MainActivity.kt
├── VetApp.kt                  # Application: crea el AppContainer y los usuarios de prueba
├── AppContainer.kt            # Inyección de dependencias manual
├── data/
│   ├── model/                 # Catálogo de servicios
│   ├── local/                 # Room: VetDatabase, entidades, DAOs, AlmacenFotos
│   ├── remote/                # Retrofit: CitaApi (MockAPI), ClimaApi (Open-Meteo)
│   ├── repository/            # UsuarioRepository, MascotaRepository, CitaRepository, ClimaRepository
│   └── session/               # SesionManager (usuario activo)
└── ui/
    ├── navigation/            # NavHost, rutas y barra inferior
    ├── components/            # Estados de carga/vacío/error
    ├── sensor/                # Detector de agitado (acelerómetro)
    ├── screens/               # login, inicio, mascotas, citas, clima
    └── theme/
```

Librerías: Compose Material 3, Navigation Compose, Lifecycle ViewModel, Room 2.8 (KSP), Retrofit 2.11 + Gson, OkHttp, Coil 3.

---

## ▶️ Cómo abrir y ejecutar

1. Clona el repositorio:
   ```
   git clone https://github.com/Ashertin/veterinariaAsher.git
   ```
2. En Android Studio: **File → Open** y selecciona la carpeta `veterinariaAsher` (la que contiene `settings.gradle.kts`).
3. Espera a que termine **Gradle Sync**.
4. Configura la URL de MockAPI (ver arriba).
5. Conecta el teléfono (con *Depuración USB* activada) o abre un emulador y pulsa ▶ **Run**.

### Generar el APK

**Build → Generate App Bundles or APKs → Generate APKs**. El archivo queda en `app/build/outputs/apk/debug/app-debug.apk`.
Desde la terminal: `gradlew assembleDebug`.

### Pruebas unitarias

`gradlew testDebugUnitTest`: verifica el CRUD de citas contra un servidor simulado y los consejos del clima.

---

## 🧪 Guion de demostración

1. Inicia sesión como **asher** → Inicio muestra "¡Hola, Asher!".
2. **Mascotas → Agregar** "Toby", perro, 3 años → **Tomar foto** → Guardar.
3. Inicio → **Vacunación → Agendar** → elige a Toby, la fecha y la hora → la cita aparece en **Citas** (POST + GET).
4. **Editar** la cita y cambiar la hora (PUT) → **Cancelar cita** (DELETE).
5. **Clima** → muestra el clima de Pereira y los consejos del día.
6. **Agita el teléfono** → se abre Emergencia con las veterinarias abiertas y más cercanas; toca **WhatsApp** en la primera.
7. **Salir** → entra como **maria** → no ve a Toby ni las citas de Asher.
8. Cierra la app por completo y vuelve a abrirla → la sesión, las mascotas y la foto siguen ahí.
9. Activa el modo avión → la pestaña Citas muestra "Sin conexión" y *Reintentar*.
