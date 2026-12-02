# 2. Prototipos de Interfaz

## 2.1. Objetivo

Este apartado documenta la propuesta visual y de interacción de PocketTicket. Los prototipos se construyeron a partir de los layouts XML, los estilos y los textos reales de la aplicación, por lo que representan la estructura, la jerarquía y el flujo de las pantallas implementadas. Las imágenes son prototipos de alta fidelidad; no son capturas de un dispositivo físico.

La versión navegable de los prototipos se encuentra en `prototipos.html` y las imágenes individuales en `assets/pantallas/`.

## 2.2. Principios de diseño

1. **Claridad inmediata:** el saldo disponible es el elemento visual dominante de la pantalla de inicio.
2. **Acciones rápidas:** las dos acciones principales —tomar foto y gasto manual— están visibles sin desplazamiento.
3. **Consistencia:** todas las acciones usan botones redondeados, la misma paleta y los mismos mensajes.
4. **Separación por contexto:** la barra inferior mantiene siempre visibles las tres áreas: Inicio, Gastos y Usuario.
5. **Tolerancia a errores:** los formularios validan antes de guardar y las acciones destructivas solicitan confirmación.
6. **Privacidad:** las fotografías y la ubicación solo se usan cuando el usuario las proporciona.

## 2.3. Sistema de diseño

### 2.3.1. Paleta de colores

| Token | Valor | Uso |
|---|---|---|
| `azul` | `#2196F3` | Color primario, tarjeta de saldo, botones principales, pestaña activa. |
| `azul_oscuro` | `#1976D2` | Barra de estado y variante oscura del primario. |
| `gris_fondo` | `#F5F5F5` | Fondo general de las pantallas. |
| `gris_claro` | `#E0E0E0` | Bordes, separadores, fondos de miniaturas y botones secundarios. |
| `gris_texto` | `#757575` | Texto secundario, etiquetas y ubicación. |
| `negro` | `#000000` | Texto principal y títulos. |
| `blanco` | `#FFFFFF` | Superficies, texto sobre azul y barra inferior. |
| `rojo` | `#D32F2F` | Montos de gasto y acciones destructivas. |
| `rojo_claro` | `#FFCDD2` | Saldo negativo. |

<figure>
  <div class="color-strip">
    <span style="background:#2196F3">#2196F3</span>
    <span style="background:#1976D2">#1976D2</span>
    <span style="background:#F5F5F5;color:#333">#F5F5F5</span>
    <span style="background:#E0E0E0;color:#333">#E0E0E0</span>
    <span style="background:#757575">#757575</span>
    <span style="background:#D32F2F">#D32F2F</span>
  </div>
  <figcaption>Figura 2. Paleta cromática utilizada en la aplicación.</figcaption>
</figure>

### 2.3.2. Tipografía y jerarquía

La aplicación utiliza la tipografía del sistema Android (Roboto en la mayoría de dispositivos) y las siguientes escalas:

| Elemento | Tamaño | Estilo |
|---|---|---|
| Saldo disponible | 32 sp | Negrita, blanco sobre azul. |
| Nombre de la aplicación en splash | 26 sp | Negrita, blanco. |
| Título de formulario | 20 sp | Negrita, negro. |
| Monto del gasto | 18 sp | Negrita, rojo. |
| Concepto del gasto | 15 sp | Negrita, negro. |
| Texto vacío / resumen | 14 sp | Regular, gris. |
| Etiquetas y campos secundarios | 12 sp | Regular, negro o gris. |
| Ubicación en lista | 11 sp | Regular, gris. |

### 2.3.3. Espaciado y geometría

- Márgenes laterales: 12 dp en inicio e historial; 16 dp en formularios.
- Separación entre bloques: 8, 12, 16 o 20 dp.
- Radio de botones: 24 dp; botones circulares para eliminar.
- Altura mínima de botones: 48 dp.
- Tarjeta de saldo: esquinas rectangulares dentro de un contenedor con padding de 16 dp.
- Miniaturas del historial: 56 × 56 dp.
- Vista previa del ticket: 180 dp de alto.
- Fotografía ampliada: 360 dp de alto.

### 2.3.4. Componentes recurrentes

| Componente | Descripción | Implementación |
|---|---|---|
| Tarjeta de saldo | Bloque azul con usuario, título, saldo y resumen. | `fragment_inicio.xml` |
| Botón primario | Fondo azul, texto blanco, esquinas redondeadas. | `BotonRedondeado.Azul` |
| Botón secundario | Fondo gris claro, texto negro. | `BotonRedondeado.Gris` |
| Botón destructivo | Fondo gris claro, texto rojo. | `BotonRedondeado.GrisRojo` |
| Botón circular | Botón pequeño para eliminar un gasto. | `BotonRedondeado.Circulo` |
| Barra inferior | Tres pestañas: Inicio, Gastos, Usuario. | `BottomNavigationView` |
| Fila de gasto | Miniatura, concepto, fecha, monto, eliminar y ubicación. | `item_gasto.xml` |
| Diálogo | Contenedor de acciones puntuales. | `AlertDialog` + layouts `dialog_*` |
| Estado vacío | Mensaje centrado cuando no hay gastos. | `tvSinGastos` |

## 2.4. Mapa de navegación

<figure>
  <img src="diagramas/navegacion.svg" alt="Mapa de navegación de PocketTicket">
  <figcaption>Figura 3. Navegación entre las pantallas y diálogos de la aplicación.</figcaption>
</figure>

La actividad `MainActivity` contiene un `FrameLayout` y una barra inferior. Los tres fragmentos se agregan una sola vez y se muestran u ocultan según la pestaña seleccionada. `NuevoGastoActivity` es una actividad independiente que se abre desde el botón de cámara o desde el botón de gasto manual y regresa a la pantalla anterior al guardar o cancelar.

## 2.5. Inventario de pantallas

| ID | Pantalla | Tipo | Propósito | Layout |
|---|---|---|---|---|
| P-01 | Splash | Activity | Presentación de la marca durante el arranque. | `activity_splash.xml` |
| P-02 | Inicio | Fragment | Resumen del saldo y acciones rápidas. | `fragment_inicio.xml` |
| P-03 | Gastos con datos | Fragment | Historial de gastos del usuario activo. | `fragment_historial.xml`, `item_gasto.xml` |
| P-04 | Gastos vacío | Fragment | Estado sin gastos registrados. | `fragment_historial.xml` |
| P-05 | Usuarios | Fragment | Selección y administración de perfiles. | `fragment_usuarios.xml` |
| P-06 | Nuevo gasto | Activity | Captura de concepto, monto y ubicación. | `activity_nuevo_gasto.xml` |
| P-07 | Agregar saldo | Diálogo | Incremento del saldo base. | `dialog_agregar_saldo.xml` |
| P-08 | Nuevo / editar usuario | Diálogo | Alta y edición de perfiles. | `dialog_usuario.xml` |
| P-09 | Foto del ticket | Diálogo | Visualización ampliada de la fotografía. | `dialog_ver_foto.xml` |
| P-10 | Eliminar gasto | Diálogo | Confirmación de una acción destructiva. | `AlertDialog` del sistema |

## 2.6. Prototipos por pantalla

### P-01. Splash

<figure class="prototype-figure">
  <img src="assets/pantallas/p01-splash.png" alt="Prototipo de la pantalla de carga">
  <figcaption>Figura 4. Pantalla de carga con el icono, el nombre y el indicador de progreso.</figcaption>
</figure>

**Descripción.** Pantalla de presentación a pantalla completa con fondo azul. Muestra el icono de la aplicación, el nombre PocketTicket y un `ProgressBar` indeterminado. Permanece visible 3500 ms y luego abre la pantalla principal.

**Elementos**

- Icono de la aplicación, 112 × 112 dp.
- Nombre “PocketTicket”, 26 sp, blanco, negrita.
- Indicador de progreso circular blanco.
- Fondo azul `#2196F3`.

**Interacción.** No tiene acciones del usuario. Si la actividad se destruye antes de tiempo, se elimina la tarea programada para evitar abrir una pantalla inexistente.

### P-02. Inicio

<figure class="prototype-figure">
  <img src="assets/pantallas/p02-inicio.png" alt="Prototipo de la pantalla de inicio">
  <figcaption>Figura 5. Panel principal con saldo disponible y acciones rápidas.</figcaption>
</figure>

**Descripción.** Es la pantalla principal después del splash. La tarjeta azul concentra la información financiera del usuario activo. Debajo se encuentran las acciones para capturar un ticket, registrar un gasto manual y agregar saldo. La barra inferior permite cambiar de sección.

**Elementos**

- Nombre del usuario activo, por ejemplo “Usuario: Ana”.
- Etiqueta “Dinero disponible”.
- Saldo disponible en grande; se muestra en rojo claro si es negativo.
- Resumen “N gastos | Gastado: $X”.
- Botón **Tomar foto**.
- Botón **Gasto manual**.
- Botón **+ Agregar saldo**.
- Barra inferior con Inicio activo.

**Interacción**

- **Tomar foto:** solicita permiso de cámara y abre la cámara.
- **Gasto manual:** abre el formulario sin fotografía.
- **+ Agregar saldo:** abre el diálogo para incrementar el saldo base.
- La pantalla se recarga al volver de `NuevoGastoActivity`, al cambiar de usuario y al seleccionar la pestaña.

### P-03. Gastos con datos

<figure class="prototype-figure">
  <img src="assets/pantallas/p03-historial.png" alt="Prototipo del historial de gastos">
  <figcaption>Figura 6. Historial con miniatura, concepto, fecha, monto, ubicación y acción de eliminar.</figcaption>
</figure>

**Descripción.** Lista vertical de hasta 100 gastos del usuario activo, ordenados del más reciente al más antiguo. Cada fila muestra la fotografía o un icono de recibo, el concepto, la fecha, el monto en rojo, un botón circular para eliminar y la ubicación.

**Elementos**

- `RecyclerView` con filas blancas.
- Miniatura de 56 × 56 dp con imagen o icono `ic_receipt`.
- Concepto en negrita.
- Fecha (`dd/MM/yyyy HH:mm`) o “Sin fecha”.
- Monto con signo negativo y formato de pesos mexicanos.
- Botón **X** para eliminar.
- Icono de ubicación y texto de dirección o “Ubicación no disponible”.
- Separador gris claro entre filas.
- Barra inferior con Gastos activo.

**Interacción**

- Tocar la fila o la miniatura abre la fotografía, si existe.
- Tocar **X** abre la confirmación de eliminación.
- La lista se recarga al volver a la pestaña, al cambiar de usuario o después de eliminar.

### P-04. Gastos vacío

<figure class="prototype-figure">
  <img src="assets/pantallas/p04-historial-vacio.png" alt="Prototipo del estado vacío del historial">
  <figcaption>Figura 7. Estado vacío del historial.</figcaption>
</figure>

**Descripción.** Cuando el usuario no tiene gastos, se oculta la lista y se muestra un mensaje centrado: “Aún no hay gastos registrados.” La barra inferior permanece visible.

### P-05. Usuarios

<figure class="prototype-figure">
  <img src="assets/pantallas/p05-usuarios.png" alt="Prototipo de la pantalla de usuarios">
  <figcaption>Figura 8. Selección y administración del perfil activo.</figcaption>
</figure>

**Descripción.** Permite seleccionar el usuario activo y administrar sus datos. El selector muestra los nombres de todos los perfiles. Los botones permiten agregar un perfil, editar el perfil activo o eliminarlo.

**Elementos**

- Etiqueta “Selecciona el usuario activo”.
- Selector desplegable con los usuarios.
- Botón **Agregar usuario**.
- Botón **Editar mis datos**.
- Botón **Eliminar mi usuario** (texto rojo).
- Barra inferior con Usuario activo.

**Interacción**

- Cambiar el selector actualiza el usuario activo y recarga todas las pantallas.
- **Agregar usuario** abre el diálogo de alta.
- **Editar mis datos** abre el diálogo con los datos del usuario activo.
- **Eliminar mi usuario** verifica que no sea el último perfil y solicita confirmación.

### P-06. Nuevo gasto

<figure class="prototype-figure">
  <img src="assets/pantallas/p06-nuevo-gasto.png" alt="Prototipo del formulario de nuevo gasto">
  <figcaption>Figura 9. Formulario de nuevo gasto con vista previa del ticket.</figcaption>
</figure>

**Descripción.** Formulario para registrar un gasto. Si el usuario llegó desde la cámara, se muestra la fotografía del ticket en la parte superior. El formulario solicita concepto y monto, intenta obtener la ubicación y permite cancelar o guardar.

**Elementos**

- Título “Nuevo gasto”.
- Vista previa de la fotografía (opcional, 180 dp de alto).
- Etiqueta y campo **Concepto / Comercio**.
- Etiqueta y campo **Monto**.
- Icono de ubicación y texto de estado.
- Botón **Cancelar**.
- Botón **Guardar**.

**Interacción**

- **Guardar** valida concepto, monto y saldo disponible.
- **Cancelar** cierra el formulario; si había una fotografía temporal, la elimina.
- El botón Atrás del sistema ejecuta la misma acción que Cancelar.
- La ubicación se actualiza de forma asíncrona y no bloquea el formulario.

### P-07. Agregar saldo

<figure class="prototype-figure">
  <img src="assets/pantallas/p07-dialogo-saldo.png" alt="Prototipo del diálogo para agregar saldo">
  <figcaption>Figura 10. Diálogo para agregar saldo a favor.</figcaption>
</figure>

**Descripción.** Diálogo modal con el título “Agregar saldo a favor”, una etiqueta “Monto a agregar”, un campo numérico y los botones Cancelar y Agregar.

**Interacción**

- El campo recibe el foco al abrirse.
- **Agregar** valida que el monto sea mayor a cero y actualiza el saldo base.
- **Cancelar** cierra el diálogo sin cambios.

### P-08. Nuevo / editar usuario

<figure class="prototype-figure">
  <img src="assets/pantallas/p08-dialogo-usuario.png" alt="Prototipo del diálogo de usuario">
  <figcaption>Figura 11. Diálogo para crear o editar un perfil.</figcaption>
</figure>

**Descripción.** Diálogo con los campos Nombre y Correo. El título cambia entre “Agregar usuario” y “Editar mis datos”. El nombre es obligatorio; el correo es opcional.

**Interacción**

- **Guardar** valida el nombre y crea o actualiza el registro.
- Al crear un usuario, este se convierte en el usuario activo.
- Al editar, se conserva el identificador y el saldo.
- **Cancelar** cierra el diálogo sin cambios.

### P-09. Foto del ticket

<figure class="prototype-figure">
  <img src="assets/pantallas/p09-dialogo-foto.png" alt="Prototipo del visor de fotografía del ticket">
  <figcaption>Figura 12. Visor ampliado de la fotografía del ticket.</figcaption>
</figure>

**Descripción.** Diálogo con la fotografía del ticket a 360 dp de alto y un botón **Cerrar** de ancho completo.

**Interacción**

- La imagen se decodifica con un lado máximo de 1200 px para evitar consumo excesivo de memoria.
- **Cerrar** descarta el diálogo.

### P-10. Confirmar eliminación de gasto

<figure class="prototype-figure">
  <img src="assets/pantallas/p10-dialogo-eliminar.png" alt="Prototipo del diálogo de confirmación de eliminación">
  <figcaption>Figura 13. Confirmación antes de eliminar un gasto.</figcaption>
</figure>

**Descripción.** Diálogo de confirmación con el título “Eliminar gasto”, el mensaje “¿Seguro que quieres eliminar el gasto [concepto]?” y las acciones Eliminar y Cancelar.

**Interacción**

- **Eliminar** borra el registro y su fotografía.
- **Cancelar** conserva el gasto.

## 2.7. Flujo de registro de un gasto

<figure>
  <img src="diagramas/flujo-registro-gasto.svg" alt="Flujo de registro de un gasto">
  <figcaption>Figura 14. Flujo principal para registrar un gasto con fotografía.</figcaption>
</figure>

## 2.8. Estados, mensajes y retroalimentación

| Situación | Retroalimentación | Tipo |
|---|---|---|
| Gasto guardado | “Gasto guardado” | `Toast` |
| Gasto eliminado | “Gasto eliminado” | `Toast` |
| Saldo agregado | “Saldo agregado” | `Toast` |
| Usuario agregado | “Usuario agregado” | `Toast` |
| Usuario actualizado | “Datos actualizados” | `Toast` |
| Usuario eliminado | “Usuario eliminado” | `Toast` |
| Cambio de usuario | “Ahora usas: [nombre]” | `Toast` |
| Concepto vacío | “Escribe el concepto o nombre del comercio” | Error en campo |
| Monto inválido | “Ingresa un monto válido mayor a 0” | Error en campo |
| Saldo insuficiente | “El gasto supera tu saldo disponible ($X)” | `Toast` |
| Sin gastos | “Aún no hay gastos registrados.” | Estado vacío |
| Sin fotografía | “Este gasto no tiene foto” | `Toast` |
| Foto no guardada | “No se guardó la foto” | `Toast` |
| Sin cámara | “No hay ninguna aplicación de cámara disponible” | `Toast` |
| Permiso de cámara rechazado | Diálogo con “Abrir ajustes” y “Cerrar” | Diálogo |
| Ubicación no disponible | “Ubicación no disponible” | Texto en formulario |
| Último usuario | “Debe existir al menos un usuario” | `Toast` |

## 2.9. Accesibilidad y adaptación

- Las imágenes decorativas o informativas tienen `contentDescription`.
- Los botones principales cumplen una altura mínima de 48 dp.
- Los textos usan tamaños legibles y contraste alto (blanco sobre azul, negro sobre blanco).
- La interfaz está bloqueada en orientación vertical, de acuerdo con el manifiesto.
- Los formularios usan `inputType` adecuado (`textCapSentences`, `numberDecimal`, `textEmailAddress`).
- Los mensajes de error se muestran junto al campo correspondiente y se solicita el foco.
- La aplicación no depende del color únicamente: los montos negativos también llevan el signo menos y la acción destructiva usa el texto “Eliminar”.

## 2.10. Notas de implementación

- Los prototipos respetan los textos reales de `strings.xml`, incluidos los mensajes en español.
- La barra inferior usa `labelVisibilityMode="labeled"` y el selector de color `selector_nav.xml`.
- Las pantallas se construyeron con `LinearLayout`, `ScrollView`, `FrameLayout`, `RecyclerView` y `BottomNavigationView`.
- Los diálogos se implementaron con `AlertDialog` y layouts propios para mantener el estilo de la aplicación.
- La fotografía del ticket se muestra con `ImageView` y `scaleType="fitCenter"`.
- Los prototipos no simulan el teclado del sistema; en el dispositivo real, los campos numéricos abren el teclado correspondiente.
