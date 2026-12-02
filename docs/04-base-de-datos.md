# 4. Modelo de Base de Datos

## 4.1. Introducción

PocketTicket utiliza **SQLite**, el motor de base de datos embebido de Android, para almacenar la información de usuarios y gastos. La base de datos se llama `pocketticket.db`, se encuentra en el almacenamiento privado de la aplicación y se administra mediante la clase `DatabaseHelper`, que extiende `SQLiteOpenHelper`.

| Dato | Valor |
|---|---|
| Motor | SQLite |
| Nombre de la base | `pocketticket.db` |
| Versión del esquema | 4 |
| Clase administradora | `com.app.pocketticket.DatabaseHelper` |
| Llaves foráneas | Activadas en `onConfigure()` |
| Entidades | `usuarios`, `gastos` |
| Relación | Un usuario tiene muchos gastos (1:N) |

## 4.2. Modelo conceptual

El modelo conceptual se compone de dos entidades:

- **Usuario:** representa un perfil local con nombre, correo, saldo base y fecha de creación.
- **Gasto:** representa una erogación asociada a un usuario, con concepto, monto, fecha, fotografía opcional y ubicación opcional.

Un usuario puede tener cero o muchos gastos. Cada gasto pertenece exactamente a un usuario. La relación se implementa con la columna `gastos.usuario_id`, que referencia `usuarios.id` con `ON DELETE CASCADE`.

<figure>
  <img src="diagramas/modelo-er.svg" alt="Diagrama entidad-relación de PocketTicket">
  <figcaption>Figura 17. Diagrama entidad-relación de la base de datos de PocketTicket.</figcaption>
</figure>

### 4.2.1. Cardinalidad

| Relación | Cardinalidad | Participación |
|---|---|---|
| Usuario — Gasto | 1 : N | Un usuario puede registrar muchos gastos; un gasto pertenece a un solo usuario. |
| Usuario — Gasto | 1 : 0..N | Un usuario puede no tener gastos. |
| Gasto — Usuario | N : 1 | Todo gasto requiere un usuario existente. |

## 4.3. Modelo relacional

### 4.3.1. Tabla `usuarios`

| Columna | Tipo SQLite | Restricciones | Descripción |
|---|---|---|---|
| `id` | INTEGER | PRIMARY KEY AUTOINCREMENT | Identificador único del usuario. |
| `nombre` | TEXT | NOT NULL | Nombre visible del perfil. |
| `correo` | TEXT | — | Correo opcional; se guarda como cadena vacía si no se proporciona. |
| `saldo` | REAL | NOT NULL DEFAULT 5000 | Saldo base asignado al usuario. No es el saldo disponible final. |
| `creado_en` | TEXT | — | Marca de tiempo de creación en milisegundos desde epoch, almacenada como texto. |

### 4.3.2. Tabla `gastos`

| Columna | Tipo SQLite | Restricciones | Descripción |
|---|---|---|---|
| `id` | INTEGER | PRIMARY KEY AUTOINCREMENT | Identificador único del gasto. |
| `concepto` | TEXT | — | Nombre del comercio o descripción del gasto. |
| `monto` | REAL | — | Monto del gasto en pesos. |
| `fecha` | TEXT | — | Fecha y hora con formato `dd/MM/yyyy HH:mm`. |
| `imagen_uri` | TEXT | — | URI de la fotografía del ticket; puede ser `NULL`. |
| `ubicacion` | TEXT | — | Dirección corta o coordenadas; puede ser `NULL`. |
| `usuario_id` | INTEGER | NOT NULL DEFAULT 1, FOREIGN KEY | Usuario propietario del gasto. |

### 4.3.3. Diagrama relacional textual

```text
usuarios (id PK, nombre, correo, saldo, creado_en)
             │
             │ 1
             │
             │ N
gastos (id PK, concepto, monto, fecha, imagen_uri, ubicacion, usuario_id FK)
```

## 4.4. Diccionario de datos detallado

### 4.4.1. `usuarios.id`

- **Tipo:** entero de 64 bits.
- **Dominio:** entero positivo generado automáticamente.
- **Uso:** identificador del perfil y llave foránea en `gastos.usuario_id`.
- **Regla:** no se reutiliza después de una eliminación.

### 4.4.2. `usuarios.nombre`

- **Tipo:** texto.
- **Dominio:** cadena no vacía.
- **Uso:** se muestra en el panel, en el selector de usuarios y en los mensajes.
- **Validación:** la interfaz impide guardar un nombre vacío.

### 4.4.3. `usuarios.correo`

- **Tipo:** texto.
- **Dominio:** cadena vacía o correo electrónico.
- **Uso:** dato de contacto opcional.
- **Validación:** el campo usa `inputType="textEmailAddress"`, pero la base no impone unicidad ni formato.

### 4.4.4. `usuarios.saldo`

- **Tipo:** número real.
- **Dominio:** valor monetario.
- **Valor inicial:** 5000.0.
- **Uso:** saldo base del usuario. El saldo disponible se calcula como `saldo - SUM(gastos.monto)`.
- **Actualización:** se incrementa con la acción “Agregar saldo”; no se descuenta directamente al registrar un gasto.

### 4.4.5. `usuarios.creado_en`

- **Tipo:** texto.
- **Contenido:** `System.currentTimeMillis()` convertido a cadena.
- **Uso:** auditoría básica de creación.
- **Observación:** no se usa para ordenar ni para mostrar fechas.

### 4.4.6. `gastos.id`

- **Tipo:** entero de 64 bits.
- **Uso:** identificador del gasto y criterio de orden descendente del historial.

### 4.4.7. `gastos.concepto`

- **Tipo:** texto.
- **Dominio:** cadena no vacía.
- **Uso:** nombre del comercio o descripción.
- **Validación:** obligatorio en la interfaz.

### 4.4.8. `gastos.monto`

- **Tipo:** número real.
- **Dominio:** mayor que cero.
- **Uso:** cantidad gastada.
- **Validación:** `Montos.valido()` y comparación con el saldo disponible.

### 4.4.9. `gastos.fecha`

- **Tipo:** texto.
- **Formato:** `dd/MM/yyyy HH:mm` con la configuración regional del dispositivo.
- **Uso:** se muestra directamente en la lista.
- **Observación:** al ser texto, no se ordena cronológicamente en SQL; el historial se ordena por `id DESC`.

### 4.4.10. `gastos.imagen_uri`

- **Tipo:** texto.
- **Contenido:** URI `content://` generada por `FileProvider`, por ejemplo `content://com.app.pocketticket.fileprovider/tickets_externos/TICKET_20261201_183000.jpg`.
- **Uso:** cargar la miniatura y la fotografía ampliada.
- **Nulabilidad:** `NULL` cuando el gasto es manual.

### 4.4.11. `gastos.ubicacion`

- **Tipo:** texto.
- **Contenido:** dirección corta (por ejemplo, “Av. Juárez, Centro”) o coordenadas “19.4326, -99.1332”.
- **Uso:** mostrar el lugar del gasto.
- **Nulabilidad:** `NULL` si no hay permiso, proveedor o resultado.

### 4.4.12. `gastos.usuario_id`

- **Tipo:** entero de 64 bits.
- **Restricción:** `NOT NULL`, valor por defecto 1.
- **Llave foránea:** referencia `usuarios.id` con `ON DELETE CASCADE`.
- **Uso:** aislar los gastos por usuario.

## 4.5. DDL de creación

```sql
CREATE TABLE IF NOT EXISTS usuarios (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    nombre TEXT NOT NULL,
    correo TEXT,
    saldo REAL NOT NULL DEFAULT 5000,
    creado_en TEXT
);

CREATE TABLE IF NOT EXISTS gastos (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    concepto TEXT,
    monto REAL,
    fecha TEXT,
    imagen_uri TEXT,
    ubicacion TEXT,
    usuario_id INTEGER NOT NULL DEFAULT 1,
    FOREIGN KEY (usuario_id) REFERENCES usuarios(id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_gastos_usuario ON gastos(usuario_id);
CREATE INDEX IF NOT EXISTS idx_gastos_fecha ON gastos(fecha);
```

## 4.6. Índices

| Índice | Columna | Propósito |
|---|---|---|
| `idx_gastos_usuario` | `gastos.usuario_id` | Acelerar las consultas por usuario activo. |
| `idx_gastos_fecha` | `gastos.fecha` | Apoyar futuras consultas por fecha. |

La llave primaria de cada tabla crea automáticamente un índice único. SQLite también puede usar el índice de `usuario_id` para las sumas y conteos filtrados por usuario.

## 4.7. Restricciones e integridad

| Restricción | Implementación | Efecto |
|---|---|---|
| Identificador único | `PRIMARY KEY AUTOINCREMENT` | Cada usuario y gasto tiene un `id` único. |
| Nombre de usuario obligatorio | `usuarios.nombre NOT NULL` y validación de interfaz | No se crean usuarios sin nombre. |
| Saldo con valor por defecto | `usuarios.saldo NOT NULL DEFAULT 5000` | Todo usuario nuevo tiene saldo inicial. |
| Gasto asociado a un usuario | `gastos.usuario_id NOT NULL` y llave foránea | No se aceptan gastos huérfanos. |
| Eliminación en cascada | `ON DELETE CASCADE` | Al borrar un usuario, SQLite elimina sus gastos. |
| Integridad referencial | `setForeignKeyConstraintsEnabled(true)` | Android activa la comprobación de llaves foráneas en cada conexión. |
| Eliminación explícita | `DatabaseHelper.eliminarUsuario()` | La aplicación borra primero los gastos y luego el usuario dentro de una transacción. |

> **Nota:** aunque la llave foránea tiene `ON DELETE CASCADE`, la aplicación también elimina los gastos de forma explícita antes de borrar al usuario. Esto permite recuperar la lista de gastos para borrar sus fotografías y mantener la operación dentro de una transacción.

## 4.8. Normalización

El esquema se encuentra en **tercera forma normal (3FN)** para las entidades definidas:

- **1FN:** todos los atributos contienen valores atómicos; no hay listas ni grupos repetidos.
- **2FN:** cada tabla tiene una llave primaria simple (`id`) y todos los atributos dependen de ella.
- **3FN:** no existen dependencias transitivas. El saldo disponible no se almacena porque depende de los gastos; se calcula mediante una consulta.

La decisión de calcular el saldo disponible en lugar de almacenarlo evita anomalías de actualización cuando se insertan o eliminan gastos. El costo es una consulta adicional con `SUM`.

## 4.9. Migraciones y versionado

### 4.9.1. Versión 3: integración de usuarios

La migración `migrarAUsuarios()` se ejecuta cuando `oldVersion < 3`:

1. Crea la tabla `usuarios`.
2. Calcula el saldo inicial sumando la tabla histórica `ingresos`, si existe.
3. Crea el usuario “Usuario principal”.
4. Renombra la tabla `gastos` a `gastos_anterior`.
5. Crea la nueva tabla `gastos` con `usuario_id`.
6. Copia los gastos anteriores asignándolos al usuario creado.
7. Elimina la tabla temporal y la tabla `ingresos`.
8. Crea los índices.

### 4.9.2. Versión 4: ubicación

Cuando `oldVersion >= 3 && oldVersion < 4`, se ejecuta:

```sql
ALTER TABLE gastos ADD COLUMN ubicacion TEXT;
```

Esta migración conserva los gastos existentes y agrega el campo de ubicación sin pérdida de datos.

### 4.9.3. Evolución del esquema

| Versión | Cambio |
|---|---|
| 1 y 2 | Esquema inicial de gastos e ingresos (heredado). |
| 3 | Usuarios, saldo base y relación `usuario_id`. |
| 4 | Columna `ubicacion` en gastos. |

## 4.10. Operaciones y consultas

### 4.10.1. Insertar un usuario

```sql
INSERT INTO usuarios (nombre, correo, saldo, creado_en)
VALUES ('Ana', 'ana@correo.com', 5000, '1764633000000');
```

### 4.10.2. Consultar usuarios

```sql
SELECT id, nombre, correo, saldo
FROM usuarios
ORDER BY id ASC;
```

### 4.10.3. Actualizar nombre y correo

```sql
UPDATE usuarios
SET nombre = 'Ana María', correo = 'ana.maria@correo.com'
WHERE id = 1;
```

### 4.10.4. Agregar saldo

```sql
UPDATE usuarios
SET saldo = saldo + 500
WHERE id = 1;
```

### 4.10.5. Insertar un gasto

```sql
INSERT INTO gastos (usuario_id, concepto, monto, fecha, imagen_uri, ubicacion)
VALUES (1, 'Súper La Esquina', 245.50, '01/12/2026 18:30',
        'content://com.app.pocketticket.fileprovider/tickets_externos/TICKET_20261201_183000.jpg',
        'Av. Juárez, Centro');
```

### 4.10.6. Consultar el historial de un usuario

```sql
SELECT id, usuario_id, concepto, monto, fecha, imagen_uri, ubicacion
FROM gastos
WHERE usuario_id = ?
ORDER BY id DESC
LIMIT 100;
```

### 4.10.7. Calcular el total gastado

```sql
SELECT IFNULL(SUM(monto), 0)
FROM gastos
WHERE usuario_id = ?;
```

### 4.10.8. Calcular el saldo disponible

```sql
SELECT u.saldo - IFNULL(SUM(g.monto), 0) AS disponible
FROM usuarios u
LEFT JOIN gastos g ON g.usuario_id = u.id
WHERE u.id = ?
GROUP BY u.id;
```

La aplicación realiza el cálculo en dos consultas separadas: obtiene el usuario y después el total de gastos. El resultado es equivalente.

### 4.10.9. Contar gastos

```sql
SELECT COUNT(*)
FROM gastos
WHERE usuario_id = ?;
```

### 4.10.10. Eliminar un gasto

```sql
DELETE FROM gastos
WHERE id = ? AND usuario_id = ?;
```

### 4.10.11. Eliminar un usuario y sus gastos

```sql
BEGIN TRANSACTION;

DELETE FROM gastos WHERE usuario_id = ?;
DELETE FROM usuarios WHERE id = ?;

COMMIT;
```

## 4.11. Datos iniciales

Al crear la base de datos, `DatabaseHelper.onCreate()` inserta un usuario inicial:

```text
nombre: "Usuario principal"
correo: ""
saldo: 5000.0
creado_en: marca de tiempo actual
```

Este usuario garantiza que la aplicación siempre tenga un perfil activo. Si el usuario activo guardado en `SharedPreferences` no existe, `Sesion.obtenerUsuarioValido()` selecciona el primero disponible o crea uno nuevo.

## 4.12. Almacenamiento complementario

Además de SQLite, la aplicación utiliza:

| Almacenamiento | Clave / ruta | Contenido |
|---|---|---|
| `SharedPreferences` `sesion` | `usuario_id` | Identificador del usuario activo. |
| Almacenamiento externo privado | `Pictures/tickets/TICKET_*.jpg` | Fotografías de tickets. |
| Almacenamiento interno | `files/tickets/TICKET_*.jpg` | Alternativa si no hay almacenamiento externo. |
| Caché | `cache/tickets/` | Ruta considerada al borrar imágenes. |

La base de datos solo guarda la URI de la imagen; el archivo se conserva por separado. Por ello, la eliminación de un gasto debe coordinar la operación SQL con el borrado del archivo.

## 4.13. Respaldo, recuperación y privacidad

- La base de datos y las fotografías se guardan en el área privada de la aplicación; otros procesos no tienen acceso directo.
- `android:allowBackup="true"` permite que el sistema incluya los datos en el respaldo automático, según la configuración del dispositivo.
- La aplicación no envía información a Internet.
- La ubicación se obtiene solo al registrar un gasto y se guarda como texto en la base local.
- No se almacenan contraseñas ni tokens.
- Para una versión de producción se recomienda evaluar el cifrado de la base y de las fotografías, además de una política de respaldo explícita.

## 4.14. Consultas de verificación

```sql
-- Usuarios y cantidad de gastos
SELECT u.id, u.nombre, COUNT(g.id) AS gastos
FROM usuarios u
LEFT JOIN gastos g ON g.usuario_id = u.id
GROUP BY u.id, u.nombre;

-- Saldo disponible por usuario
SELECT u.id, u.nombre,
       u.saldo - IFNULL(SUM(g.monto), 0) AS disponible
FROM usuarios u
LEFT JOIN gastos g ON g.usuario_id = u.id
GROUP BY u.id, u.nombre;

-- Gastos sin fotografía
SELECT id, concepto, monto
FROM gastos
WHERE imagen_uri IS NULL OR TRIM(imagen_uri) = '';

-- Gastos sin ubicación
SELECT id, concepto, monto
FROM gastos
WHERE ubicacion IS NULL OR TRIM(ubicacion) = '';
```

## 4.15. Observaciones y mejoras sugeridas

1. **Tipo de dato monetario:** `REAL` puede introducir errores de redondeo. Se recomienda almacenar centavos como `INTEGER` o usar una representación decimal controlada.
2. **Fechas:** almacenar la fecha como texto con formato local impide ordenar y filtrar correctamente. Se recomienda guardar una marca de tiempo Unix o una cadena ISO 8601 y formatear al mostrar.
3. **Correo único:** si se requiere identificar usuarios por correo, se debe agregar una restricción `UNIQUE` y validar el formato.
4. **Borrado lógico:** para auditoría se podría agregar un campo `activo` o `eliminado_en` en lugar de borrar físicamente.
5. **Categorías:** una nueva entidad `categorias` permitiría clasificar los gastos y generar reportes.
6. **Moneda:** agregar un campo `moneda` si se prevé registrar gastos en distintas divisas.
7. **Índice compuesto:** para consultas frecuentes por usuario y fecha, un índice `(usuario_id, fecha)` sería más eficiente que dos índices separados.
8. **Integridad de montos:** agregar una restricción `CHECK (monto > 0)` a nivel de base de datos, además de la validación de interfaz.
