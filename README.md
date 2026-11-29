# 🐾 Veterinaria Asher

Aplicación Android para la **Veterinaria Asher** de Pereira. Cada dueño tiene su cuenta y registra a sus mascotas con foto, raza y redes sociales. También puede agendar citas en línea sin choques de horario, recibir consejos de cuidado según el clima y, en una urgencia, **agitar el teléfono** para contactar por WhatsApp a veterinarias reales de Pereira, ordenadas por las que están abiertas y más cerca.

**Problema:** en una veterinaria de barrio las citas se agendan por teléfono o WhatsApp y a veces se cruzan. Además, los datos de las mascotas se pierden y, en una urgencia nocturna, el dueño no sabe a quién llamar.
**Solución:** una app donde cada cliente tiene su cuenta, sus mascotas y sus citas, con información útil para cuidar a su mascota todos los días y ayuda inmediata en emergencias.

> Proyecto final, tercer corte · Desarrollo de Aplicativos Móviles
> Kotlin · Jetpack Compose · Room · Retrofit · Sensores · Cámara

📲 **Descargar el APK:** [`apk/VeterinariaAsher.apk`](apk/VeterinariaAsher.apk) (en GitHub: abre el archivo y toca **Download raw file**). Corresponde a la última versión del código de este repositorio.

---

## ✅ Requisitos del proyecto y dónde están

| Requisito | Implementación | Código |
|---|---|---|
| **API propia, CRUD remoto** | Citas en **MockAPI**: GET (listar/obtener), POST (agendar), PUT (editar), DELETE (cancelar). Bloquea horarios ya reservados | `data/remote/CitaApi.kt`, `data/repository/CitaRepository.kt`, `ui/screens/citas/` |
| **Segunda API externa** | **Open-Meteo**: clima actual y de 3 días en Pereira, convertido en consejos de cuidado | `data/remote/ClimaApi.kt`, `data/repository/ClimaRepository.kt`, `ui/screens/clima/` |
| **Room** | Usuarios y mascotas (foto, raza, edad, redes sociales) en `vetcare.db`, con migraciones que conservan los datos | `data/local/` |
| **Login y multiusuario** | 2 usuarios de prueba + registro de cuentas nuevas. Mascotas y citas dependen del usuario activo | `ui/screens/login/`, `data/session/SesionManager.kt` |
| **Sensor físico** | **Acelerómetro**: agitar el teléfono abre Emergencia con veterinarias reales de Pereira | `ui/sensor/DetectorAgitado.kt`, `ui/screens/emergencia/` |
| **Cámara** | Foto de la mascota, guardada en el almacenamiento interno y asociada a su registro en Room | `ui/screens/mascotas/SeccionFoto.kt`, `data/local/AlmacenFotos.kt` |
| **Robustez** | Carga, vacío, error y reintento; validaciones; bloqueo de doble envío; permisos; sensor no disponible | ver sección *Robustez* |

---

## 📱 Funcionalidades

| Pantalla | Qué hace |
|---|---|
| **Bienvenida** | Presenta la veterinaria con la foto del golden retriever y el botón **Comenzar** |
| **Iniciar sesión / Crear cuenta** | Login con validación y registro de usuarios nuevos (usuario único, contraseña de mínimo 4 caracteres y confirmación). Botón **← Volver** |
| **Inicio** | Saludo con el nombre del usuario, **Agendar cita**, tarjeta de emergencia y catálogo de servicios con precio y detalle |
| **Mascotas** | Lista, crear, editar y eliminar. Especie **Perro / Gato / Otro** (el animal se escribe), **raza** en lista desplegable (6 comunes de perro y 6 de gato, más Criollo y Otra), edad en **días, meses o años**, **foto** y **redes sociales** (TikTok, Instagram, Facebook, YouTube) |
| **Citas** | Agendar, editar y cancelar en el servidor. Las horas ya reservadas por cualquier usuario aparecen como **Ocupado**. Al guardar sale la confirmación *"¡Tu cita ha sido agendada!"* |
| **Clima** | Clima de Pereira y consejos de cuidado; algunos abren directamente el formulario de cita del servicio sugerido |
| **Emergencia** | Veterinarias reales con WhatsApp, llamada, ruta y mapa, ordenadas por abiertas ahora y cercanía |

---

## 👤 Usuarios de prueba

| Usuario | Contraseña | Nombre |
|---|---|---|
| `asher` | `1234` | Asher |
| `maria` | `1234` | María |

Se crean automáticamente en Room al abrir la app por primera vez. También se pueden crear cuentas nuevas con **¿Eres nuevo? Regístrate**. Cada usuario ve **solo sus mascotas y sus citas**. Al tocar **Salir** se borra el historial de pantallas y el siguiente usuario no ve nada del anterior. La sesión se mantiene al cerrar y reabrir la app.

---

## 🌐 APIs

### 1. API propia: citas en MockAPI (CRUD completo)

URL del proyecto: `https://6b0bba534c1437f1e5144df7.mockapi.io/api/v1/` (configurada en `data/remote/ApiConfig.kt`).

Recurso `citas`:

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
| Horarios ocupados | `GET /citas?fecha={fecha}` | Al elegir la fecha: bloquea las horas ya reservadas (solo se usan las horas, no los datos de otros usuarios) |
| Crear | `POST /citas` | **Agendar cita** (Inicio, detalle del servicio, Clima o pestaña Citas) |
| Actualizar | `PUT /citas/{id}` | **Editar** → Guardar cambios |
| Eliminar | `DELETE /citas/{id}` | **Cancelar cita** (con confirmación) |

Antes de enviar, la app vuelve a consultar el horario. Si otra persona lo reservó un instante antes, avisa *"El horario ya fue reservado"* y no crea la cita.

<details>
<summary>Usar otro proyecto de MockAPI</summary>

1. Crea un proyecto en <https://mockapi.io> con API Prefix `/api/v1`.
2. Crea el recurso **`citas`** con los campos `usuario`, `mascota`, `servicio`, `fecha`, `hora`, `notas` y `estado`. Deja **0** registros de ejemplo.
3. Pega la URL en `app/src/main/java/com/veterinariaasher/app/data/remote/ApiConfig.kt` (debe terminar en `/`).
</details>

### 2. API externa: Open-Meteo (clima)

- `GET https://api.open-meteo.com/v1/forecast?latitude=4.8133&longitude=-75.6961&current=...&daily=...`
- Gratis y **sin clave**. Es independiente de MockAPI.
- **Para qué sirve en el negocio:** el clima de Pereira se convierte en recomendaciones para el dueño: golpe de calor (≥ 28 °C), índice UV alto, lluvia (secar las patas para evitar hongos), humedad alta (sugiere **Peluquería** con baño medicado) y frío (sugiere **Consulta General**). Los consejos con servicio tienen un botón que abre el formulario de cita.
- Maneja los estados **cargando**, **sin datos** y **error** con botón *Reintentar*.

---

## 📳 Sensor: acelerómetro → emergencia

- Al **agitar el teléfono dos veces seguidas** (o con el botón **Ayuda** de Inicio) se abre la pantalla **Emergencia veterinaria**.
- **Para qué sirve:** en una urgencia el dueño está nervioso. Agitar el teléfono es más rápido que buscar números.
- **Disponibilidad:** si el teléfono no tiene acelerómetro, la tarjeta de Inicio lo indica y queda el botón **Ayuda**.
- **Ciclo de vida:** el sensor se registra en `ON_RESUME` y se libera en `ON_PAUSE`, así no gasta batería en segundo plano. Solo funciona con sesión iniciada y se desactiva dentro de la pantalla de Emergencia.
- Se piden dos sacudidas fuertes (> 2,5 g) en menos de 1 s, con una espera de 3 s entre avisos para evitar falsas alarmas.

### Veterinarias de emergencia (datos reales)

WhatsApp y horario verificados en la **página oficial** de cada clínica (noviembre de 2026). Están en `data/model/Veterinarias.kt`.

| Clínica | WhatsApp | Horario |
|---|---|---|
| MascoVet | 312 612 8385 · 321 792 4092 | Urgencias 24 h |
| Animales Mágicos | 311 679 0321 | Todos los días, 24 h |
| ASVET Pereira | 300 749 3929 | Por confirmar |
| Clinimascotas | 321 926 9095 | Mar–Dom 8 a. m.–9 p. m. |
| Veterinaria Felican | 318 804 1816 · 315 729 6833 | Lun–Sáb 8 a. m.–7 p. m. |

- **Orden:** primero las **abiertas ahora** y luego la **más cercana**, usando la ubicación del teléfono si el usuario da permiso. Sin permiso, la pantalla sigue funcionando.
- **Botones:** **WhatsApp** (con el mensaje de urgencia ya escrito), **Otro WhatsApp**, **Llamar** (abre el marcador, sin permiso de llamadas) y **Cómo llegar** (Google Maps).
- **Mapa:** OpenStreetMap con osmdroid, sin clave de API. Muestra solo estas veterinarias y la posición del usuario. La app se identifica como `VeterinariaAsher/1.0` y guarda el mapa en caché, como exige la política de uso de OpenStreetMap.

---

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
| Formularios | Campos obligatorios, edad con rango según la unidad (0–90 días, 1–24 meses, 1–40 años), fechas pasadas bloqueadas, notas de máx. 200 caracteres, enlaces de redes sociales validados |
| Envíos duplicados | Botones deshabilitados mientras se guarda (login, registro, mascota, cita, cancelar) y después de confirmar la cita |
| Citas en el mismo horario | Horas ocupadas bloqueadas y nueva verificación justo antes de enviar |
| Cambio de usuario | Se limpian las pantallas y los ViewModels; los datos se filtran por el usuario activo |
| Permisos denegados | Cámara: explicación y acceso a Ajustes. Ubicación: la lista de emergencia funciona sin distancias |
| Sensor no disponible | Aviso y botón alternativo **Ayuda** |
| Entrar/salir de cámara o sensor | La ruta de la foto sobrevive a la rotación; el sensor y el mapa se pausan al salir |
| Actualizaciones de la app | Migraciones de Room (v2→v3→v4) que conservan las mascotas existentes |

---

## 🏗️ Arquitectura

Pantallas Compose → **ViewModel** → **Repository** → (Room | Retrofit)

```
app/src/main/java/com/veterinariaasher/app/
├── MainActivity.kt
├── VetApp.kt                  # Application: crea el AppContainer y los usuarios de prueba
├── AppContainer.kt            # Inyección de dependencias manual
├── data/
│   ├── model/                 # Servicios, razas, unidades de edad, redes sociales, veterinarias
│   ├── local/                 # Room: VetDatabase, entidades, DAOs, migraciones, AlmacenFotos
│   ├── remote/                # Retrofit: CitaApi (MockAPI), ClimaApi (Open-Meteo)
│   ├── repository/            # UsuarioRepository, MascotaRepository, CitaRepository, ClimaRepository
│   └── session/               # SesionManager (usuario activo)
└── ui/
    ├── navigation/            # NavHost, rutas y barra inferior
    ├── components/            # Estados de carga/vacío/error, botón Volver, botones de redes
    ├── sensor/                # Detector de agitado (acelerómetro)
    ├── screens/               # bienvenida, login, inicio, mascotas, citas, clima, emergencia
    └── theme/                 # Colores turquesa / azul marino / dorado de la marca
```

Librerías: Compose Material 3, Navigation Compose, Lifecycle ViewModel, Room 2.8 (KSP), Retrofit 2.11 + Gson, OkHttp, Coil 3 y osmdroid.

---

## ▶️ Cómo abrir y ejecutar

1. Clona el repositorio:
   ```
   git clone https://github.com/Ashertin/veterinariaAsher.git
   ```
2. En Android Studio: **File → Open** y selecciona la carpeta `veterinariaAsher` (la que contiene `settings.gradle.kts`).
3. Espera a que termine **Gradle Sync**.
4. Conecta el teléfono (con *Depuración USB* activada) o abre un emulador y pulsa ▶ **Run**.

### Generar el APK

**Build → Generate App Bundles or APKs → Generate APKs**. El archivo queda en `app/build/outputs/apk/debug/app-debug.apk`.
Desde la terminal: `gradlew assembleDebug`.

### Pruebas unitarias

`gradlew testDebugUnitTest` ejecuta **23 pruebas**:
- CRUD de citas y horarios ocupados contra un servidor simulado.
- Consejos del clima y lectura de la respuesta de Open-Meteo.
- Orden y horarios de las veterinarias de emergencia.
- Validación de enlaces de redes sociales.

---

## 🧪 Guion de demostración

1. Abre la app → **Comenzar** → inicia sesión como **asher / 1234** → Inicio muestra "¡Hola, Asher!".
2. **Mascotas → Agregar**: "Toby", Perro, raza **Labrador Retriever**, 3 **años**, **Tomar foto**, Instagram `@toby` → Guardar. Aparece con su foto y el botón de Instagram.
3. Inicio → **Vacunación → Agendar**: elige a Toby, la fecha y la hora → *"¡Tu cita ha sido agendada!"* → la cita aparece en **Citas** (POST + GET). Se puede ver también en mockapi.io → **Data**.
4. **Editar** la cita y cambiar la hora (PUT) → **Cancelar cita** (DELETE).
5. **Salir** → entra como **maria**: no ve a Toby ni las citas de Asher. Al agendar el mismo día, la hora de Asher aparece como **Ocupado**.
6. **Clima** → clima de Pereira y consejos del día.
7. **Agita el teléfono** → Emergencia con las veterinarias abiertas y más cercanas → **Mapa** → **WhatsApp** en la primera.
8. Cierra la app por completo y vuelve a abrirla: la sesión, las mascotas y la foto siguen ahí.
9. Activa el modo avión → Citas y Clima muestran "Sin conexión" y *Reintentar*.
