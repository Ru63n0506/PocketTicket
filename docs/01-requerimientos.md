# 1. Documento de Requerimientos

## 1.1. Introducción

### 1.1.1. Propósito

Este documento define los requerimientos funcionales y no funcionales de **PocketTicket**, una aplicación móvil Android para el control personal de gastos a partir de tickets o comprobantes. El documento sirve como referencia para el desarrollo, la validación y la entrega del proyecto, y describe qué debe hacer el sistema, bajo qué reglas y con qué restricciones técnicas.

### 1.1.2. Alcance

PocketTicket permite administrar varios perfiles de usuario en un mismo dispositivo, registrar gastos manuales o mediante una fotografía del ticket, consultar el historial, eliminar gastos, agregar saldo y asociar una ubicación aproximada a cada gasto. La información se almacena localmente en una base de datos SQLite y las fotografías permanecen en el almacenamiento privado de la aplicación.

El sistema no incluye autenticación remota, sincronización en la nube, edición de gastos ya registrados, exportación de reportes ni integración con servicios bancarios.

### 1.1.3. Definiciones y acrónimos

| Término | Definición |
|---|---|
| **Gasto** | Registro de una erogación compuesta por concepto, monto, fecha, fotografía opcional y ubicación opcional. |
| **Ticket** | Fotografía o comprobante asociado a un gasto. |
| **Saldo base** | Cantidad asignada al usuario mediante el campo `saldo`. Se incrementa con la acción “Agregar saldo”. |
| **Saldo disponible** | Resultado de `saldo base - suma de gastos del usuario`. Es el valor que se muestra en la pantalla de inicio. |
| **Usuario activo** | Perfil seleccionado en la pestaña Usuario. Sus gastos y su saldo son los que se muestran en la aplicación. |
| **Pantalla recargable** | Interfaz que implementa la operación `recargar()` para actualizar sus datos cuando cambia el usuario o se registra un gasto. |
| **SQLite** | Motor de base de datos embebido utilizado por Android para la persistencia local. |
| **FileProvider** | Componente de Android que permite compartir de forma segura un archivo propio con la aplicación de cámara. |
| **RF / RNF / RN** | Requerimiento funcional, requerimiento no funcional y regla de negocio, respectivamente. |

### 1.1.4. Referencias

- Código fuente del repositorio: `https://github.com/Ru63n0506/PocketTicket`.
- Documentación de Android: `https://developer.android.com`.
- Especificación de SQLite: `https://www.sqlite.org`.
- Material Components for Android: `https://m3.material.io`.

## 1.2. Descripción general del producto

### 1.2.1. Perspectiva

PocketTicket es una aplicación móvil nativa desarrollada en Java para Android. Está pensada para usarse sin conexión y para funcionar como un registro personal de gastos. La aplicación adopta una arquitectura de una actividad principal con tres fragmentos navegables mediante una barra inferior, más una actividad independiente para capturar un gasto.

La información se separa por usuario. Cada perfil tiene su propio saldo base, su propio historial y su propia selección de fotografías. El usuario activo se conserva en `SharedPreferences` para que la aplicación recuerde el último perfil utilizado.

### 1.2.2. Funciones principales

- Mostrar un resumen del saldo disponible, la cantidad de gastos y el total gastado del usuario activo.
- Registrar un gasto manual con concepto, monto y ubicación opcional.
- Registrar un gasto a partir de una fotografía del ticket.
- Consultar los gastos más recientes del usuario activo.
- Ver la fotografía asociada a un gasto.
- Eliminar un gasto y su fotografía.
- Agregar saldo a favor al usuario activo.
- Crear, seleccionar, editar y eliminar perfiles de usuario.
- Obtener la ubicación aproximada del dispositivo para asociarla al gasto.
- Conservar la información localmente entre sesiones.

### 1.2.3. Usuarios objetivo

| Actor | Descripción | Necesidad principal |
|---|---|---|
| **Persona usuaria** | Persona que registra sus gastos diarios en el dispositivo. | Anotar gastos rápidamente, consultar su saldo y conservar sus tickets. |
| **Hogar o grupo familiar** | Varias personas que comparten un mismo dispositivo. | Separar los gastos por perfil sin necesidad de cuentas en línea. |
| **Estudiante o profesionista** | Persona que necesita controlar un presupuesto pequeño. | Visualizar cuánto dinero le queda y en qué lo ha gastado. |

### 1.2.4. Restricciones

- La aplicación funciona únicamente en Android 7.0 (API 24) o superior.
- La interfaz está diseñada para orientación vertical.
- El almacenamiento es local; no existe un servidor ni una API remota.
- La cámara y la ubicación dependen de los permisos y del hardware del dispositivo.
- La aplicación no procesa pagos ni se conecta a entidades financieras.
- La fotografía del ticket se guarda en el almacenamiento privado de la aplicación, no en la galería pública.
- El historial visible se limita a los 100 gastos más recientes del usuario activo.

### 1.2.5. Suposiciones y dependencias

- El dispositivo cuenta con Android 7.0 o superior y con espacio suficiente para la base de datos y las fotografías.
- Para capturar tickets se requiere una aplicación de cámara compatible con `ACTION_IMAGE_CAPTURE` o con el contrato `TakePicture`.
- Para mostrar una dirección legible se utiliza el geocodificador del sistema; si no está disponible, se muestran las coordenadas.
- El usuario otorga los permisos de cámara y ubicación cuando los necesita; si los rechaza, la aplicación sigue funcionando con funciones limitadas.

## 1.3. Requerimientos funcionales

| ID | Nombre | Descripción | Actor | Prioridad |
|---|---|---|---|---|
| **RF-01** | Arranque con pantalla de carga | Al iniciar, mostrar una pantalla azul con el icono, el nombre PocketTicket y un indicador de progreso durante 3500 ms; después abrir la pantalla principal. | Sistema | Alta |
| **RF-02** | Panel de inicio | Mostrar el nombre del usuario activo, el saldo disponible, la cantidad de gastos y el total gastado. | Usuario | Alta |
| **RF-03** | Agregar saldo | Permitir ingresar un monto mayor a cero y sumarlo al saldo base del usuario activo. | Usuario | Alta |
| **RF-04** | Captura de ticket | Solicitar permiso de cámara, abrir la cámara del dispositivo, crear un archivo temporal y continuar al formulario de gasto con la fotografía capturada. | Usuario | Alta |
| **RF-05** | Gasto manual | Abrir el formulario de nuevo gasto sin fotografía cuando el usuario elige “Gasto manual”. | Usuario | Alta |
| **RF-06** | Registro de gasto | Guardar concepto, monto, fecha, fotografía opcional y ubicación opcional en la base de datos del usuario activo. | Usuario | Alta |
| **RF-07** | Validación de saldo | Impedir que un gasto supere el saldo disponible del usuario y mostrar el monto disponible en el mensaje de error. | Sistema | Alta |
| **RF-08** | Historial de gastos | Mostrar hasta 100 gastos del usuario activo, ordenados del más reciente al más antiguo, con concepto, fecha, monto, miniatura y ubicación. | Usuario | Alta |
| **RF-09** | Visualización de ticket | Abrir una vista ampliada de la fotografía asociada a un gasto cuando el usuario toca la miniatura o la fila. | Usuario | Media |
| **RF-10** | Eliminación de gasto | Solicitar confirmación, eliminar el registro y borrar el archivo de imagen asociado. | Usuario | Alta |
| **RF-11** | Alta de usuario | Crear un perfil con nombre obligatorio y correo opcional, asignarle un saldo inicial de $5,000.00 y activarlo. | Usuario | Alta |
| **RF-12** | Edición de usuario | Modificar el nombre y el correo del usuario activo. | Usuario | Media |
| **RF-13** | Eliminación de usuario | Eliminar el usuario activo, sus gastos y sus fotografías, siempre que exista al menos otro usuario. | Usuario | Media |
| **RF-14** | Selección de usuario | Cambiar el usuario activo mediante un selector y recordar la selección entre sesiones. | Usuario | Alta |
| **RF-15** | Aislamiento por usuario | Limitar las consultas, los gastos y el saldo al usuario activo; no mezclar información entre perfiles. | Sistema | Alta |
| **RF-16** | Ubicación del gasto | Obtener la ubicación aproximada con permiso del usuario, geocodificarla a una dirección corta y guardarla con el gasto; si falla, usar coordenadas o dejar el campo vacío. | Usuario / Sistema | Media |
| **RF-17** | Persistencia local | Guardar usuarios, gastos y configuraciones en el dispositivo y conservarlos al cerrar y volver a abrir la aplicación. | Sistema | Alta |
| **RF-18** | Recarga automática | Actualizar las pantallas cuando cambia el usuario activo, se registra un gasto o se vuelve a la aplicación. | Sistema | Media |
| **RF-19** | Usuario inicial | Crear automáticamente un usuario llamado “Usuario principal” con saldo de $5,000.00 cuando la base de datos se crea por primera vez. | Sistema | Alta |
| **RF-20** | Manejo de permisos | Explicar y solicitar los permisos de cámara y ubicación; si se rechazan, mostrar un mensaje y permitir continuar sin esa función. | Sistema | Alta |

### 1.3.1. Criterios de aceptación de los requerimientos principales

| ID | Criterio de aceptación |
|---|---|
| RF-01 | Al abrir la aplicación se muestra la pantalla de carga y, después de aproximadamente 3.5 segundos, la pantalla principal queda visible. |
| RF-02 | El saldo mostrado es igual a `saldo base - suma de gastos`; la cantidad y el total gastado corresponden al usuario activo. |
| RF-03 | Un monto vacío, negativo, cero o no numérico muestra el error “Ingresa un monto válido mayor a 0”; un monto válido aumenta el saldo disponible. |
| RF-04 | Si el permiso de cámara se concede, se abre la cámara; si la foto se guarda, el formulario muestra la vista previa. |
| RF-06 | Al guardar con concepto y monto válidos, el gasto aparece en el historial y el saldo disponible disminuye. |
| RF-07 | Si el monto supera el saldo disponible, el gasto no se guarda y se muestra el saldo disponible. |
| RF-08 | El historial muestra como máximo 100 registros y el más reciente aparece primero. |
| RF-10 | Al confirmar la eliminación, el gasto desaparece del historial y su fotografía se borra del almacenamiento. |
| RF-13 | No es posible eliminar el último usuario; la aplicación muestra “Debe existir al menos un usuario”. |
| RF-15 | Al cambiar de usuario, el panel, el historial y los datos mostrados corresponden al nuevo perfil. |

## 1.4. Requerimientos no funcionales

| ID | Categoría | Requerimiento |
|---|---|---|
| **RNF-01** | Compatibilidad | Ejecutarse en dispositivos con Android 7.0 (API 24) o superior; compilar y apuntar a API 34. |
| **RNF-02** | Usabilidad | Ofrecer una navegación clara de tres secciones (Inicio, Gastos, Usuario) y formularios con etiquetas explícitas y mensajes de error en español. |
| **RNF-03** | Rendimiento | Cargar las miniaturas de forma asíncrona, limitar su tamaño a 250 px y aplicar muestreo a las imágenes para evitar consumo excesivo de memoria. |
| **RNF-04** | Rendimiento | Consultar únicamente los datos del usuario activo y limitar el historial a 100 registros. |
| **RNF-05** | Disponibilidad | Funcionar sin conexión a Internet para las operaciones de registro, consulta, edición y eliminación. |
| **RNF-06** | Seguridad | Mantener las fotografías en el almacenamiento privado de la aplicación y exponerlas a la cámara mediante `FileProvider` con permiso temporal. |
| **RNF-07** | Privacidad | Solicitar la ubicación solo al registrar un gasto y no enviarla a servidores externos. |
| **RNF-08** | Integridad | Validar los montos, mantener la relación usuario-gasto y evitar usuarios sin nombre o gastos sin concepto. |
| **RNF-09** | Accesibilidad | Usar descripciones de contenido en imágenes, textos legibles, botones de al menos 48 dp y controles con etiquetas visibles. |
| **RNF-10** | Mantenibilidad | Organizar el código por responsabilidades (actividades, fragmentos, adaptador, acceso a datos, modelos y utilidades) y mantener una única instancia de la base de datos. |
| **RNF-11** | Portabilidad | Mantener la interfaz en orientación vertical y usar dimensiones en dp/sp para adaptarse a distintas densidades de pantalla. |
| **RNF-12** | Localización | Presentar la interfaz en español y formatear los montos como pesos mexicanos (`es_MX`). |
| **RNF-13** | Recuperación | Conservar la información al rotar la pantalla y restaurar la fotografía pendiente mediante el estado guardado de la actividad o del fragmento. |
| **RNF-14** | Escalabilidad | Permitir agregar nuevos usuarios y gastos sin cambiar el esquema de la base de datos para operaciones básicas. |

## 1.5. Reglas de negocio

| ID | Regla |
|---|---|
| **RN-01** | Todo usuario nuevo recibe un saldo inicial de $5,000.00, salvo que se cree desde una migración con un saldo calculado. |
| **RN-02** | El saldo disponible se calcula en tiempo de consulta como `saldo base - suma de gastos`; no se almacena un saldo disponible separado. |
| **RN-03** | Un gasto debe tener un concepto no vacío y un monto estrictamente mayor que cero. |
| **RN-04** | Un gasto no puede superar el saldo disponible del usuario. |
| **RN-05** | Cada gasto pertenece a un único usuario. |
| **RN-06** | Al eliminar un usuario se eliminan sus gastos y sus fotografías; debe quedar al menos un usuario. |
| **RN-07** | El correo es opcional y no se valida como único; la identidad local se basa en el identificador del usuario. |
| **RN-08** | El usuario activo se conserva en `SharedPreferences` y se valida contra la base de datos antes de usarse. |
| **RN-09** | La fecha del gasto se guarda como texto con formato `dd/MM/yyyy HH:mm` y se muestra directamente en el historial. |
| **RN-10** | La ubicación es opcional; si no hay permiso, proveedor o dirección, el gasto se guarda sin ubicación o con coordenadas. |
| **RN-11** | La fotografía es opcional; si el usuario cancela el formulario después de capturarla, el archivo temporal se elimina. |
| **RN-12** | El historial se ordena por identificador descendente, es decir, por orden de inserción, no por la fecha textual. |

## 1.6. Casos de uso

### CU-01. Registrar un gasto con fotografía

| Elemento | Descripción |
|---|---|
| **Actor principal** | Usuario |
| **Precondiciones** | Existe un usuario activo; la aplicación está en la pantalla de inicio. |
| **Postcondición** | El gasto queda guardado con su fotografía y el saldo disponible se actualiza. |
| **Requerimientos** | RF-04, RF-06, RF-07, RF-16, RF-18 |

**Flujo principal**

1. El usuario toca **Tomar foto**.
2. La aplicación verifica el permiso de cámara.
3. Si el permiso está concedido, crea un archivo temporal y abre la cámara.
4. El usuario captura la fotografía y confirma.
5. La aplicación valida que el archivo exista y tenga contenido.
6. La aplicación abre el formulario **Nuevo gasto** con la vista previa.
7. El usuario captura el concepto y el monto.
8. La aplicación solicita la ubicación si el permiso está disponible.
9. El usuario toca **Guardar**.
10. La aplicación valida concepto, monto y saldo disponible.
11. La aplicación inserta el gasto, muestra “Gasto guardado” y regresa a la pantalla anterior.
12. El panel y el historial se recargan.

**Flujos alternativos**

- **A1. Permiso de cámara rechazado:** se muestra el diálogo “Permiso de cámara requerido” con la opción de abrir los ajustes; no se abre la cámara.
- **A2. No hay aplicación de cámara:** se muestra “No hay ninguna aplicación de cámara disponible” y se elimina el archivo temporal.
- **A3. La foto no se guarda:** se muestra “No se guardó la foto” y se limpia el archivo pendiente.
- **A4. Ubicación no disponible:** el campo muestra “Ubicación no disponible”; el gasto puede guardarse sin ubicación.
- **A5. Monto inválido o saldo insuficiente:** se muestra el error correspondiente y el formulario permanece abierto.
- **A6. El usuario cancela el formulario:** se elimina la fotografía temporal y no se crea el gasto.

### CU-02. Registrar un gasto manual

| Elemento | Descripción |
|---|---|
| **Actor principal** | Usuario |
| **Precondiciones** | Existe un usuario activo. |
| **Postcondición** | El gasto queda guardado sin fotografía y el saldo disponible se actualiza. |
| **Requerimientos** | RF-05, RF-06, RF-07, RF-18 |

**Flujo principal**

1. El usuario toca **Gasto manual**.
2. Se abre el formulario **Nuevo gasto** sin vista previa.
3. El usuario captura concepto y monto.
4. La aplicación intenta obtener la ubicación si hay permiso.
5. El usuario toca **Guardar**.
6. La aplicación valida los datos y el saldo.
7. Se inserta el gasto y se muestra “Gasto guardado”.
8. El panel y el historial se actualizan.

**Flujos alternativos**

- **A1. Concepto vacío:** se muestra “Escribe el concepto o nombre del comercio”.
- **A2. Monto inválido:** se muestra “Ingresa un monto válido mayor a 0”.
- **A3. Saldo insuficiente:** se muestra el saldo disponible y no se guarda.
- **A4. Error de base de datos:** se muestra “No se pudo guardar el gasto” y el formulario permanece abierto.

### CU-03. Agregar saldo

| Elemento | Descripción |
|---|---|
| **Actor principal** | Usuario |
| **Precondiciones** | Existe un usuario activo. |
| **Postcondición** | El saldo base del usuario aumenta y el saldo disponible se actualiza. |
| **Requerimientos** | RF-03, RF-18 |

**Flujo principal**

1. El usuario toca **+ Agregar saldo**.
2. Se abre el diálogo **Agregar saldo a favor**.
3. El usuario captura el monto.
4. Toca **Agregar**.
5. La aplicación valida que el monto sea mayor a cero.
6. Se actualiza el saldo base del usuario activo.
7. Se cierra el diálogo, se recarga el panel y se muestra “Saldo agregado”.

**Flujos alternativos**

- **A1. Monto inválido:** se muestra el error en el campo y el diálogo permanece abierto.
- **A2. Error de actualización:** se muestra “No se pudo agregar el saldo”.

### CU-04. Consultar y eliminar un gasto

| Elemento | Descripción |
|---|---|
| **Actor principal** | Usuario |
| **Precondiciones** | Existe al menos un gasto del usuario activo. |
| **Postcondición** | El gasto y su fotografía se eliminan; el saldo disponible aumenta. |
| **Requerimientos** | RF-08, RF-09, RF-10 |

**Flujo principal**

1. El usuario abre la pestaña **Gastos**.
2. La aplicación muestra hasta 100 gastos del usuario activo.
3. El usuario toca **X** en el gasto que desea eliminar.
4. La aplicación muestra el diálogo de confirmación con el concepto.
5. El usuario confirma **Eliminar**.
6. La aplicación elimina el registro y borra la fotografía asociada.
7. La lista se recarga y se muestra “Gasto eliminado”.

**Flujos alternativos**

- **A1. El usuario cancela:** no se elimina nada.
- **A2. Error al eliminar:** se muestra “No se pudo eliminar el gasto”.
- **A3. El gasto tiene fotografía:** al tocar la miniatura o la fila se abre el diálogo con la imagen ampliada.
- **A4. El gasto no tiene fotografía:** al tocar la fila no se abre la vista ampliada.

### CU-05. Gestionar usuarios

| Elemento | Descripción |
|---|---|
| **Actor principal** | Usuario |
| **Precondiciones** | La base de datos contiene al menos un usuario. |
| **Postcondición** | El usuario activo puede cambiar; los perfiles se crean, editan o eliminan según la acción. |
| **Requerimientos** | RF-11, RF-12, RF-13, RF-14, RF-15 |

**Flujo principal: crear usuario**

1. El usuario abre la pestaña **Usuario**.
2. Toca **Agregar usuario**.
3. Captura nombre y, opcionalmente, correo.
4. Toca **Guardar**.
5. La aplicación valida que el nombre no esté vacío.
6. Se crea el usuario con saldo inicial de $5,000.00, se activa y se recarga la interfaz.
7. Se muestra “Usuario agregado”.

**Flujo principal: cambiar de usuario**

1. El usuario despliega el selector de usuarios.
2. Elige otro perfil.
3. La aplicación guarda el identificador en `SharedPreferences`.
4. Se recargan el panel, el historial y la pestaña de usuario.
5. Se muestra “Ahora usas: [nombre]”.

**Flujo principal: editar usuario**

1. El usuario toca **Editar mis datos**.
2. Modifica nombre y/o correo.
3. Toca **Guardar**.
4. La aplicación actualiza el registro y recarga la interfaz.

**Flujo principal: eliminar usuario**

1. El usuario toca **Eliminar mi usuario**.
2. La aplicación verifica que no sea el último usuario.
3. Se muestra la confirmación con el nombre.
4. El usuario confirma.
5. Se eliminan sus gastos, sus fotografías y el registro del usuario.
6. Se selecciona el primer usuario restante o se crea “Usuario principal” si no queda ninguno.
7. Se recarga la interfaz y se muestra “Usuario eliminado”.

**Flujos alternativos**

- **A1. Nombre vacío:** se muestra “Escribe un nombre”.
- **A2. Último usuario:** se muestra “Debe existir al menos un usuario”.
- **A3. Error al guardar:** se muestra “No se pudo guardar el usuario”.
- **A4. Error al eliminar:** se muestra “No se pudo eliminar el usuario”.

### CU-06. Ver la fotografía de un ticket

| Elemento | Descripción |
|---|---|
| **Actor principal** | Usuario |
| **Precondiciones** | El gasto seleccionado tiene una URI de imagen válida. |
| **Postcondición** | La fotografía se muestra en un diálogo; no se modifica información. |
| **Requerimientos** | RF-09 |

**Flujo principal**

1. El usuario toca la miniatura o la fila de un gasto con fotografía.
2. La aplicación decodifica la imagen con un tamaño máximo de 1200 px.
3. Se abre el diálogo **Foto del ticket** con la imagen y el botón **Cerrar**.

**Flujos alternativos**

- **A1. El gasto no tiene foto:** se muestra “Este gasto no tiene foto”.
- **A2. La imagen no se puede cargar:** se muestra “Este gasto no tiene foto”.

## 1.7. Diagrama de casos de uso

<figure>
  <img src="diagramas/casos-de-uso.svg" alt="Diagrama de casos de uso de PocketTicket">
  <figcaption>Figura 1. Actores y casos de uso principales de PocketTicket.</figcaption>
</figure>

## 1.8. Matriz de trazabilidad

| Requerimiento | Pantalla / componente | Clase principal | Tabla o almacenamiento |
|---|---|---|---|
| RF-01 | Splash | `SplashActivity` | — |
| RF-02 | Inicio | `InicioFragment` | `usuarios`, `gastos` |
| RF-03 | Inicio / diálogo de saldo | `InicioFragment` | `usuarios.saldo` |
| RF-04 | Inicio / Nuevo gasto | `InicioFragment`, `FotoUtils`, `NuevoGastoActivity` | Archivo de imagen |
| RF-05 | Inicio / Nuevo gasto | `InicioFragment`, `NuevoGastoActivity` | — |
| RF-06 | Nuevo gasto | `NuevoGastoActivity`, `DatabaseHelper` | `gastos` |
| RF-07 | Nuevo gasto | `NuevoGastoActivity` | `gastos`, `usuarios` |
| RF-08 | Gastos | `HistorialFragment`, `GastoAdapter` | `gastos` |
| RF-09 | Gastos / diálogo de foto | `HistorialFragment`, `ImagenUtils` | Archivo de imagen |
| RF-10 | Gastos | `HistorialFragment` | `gastos`, archivo de imagen |
| RF-11 | Usuario / diálogo de usuario | `UsuariosFragment` | `usuarios` |
| RF-12 | Usuario / diálogo de usuario | `UsuariosFragment` | `usuarios` |
| RF-13 | Usuario | `UsuariosFragment`, `DatabaseHelper` | `usuarios`, `gastos`, imágenes |
| RF-14 | Usuario / barra inferior | `UsuariosFragment`, `Sesion` | `SharedPreferences` |
| RF-15 | Todas | `Sesion`, `DatabaseHelper` | `usuarios`, `gastos` |
| RF-16 | Nuevo gasto | `UbicacionHelper` | `gastos.ubicacion` |
| RF-17 | Todas | `DatabaseHelper`, `SharedPreferences` | `pocketticket.db`, `sesion` |
| RF-18 | Todas | `MainActivity`, `PantallaRecargable` | — |
| RF-19 | Arranque | `DatabaseHelper` | `usuarios` |
| RF-20 | Inicio / Nuevo gasto | `InicioFragment`, `UbicacionHelper` | — |

## 1.9. Fuera de alcance

- Inicio de sesión con correo, contraseña o cuentas en la nube.
- Sincronización entre dispositivos.
- Edición de un gasto ya registrado.
- Exportación a PDF, Excel o CSV.
- Gráficas y reportes históricos.
- Presupuestos por categoría.
- Lectura automática del texto del ticket mediante OCR.
- Integración con pasarelas de pago o estados de cuenta bancarios.
- Publicación en Google Play y firma de producción.

## 1.10. Criterios generales de aceptación

La entrega se considera aceptada cuando:

1. La aplicación compila y se instala en un dispositivo o emulador con Android 7.0 o superior.
2. Es posible crear un usuario, registrar gastos con y sin fotografía, consultar el historial y eliminar un gasto.
3. El saldo disponible se actualiza correctamente después de agregar saldo, registrar un gasto o eliminarlo.
4. La información persiste después de cerrar y volver a abrir la aplicación.
5. Los permisos de cámara y ubicación se solicitan en el momento adecuado y su rechazo no bloquea el resto de la aplicación.
6. La interfaz mantiene la estructura de tres pestañas y los formularios descritos en este documento.
7. La base de datos contiene las tablas `usuarios` y `gastos` con la relación definida en el modelo entidad-relación.
