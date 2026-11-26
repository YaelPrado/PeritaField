# PeritaField (Android)

App Android *offline-first* para levantar y resguardar indicios en campo. Kotlin + Jetpack Compose, Clean Architecture + MVVM, Hilt (KSP), Room y Retrofit. Su backend es [`peritafield-api`](../peritafield-api).

La estructura sigue el proyecto de referencia `kt_demohilt`. **Hoy solo está codificado `core/`** (más lo mínimo para compilar: `MainActivity`, `PeritaFieldApp`, tema, manifiesto y Gradle). Las features son carpetas vacías (`.gitkeep`) listas para llenarse.

- `minSdk 26` (Android 8), `compileSdk/targetSdk 35`, paquete `com.personal.peritafield`.
- Debug apunta a `http://10.0.2.2:3000/api/` (tu API local desde el emulador). Release, a `https://peritafield.44-206-23-174.sslip.io/api/`. Se cambian en `app/build.gradle.kts` (`API_BASE_URL`).

## Estructura

```
app/src/main/java/com/personal/peritafield/
├── PeritaFieldApp.kt, MainActivity.kt
├── core/                                  ← CODIFICADO
│   ├── common/        runCatchingCancellable
│   ├── di/            Qualifiers (@IoDispatcher, @MainDispatcher), DispatchersModule, NetworkModule
│   ├── network/       TokenProvider, InMemoryTokenProvider, AuthInterceptor
│   ├── storage/       EvidenceFileStorage (fotos y audios en almacenamiento privado)
│   ├── permissions/   AppPermission, PermissionGate
│   ├── hardware/
│   │   ├── HardwareState.kt, HardwareException.kt
│   │   ├── camera/        CameraX: vista previa + captura
│   │   ├── gps/           FusedLocationProviderClient
│   │   ├── orientation/   rumbo (TYPE_ROTATION_VECTOR)
│   │   └── microphone/    notas de voz (MediaRecorder) + dictado (SpeechRecognizer)
│   ├── navigation/    Screen, AppNavHost, MainAppScreen, PlaceholderScreen
│   └── database/      (vacío: AppDatabase de Room)
├── features/                              ← SOLO CARPETAS
│   ├── auth/  cases/  evidences/  sync/
│   │   ├── data/{datasources/{remote/{api,models,mapper},local},repositories}
│   │   ├── di/
│   │   ├── domain/{entities,repositories,usescases}
│   │   └── presentation/{components,screens,viewmodels}
└── ui/{theme, components}
```

Cada hardware sigue el patrón de la referencia: `domain` (interfaz + modelos, sin `android.*`), `data` (DataSource + Mapper + RepositoryImpl) y `di` (módulo Hilt con `@Binds`).

## Qué ofrece core

| Hardware | Interfaz de dominio | Notas |
| :-- | :-- | :-- |
| Cámara | `CameraRepository.capturePhoto()` + composable `CameraPreview()` | Foto en `filesDir/evidence/photos/<uuid>.jpg`. Calidad máxima. |
| GPS | `GpsRepository.getLocationStream()` / `getCurrentLocation()` | Descarta lecturas con precisión peor a 50 m (parámetro). Marca `isMock` si la ubicación es simulada. |
| Orientación | `OrientationRepository.getHeadingStream()` | Grados 0–360 + punto cardinal (N, NE, E, SE, S, SO, O, NO). Muestreo cada 200 ms y suavizado. Norte magnético. |
| Micrófono | `AudioRecorderRepository` (start / stop / cancel / `elapsedMs()`) | Graba `.m4a` (AAC), el formato que acepta la API; `durationMs` va como `audioDurationMs`. |
| Dictado | `SpeechRepository.listen("es-MX")` | Eventos `Listening`, `Partial`, `Final`, `Failure`. Prefiere modo sin conexión. |

Los errores de hardware llegan como excepciones y se convierten en estados con `asHardwareState()`: `SecurityException` → `PermissionRequired`, `HardwareUnavailableException` → `Unavailable`, otro → `Error`. Además existe `Idle` (aún no se usa) y `Active(dato)`.

### Ejemplo de uso en un ViewModel (futuro `CaptureEvidenceViewModel`)

```kotlin
@HiltViewModel
class CaptureEvidenceViewModel @Inject constructor(
    gps: GpsRepository,
    orientation: OrientationRepository,
    private val camera: CameraRepository,
    private val recorder: AudioRecorderRepository,
) : ViewModel() {
    val location: StateFlow<HardwareState<LocationModel>> = gps.getLocationStream()
        .asHardwareState()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HardwareState.Idle)

    val heading = orientation.getHeadingStream().asHardwareState()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HardwareState.Idle)

    fun takePhoto() = viewModelScope.launch { camera.capturePhoto() /* → agregar a la galería del indicio */ }
}
```

En la pantalla, cada permiso se pide en su momento:

```kotlin
PermissionGate(AppPermission.Camera, "Necesitamos la cámara para fotografiar el indicio.") {
    CameraPreview(Modifier.fillMaxSize())
}
```

## Avisos importantes

- **Código sin compilar.** Se escribió fuera de Android Studio (sin SDK), tomando versiones de `kt_demohilt`. Al abrir el proyecto pueden salir ajustes menores de imports o versiones; la primera sincronización de Gradle es la prueba.
- **Micrófono en segundo plano:** Android corta la grabación si la app pasa a segundo plano. El ViewModel que grabe debe llamar `stop()` / `cancel()` al salir de la pantalla.
- **Una sola fuente de micrófono:** no grabar nota de voz y dictar al mismo tiempo.
- **Ubicación:** requiere Google Play Services (FusedLocationProvider). Se exige la ubicación *precisa*.
- `NetworkModule` guarda el token en memoria (`InMemoryTokenProvider`); la feature `auth` lo reemplazará por uno persistente con la misma interfaz `TokenProvider`.
- Las pruebas de `src/test` usan fakes de todo el hardware (`core/fakes`) y cubren `CardinalDirection` y `HardwareState`. Se ejecutan con `./gradlew test`.

## Siguiente paso sugerido

1. `features/auth` (login/registro contra `/auth/*` y token persistente).
2. `core/database` + `features/cases` (Room como fuente de verdad, lista y detalle).
3. `features/evidences` (captura: `PermissionGate` + `CameraPreview` + GPS + rumbo + micrófono).
4. `features/sync` (subida con `@Multipart` y reintentos idempotentes con los UUID).
