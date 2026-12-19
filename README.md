# Mitaxi — App de Gestión para Conductores

Aplicación Android nativa para el control diario de ingresos, gastos, facturación, estadísticas, copias de seguridad y sincronización con flotas.

- **Versión actual**: `12.0.2` (`versionCode 81`)
- **Application ID**: `com.moham.taxi`
- **Compatibilidad**: Android 7.0 (`minSdk 24`) hasta Android 16 (`compileSdk` / `targetSdk 36`)

## Características principales

### Control diario y financiero
- Registro de carreras con plataforma de origen, método de pago, propinas, recargos y adjunto de foto de ticket (compresión WebP).
- Registro de gastos operativos (combustible, mantenimiento y otros) con foto de ticket.
- Navegación por jornada, semana, mes y año, con objetivo diario configurable.
- Estadísticas con gráficos de tendencia y desglose por plataforma y método de pago.

### Facturación, presupuestos y exportación
- Generación de facturas y presupuestos en PDF con datos fiscales configurables.
- Exportación y compartición de informes por rango de fechas en PDF y CSV.

### Copias de seguridad y sincronización con flotas
- Copias de seguridad locales completas o mensuales en formato `.blocal` (ZIP con datos y tickets) y restauración local.
- Copias de seguridad online en Google Drive.
- Vinculación opcional con una flota de **Taxi Management** (sincronización de carreras, gastos, plataformas y tickets con Firebase Auth, Firestore y Storage).

### Utilidades y experiencia de usuario
- Consulta de gasolineras más baratas por provincia y tipo de combustible.
- Temas claro y oscuro, y soporte multi-idioma.
- Comprobación de actualizaciones in-app mediante Google Play Core.

## Stack técnico

- **Lenguaje y UI**: Kotlin, Jetpack Compose, Material Design 3, Navigation Compose.
- **Persistencia local**: Room (SQLite) + Jetpack DataStore Preferences.
- **Asincronía**: Kotlin Coroutines, Flow y WorkManager.
- **Nube y sincronización**: Firebase (Auth, Firestore, Storage) y Google Drive API.
- **Documentos**: iText 7 (PDF) y exportación CSV.

## Estructura del proyecto

```text
app/src/main/java/com/moham/taxi/
├── config/                  # Configuración interna
├── data/
│   ├── AppDatabase.kt       # Base de datos Room
│   ├── Converters.kt        # TypeConverters de Room
│   ├── Migration.kt         # Migraciones de esquema SQLite
│   ├── dao/                 # DAOs de Room
│   ├── model/               # Entidades y modelos
│   ├── online/              # Sincronización Firebase y backup Google Drive
│   ├── repository/          # Repositorios de datos
│   └── service/             # Backup local, PDF, CSV, gasolineras, geocoding
├── ui/
│   ├── components/          # Componentes reutilizables de Compose
│   ├── navigation/          # Rutas y grafo de navegación
│   ├── screen/ / screens/   # Pantallas de la aplicación
│   ├── theme/               # Tema y paleta de colores
│   └── viewmodel/           # ViewModels y estado
├── utils/                   # Utilidades (imágenes WebP, PDF, fechas, formatos)
├── MainActivity.kt          # Actividad principal (ComponentActivity)
└── TaxxiApplication.kt      # Application, dependencias y configuración global
```

## Configuración para desarrollo

### Requisitos previos
- Android Studio (versión reciente compatible con AGP 8+ y Kotlin 2.0)
- JDK 17+
- Android SDK 36

### Archivos locales necesarios (no versionados)
1. **`local.properties`** en la raíz del módulo Android:
   ```properties
   sdk.dir=/ruta/a/tu/android/sdk
   ```
2. **`app/google-services.json`**: archivo de configuración de Firebase obtenido desde la consola de Firebase (necesario para compilar con el plugin `google-services`).
3. **Keystore de firma** (solo para compilaciones `release`): configurar las credenciales de firma fuera del control de versiones.

> No commitees nunca keystores, contraseñas ni credenciales privadas.

## Compilación y pruebas

```bash
# Compilar versión debug
./gradlew assembleDebug

# Instalar en dispositivo/emulador conectado
./gradlew installDebug

# Generar Android App Bundle (AAB) para Google Play
./gradlew bundleRelease

# Generar APK release
./gradlew assembleRelease

# Ejecutar tests unitarios
./gradlew test
```

## Contribución e incidencias

- Repositorio: `https://github.com/mohammedlahrouri/gestionTaxi`
- Issues y roadmap técnico: pestaña **Issues** del repositorio.

## Licencia

Este proyecto utiliza una **Licencia Source-Available de Evaluación y Contribución (Uso No Comercial)** — consulta el archivo [`LICENSE`](LICENSE) para ver los términos completos.

- **Permitido**: revisar el código, compilarlo localmente para inspección/pruebas y enviar Pull Requests al repositorio oficial.
- **Prohibido**: cualquier uso comercial (directo o indirecto) y la redistribución o publicación de copias o binarios sin autorización escrita del titular.
