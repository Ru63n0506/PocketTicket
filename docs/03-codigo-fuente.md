# 3. Código Fuente

## 3.1. Información del proyecto

| Dato | Valor |
|---|---|
| Nombre del proyecto | PocketTicket |
| Paquete | `com.app.pocketticket` |
| Lenguaje | Java |
| Plataforma | Android nativo |
| Versión de la aplicación | 1.0 (`versionCode` 1) |
| Repositorio | `https://github.com/Ru63n0506/PocketTicket` |
| Rama documentada | `master` |
| Commit base | `0b91a24` |
| Gestor de compilación | Gradle 8.7 |
| Plugin de Android | AGP 8.5.2 |
| SDK de compilación | 34 |
| SDK mínimo | 24 (Android 7.0) |
| Base de datos | SQLite, `pocketticket.db`, versión 4 |

## 3.2. Estructura del repositorio

```text
PocketTicket/
├── app/
│   ├── build.gradle
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/app/pocketticket/
│       │   ├── DatabaseHelper.java
│       │   ├── FotoUtils.java
│       │   ├── Gasto.java
│       │   ├── GastoAdapter.java
│       │   ├── HistorialFragment.java
│       │   ├── ImagenUtils.java
│       │   ├── InicioFragment.java
│       │   ├── MainActivity.java
│       │   ├── Montos.java
│       │   ├── NuevoGastoActivity.java
│       │   ├── PantallaRecargable.java
│       │   ├── Sesion.java
│       │   ├── SplashActivity.java
│       │   ├── UbicacionHelper.java
│       │   ├── Usuario.java
│       │   └── UsuariosFragment.java
│       └── res/
│           ├── color/
│           ├── drawable/
│           ├── layout/
│           ├── menu/
│           ├── mipmap-*/
│           ├── values/
│           └── xml/
├── build.gradle
├── settings.gradle
├── gradle.properties
├── gradle/wrapper/
└── docs/
```

## 3.3. Arquitectura general

La aplicación utiliza una arquitectura sencilla de tres capas, adecuada para un proyecto Android de tamaño pequeño y sin servicios remotos:

1. **Capa de presentación:** actividades, fragmentos, adaptador y layouts XML.
2. **Capa de dominio/modelo:** clases `Usuario` y `Gasto`.
3. **Capa de datos y utilidades:** `DatabaseHelper`, `Sesion`, `FotoUtils`, `ImagenUtils`, `UbicacionHelper` y `Montos`.

`MainActivity` actúa como contenedor de los tres fragmentos principales. La comunicación entre pantallas se realiza mediante llamadas directas a la actividad contenedora (`MainActivity.recargarPantallas()`), la interfaz `PantallaRecargable` y el estado compartido del usuario activo en `SharedPreferences`.

<figure>
  <img src="diagramas/arquitectura.svg" alt="Arquitectura por capas de PocketTicket">
  <figcaption>Figura 15. Arquitectura general y dependencias principales.</figcaption>
</figure>

### 3.3.1. Decisiones de diseño

| Decisión | Motivo |
|---|---|
| Una sola actividad principal con tres fragmentos | Evita duplicar la barra inferior y conserva el estado de cada pestaña. |
| `NuevoGastoActivity` independiente | El formulario requiere una pantalla completa y un flujo de cámara propio. |
| `SQLiteOpenHelper` con instancia única | Centraliza el acceso a datos y evita abrir varias conexiones. |
| `SharedPreferences` para el usuario activo | Es un dato pequeño, local y de lectura frecuente. |
| `FileProvider` para la cámara | Android exige una URI segura para compartir el archivo temporal con la aplicación de cámara. |
| Interfaz `PantallaRecargable` | Permite actualizar las tres pestañas después de un cambio de usuario o de datos. |
| `GastoAdapter` con `RecyclerView` | El historial puede crecer y necesita reciclaje de vistas. |
| Cálculo del saldo en consulta | Evita mantener un saldo duplicado que pueda desincronizarse. |

## 3.4. Tecnologías y dependencias

| Dependencia | Versión | Uso |
|---|---|---|
| AndroidX AppCompat | 1.6.1 | Compatibilidad de actividades y temas. |
| AndroidX RecyclerView | 1.3.2 | Lista del historial. |
| AndroidX Core | 1.12.0 | Utilidades de compatibilidad y `FileProvider`. |
| Lifecycle ViewModel SavedState | 2.7.0 | Soporte de estado y ciclo de vida. |
| Material Components | 1.11.0 | `BottomNavigationView` y componentes visuales. |
| SQLite | Incluido en Android | Persistencia local. |
| Java | 8 (source/target) | Lenguaje del proyecto. |

## 3.5. Configuración de compilación

### 3.5.1. `build.gradle` raíz

```groovy
plugins {
    id 'com.android.application' version '8.5.2' apply false
}
```

### 3.5.2. `app/build.gradle`

```groovy
android {
    namespace 'com.app.pocketticket'
    compileSdk 34

    defaultConfig {
        applicationId "com.app.pocketticket"
        minSdk 24
        targetSdk 34
        versionCode 1
        versionName "1.0"
    }

    compileOptions {
        sourceCompatibility JavaVersion.VERSION_1_8
        targetCompatibility JavaVersion.VERSION_1_8
    }
}
```

### 3.5.3. Manifiesto

El manifiesto declara:

- Permisos `CAMERA`, `ACCESS_FINE_LOCATION`, `ACCESS_COARSE_LOCATION` y `WRITE_EXTERNAL_STORAGE` (este último limitado a API 28).
- `SplashActivity` como actividad de lanzamiento, exportada y en orientación vertical.
- `MainActivity` y `NuevoGastoActivity` no exportadas y en orientación vertical.
- Un `FileProvider` con autoridad `${applicationId}.fileprovider` y las rutas de `file_paths.xml`.
- Tema `Theme.PocketTicket` y tema específico `Theme.PocketTicket.Splash`.

## 3.6. Descripción de clases

### 3.6.1. `SplashActivity`

**Responsabilidad:** mostrar la pantalla de presentación y abrir `MainActivity` después de 3500 ms.

| Método | Descripción |
|---|---|
| `onCreate(Bundle)` | Infla `activity_splash.xml` y programa la apertura de la pantalla principal con `Handler.postDelayed`. |
| `onDestroy()` | Elimina la tarea pendiente para evitar abrir una actividad destruida. |

### 3.6.2. `MainActivity`

**Responsabilidad:** contener la barra inferior y alternar entre los fragmentos `InicioFragment`, `HistorialFragment` y `UsuariosFragment`.

| Método | Descripción |
|---|---|
| `onCreate(Bundle)` | Configura la barra, crea los fragmentos la primera vez o restaura la pestaña activa. |
| `onSaveInstanceState(Bundle)` | Guarda la etiqueta de la pantalla activa. |
| `onResume()` | Llama a `recargarPantallas()` para refrescar los datos. |
| `recargarPantallas()` | Recorre los fragmentos y ejecuta `recargar()` en los que implementan `PantallaRecargable`. |
| `configurarBarra()` | Asocia cada ítem del menú con su fragmento. |
| `crearPantallas()` | Agrega los tres fragmentos y oculta Gastos y Usuario. |
| `mostrarPantalla(String)` | Oculta los demás fragmentos, muestra el destino y lo recarga. |
| `idDe(String)` | Convierte una etiqueta interna en el identificador del menú. |

### 3.6.3. `InicioFragment`

**Responsabilidad:** mostrar el resumen del usuario activo y ofrecer las acciones de cámara, gasto manual y saldo.

| Método | Descripción |
|---|---|
| `onCreate(Bundle)` | Obtiene la instancia de la base de datos y registra los lanzadores de cámara y permiso. |
| `onViewCreated(...)` | Vincula vistas y asigna los listeners de los botones. |
| `recargar()` | Consulta usuario, total gastado y cantidad de gastos; actualiza saldo y resumen. |
| `solicitarCamara()` | Verifica el permiso y lo solicita si es necesario. |
| `abrirCamara()` | Crea el archivo temporal, obtiene su URI y abre la cámara. |
| `procesarFoto(boolean)` | Valida la foto y abre el formulario con la URI y la ruta. |
| `abrirFormulario(String[])` | Inicia `NuevoGastoActivity` con extras opcionales. |
| `mostrarDialogoSaldo()` | Infla el diálogo, valida el monto y actualiza el saldo. |
| `mostrarDialogoPermiso()` | Explica el rechazo del permiso y ofrece abrir los ajustes. |

**Estado guardado:** `KEY_URI` y `KEY_RUTA` conservan la fotografía pendiente si el sistema recrea el fragmento.

### 3.6.4. `HistorialFragment`

**Responsabilidad:** mostrar y administrar los gastos del usuario activo.

| Método | Descripción |
|---|---|
| `onViewCreated(...)` | Configura el `RecyclerView`, el adaptador y el estado vacío. |
| `recargar()` | Consulta los últimos 100 gastos y actualiza la lista. |
| `onEliminar(Gasto)` | Muestra la confirmación de eliminación. |
| `onVerFoto(Gasto)` | Carga la imagen y abre el diálogo de fotografía. |
| `eliminarGasto(Gasto)` | Elimina el registro, borra la foto y recarga la lista. |

### 3.6.5. `UsuariosFragment`

**Responsabilidad:** seleccionar el usuario activo y administrar los perfiles.

| Método | Descripción |
|---|---|
| `recargar()` | Consulta todos los usuarios y actualiza el `Spinner` sin disparar eventos durante la carga. |
| `usuarioActual()` | Obtiene el usuario activo desde la sesión y la base de datos. |
| `mostrarDialogoUsuario(Usuario)` | Abre el diálogo de alta o edición y valida el nombre. |
| `confirmarEliminar()` | Verifica que no sea el último usuario y solicita confirmación. |
| `eliminarUsuario(Usuario)` | Elimina gastos, fotos y usuario; selecciona o crea un reemplazo. |
| `notificarActividad()` | Solicita a `MainActivity` recargar las demás pantallas. |

### 3.6.6. `NuevoGastoActivity`

**Responsabilidad:** capturar y guardar un gasto con concepto, monto, fotografía opcional y ubicación.

| Método | Descripción |
|---|---|
| `onCreate(Bundle)` | Obtiene el usuario activo, recupera extras, vincula vistas y configura permisos. |
| `mostrarFoto()` | Decodifica y muestra la vista previa si existe una URI. |
| `buscarUbicacion()` | Verifica el permiso y solicita ubicación. |
| `procesarPermisos(Map)` | Interpreta el resultado de los permisos y solicita la ubicación si se concedió. |
| `pedirUbicacion()` | Llama a `UbicacionHelper.obtener()` y actualiza el texto de estado. |
| `guardar()` | Valida concepto, monto y saldo; inserta el gasto y finaliza. |
| `cancelar()` | Borra la foto temporal si no se guardó y finaliza. |
| `fechaActual()` | Genera la fecha con formato `dd/MM/yyyy HH:mm`. |

### 3.6.7. `GastoAdapter`

**Responsabilidad:** renderizar cada fila del historial y cargar las miniaturas de forma asíncrona.

| Elemento | Descripción |
|---|---|
| `OnGastoListener` | Contrato con `onEliminar()` y `onVerFoto()`. |
| `actualizarLista(List<Gasto>)` | Reemplaza el contenido y notifica al `RecyclerView`. |
| `onCreateViewHolder(...)` | Infla `item_gasto.xml`. |
| `onBindViewHolder(...)` | Asigna concepto, fecha, monto, ubicación y eventos. |
| `cargarMiniatura(...)` | Decodifica la imagen en un ejecutor de dos hilos y actualiza la vista en el hilo principal. |

La miniatura se limita a 250 px, se usa `CENTER_CROP` cuando hay imagen y `CENTER_INSIDE` cuando no la hay. La etiqueta `tag` de la vista evita asignar una imagen que ya no corresponde a la fila reciclada.

### 3.6.8. `DatabaseHelper`

**Responsabilidad:** crear, migrar y consultar la base de datos SQLite.

| Método | Descripción |
|---|---|
| `getInstancia(Context)` | Devuelve una instancia única con doble verificación. |
| `onConfigure(SQLiteDatabase)` | Activa las llaves foráneas. |
| `onCreate(SQLiteDatabase)` | Crea las tablas, índices y el usuario inicial. |
| `onUpgrade(...)` | Migra de versiones anteriores y agrega la columna `ubicacion` en la versión 4. |
| `crearUsuario(...)` | Inserta un usuario con saldo inicial. |
| `obtenerTodosLosUsuarios()` | Lista los usuarios ordenados por `id`. |
| `obtenerUsuario(long)` | Busca un usuario por identificador. |
| `contarUsuarios()` | Cuenta los usuarios registrados. |
| `actualizarUsuario(...)` | Actualiza nombre y correo. |
| `sumarSaldoUsuario(...)` | Incrementa el saldo base. |
| `eliminarUsuario(...)` | Elimina gastos y usuario en una transacción. |
| `insertarGasto(...)` | Inserta un gasto con foto y ubicación opcionales. |
| `obtenerGastosDeUsuario(...)` | Lista todos los gastos de un usuario. |
| `obtenerUltimosGastosDeUsuario(...)` | Lista los gastos con límite. |
| `obtenerTotalGastosDeUsuario(...)` | Suma los montos de los gastos. |
| `contarGastosDeUsuario(...)` | Cuenta los gastos. |
| `eliminarGasto(...)` | Elimina un gasto validando el usuario. |

### 3.6.9. Modelos

- **`Usuario`:** `id`, `nombre`, `correo`, `saldo`. Es un POJO con getters y setters.
- **`Gasto`:** `id`, `usuarioId`, `concepto`, `monto`, `fecha`, `imagenUri`, `ubicacion`. Incluye `tieneImagen()` y `tieneUbicacion()`.

### 3.6.10. Utilidades

| Clase | Responsabilidad |
|---|---|
| `Sesion` | Guarda y valida el usuario activo en `SharedPreferences`. |
| `Montos` | Parsea montos (acepta `$`, espacios y coma decimal) y los formatea en `es_MX`. |
| `FotoUtils` | Crea archivos de ticket, obtiene URIs con `FileProvider` y borra archivos. |
| `ImagenUtils` | Decodifica imágenes con muestreo y configuración `RGB_565`. |
| `UbicacionHelper` | Solicita la ubicación, aplica un tiempo máximo y geocodifica la dirección. |
| `PantallaRecargable` | Interfaz con `recargar()` para las pantallas que dependen de datos. |

## 3.7. Flujos de ejecución

### 3.7.1. Arranque

1. `SplashActivity.onCreate()` infla la pantalla y programa la apertura de `MainActivity`.
2. `MainActivity.onCreate()` infla el contenedor, configura la barra y crea los fragmentos.
3. `InicioFragment.recargar()` obtiene el usuario activo y calcula el saldo disponible.
4. Los fragmentos de Gastos y Usuario se crean ocultos.

### 3.7.2. Registro de un gasto con fotografía

<figure>
  <img src="diagramas/secuencia-registro.svg" alt="Secuencia de registro de un gasto">
  <figcaption>Figura 16. Secuencia de colaboración entre la interfaz, la cámara, la ubicación y la base de datos.</figcaption>
</figure>

### 3.7.3. Cambio de usuario

1. `UsuariosFragment` detecta la selección del `Spinner`.
2. Guarda el `id` en `Sesion`.
3. Llama a `MainActivity.recargarPantallas()`.
4. `InicioFragment`, `HistorialFragment` y `UsuariosFragment` vuelven a consultar sus datos.
5. El panel y el historial muestran la información del nuevo perfil.

### 3.7.4. Eliminación de un usuario

1. `UsuariosFragment` verifica que exista más de un usuario.
2. Obtiene los gastos del usuario para borrar sus fotos.
3. `DatabaseHelper.eliminarUsuario()` elimina gastos y usuario en una transacción.
4. Se eliminan los archivos de imagen.
5. Se selecciona el primer usuario restante o se crea “Usuario principal”.
6. Se actualiza la sesión y se recargan las pantallas.

## 3.8. Persistencia y archivos

| Recurso | Ubicación | Contenido |
|---|---|---|
| Base de datos | `pocketticket.db` en el almacenamiento privado | Usuarios y gastos. |
| Preferencias | `SharedPreferences` llamado `sesion` | `usuario_id` del perfil activo. |
| Fotografías | `getExternalFilesDir(DIRECTORY_PICTURES)/tickets` o `files/tickets` | Archivos `TICKET_yyyyMMdd_HHmmss.jpg`. |
| URI compartida | `FileProvider` con autoridad `com.app.pocketticket.fileprovider` | Acceso temporal de la cámara al archivo. |

Las fotografías no se guardan en la galería pública. Si el usuario cancela el formulario, el archivo temporal se elimina. Si elimina un gasto o un usuario, también se eliminan las imágenes asociadas.

## 3.9. Manejo de permisos y ubicación

- **Cámara:** se comprueba con `ContextCompat.checkSelfPermission`; si no está concedido, se lanza `RequestPermission`.
- **Ubicación:** se solicitan `ACCESS_FINE_LOCATION` y `ACCESS_COARSE_LOCATION` con `RequestMultiplePermissions`.
- **Ubicación reciente:** si la última ubicación tiene menos de 10 minutos, se usa directamente.
- **Ubicación actual:** se intenta con `getCurrentLocation` en Android 11+ o `requestSingleUpdate` en versiones anteriores.
- **Tiempo máximo:** después de 8 segundos se usa la última ubicación conocida o se devuelve `null`.
- **Geocodificación:** se ejecuta en un hilo secundario; en Android 13+ se usa la API asíncrona `GeocodeListener`.
- **Fallback:** si no hay dirección, se guardan las coordenadas con formato `latitud, longitud` con cuatro decimales.

## 3.10. Validaciones y manejo de errores

| Validación | Implementación |
|---|---|
| Concepto obligatorio | `NuevoGastoActivity.guardar()` comprueba que el texto no esté vacío. |
| Monto mayor a cero | `Montos.valido()` comprueba `monto > 0`, no NaN y no infinito. |
| Saldo suficiente | Compara el monto con `usuario.saldo - totalGastado`. |
| Nombre de usuario obligatorio | `UsuariosFragment` valida antes de crear o actualizar. |
| Último usuario | `contarUsuarios() <= 1` impide la eliminación. |
| Foto válida | Comprueba que el archivo exista, tenga tamaño y que la URI no sea nula. |
| Errores de base de datos | Los métodos de escritura capturan excepciones y devuelven `-1` o `false`. |

## 3.11. Compilación y ejecución

### 3.11.1. Requisitos

- Android Studio con JDK 21 o compatible.
- Android SDK con la plataforma 34 instalada.
- Gradle 8.7 (se descarga mediante el wrapper).

### 3.11.2. Comandos

```bash
# Compilar la variante de depuración
./gradlew assembleDebug

# Instalar en un dispositivo o emulador conectado
./gradlew installDebug

# Limpiar y compilar
./gradlew clean assembleDebug
```

El APK de depuración se genera en:

```text
app/build/outputs/apk/debug/app-debug.apk
```

### 3.11.3. Nota de configuración local

En el entorno de desarrollo utilizado para esta documentación fue necesario ajustar dos archivos locales, que no forman parte de la lógica de la aplicación:

- `local.properties` con `sdk.dir` apuntando al SDK de Android.
- `.gradle/config.properties` con `java.home` apuntando al JDK utilizado por Gradle.

También se debe verificar que `gradlew` tenga permiso de ejecución.

## 3.12. Inventario de archivos fuente

| Archivo | Líneas | Tipo |
|---|---:|---|
| `DatabaseHelper.java` | 423 | Acceso a datos |
| `FotoUtils.java` | 90 | Utilidad |
| `GastoAdapter.java` | 160 | Adaptador |
| `Gasto.java` | 75 | Modelo |
| `HistorialFragment.java` | 151 | Fragmento |
| `ImagenUtils.java` | 65 | Utilidad |
| `InicioFragment.java` | 294 | Fragmento |
| `MainActivity.java` | 146 | Actividad |
| `Montos.java` | 43 | Utilidad |
| `NuevoGastoActivity.java` | 206 | Actividad |
| `PantallaRecargable.java` | 5 | Interfaz |
| `Sesion.java` | 48 | Utilidad |
| `SplashActivity.java` | 40 | Actividad |
| `UbicacionHelper.java` | 278 | Utilidad |
| `Usuario.java` | 40 | Modelo |
| `UsuariosFragment.java` | 282 | Fragmento |

## 3.13. Limitaciones técnicas y mejoras sugeridas

- **Pruebas automatizadas:** el proyecto no incluye pruebas unitarias ni de instrumentación; se recomienda agregar pruebas para `Montos`, `DatabaseHelper` y los flujos principales.
- **Fechas:** la fecha se almacena como texto de presentación, lo que dificulta ordenar y filtrar por rango. Se recomienda almacenar un valor ISO 8601 o una marca de tiempo.
- **Dinero:** se utilizan `double` para los montos. Para producción financiera conviene usar enteros de centavos o `BigDecimal`.
- **Arquitectura:** no se utiliza un `ViewModel` ni un repositorio formal; la lógica de datos está acoplada a los fragmentos.
- **Edición de gastos:** no existe una pantalla para modificar un gasto ya registrado.
- **Reportes:** no hay exportación ni gráficas.
- **Concurrencia:** las operaciones de base de datos se ejecutan en el hilo principal; para volúmenes mayores conviene moverlas a un hilo de trabajo.
- **Seguridad:** las fotografías están en almacenamiento privado, pero no se cifran.
- **Accesibilidad:** se pueden agregar pruebas con TalkBack y mejorar la navegación por teclado.
