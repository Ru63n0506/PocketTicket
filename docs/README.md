# Documentación de Sistemas — PocketTicket

Documentación técnica del proyecto **PocketTicket**, una aplicación Android para el control de gastos y tickets.

| Dato | Valor |
|---|---|
| Proyecto | PocketTicket |
| Paquete | `com.app.pocketticket` |
| Versión | 1.0 |
| Plataforma | Android 7.0+ (API 24), compilación con API 34 |
| Lenguaje | Java |
| Base de datos | SQLite (`pocketticket.db`, versión 4) |
| Repositorio | `https://github.com/Ru63n0506/PocketTicket` |
| Commit documentado | `0b91a24` |

## Contenido

1. [Documento de Requerimientos](01-requerimientos.md)
2. [Prototipos de Interfaz](02-prototipos.md)
3. [Código Fuente](03-codigo-fuente.md)
4. [Modelo de Base de Datos](04-base-de-datos.md)

## Entregables generados

- `PocketTicket_Documentacion.pdf`: documento completo con portada, índice, las cuatro secciones, diagramas y prototipos.
- `PocketTicket_Documentacion.html`: versión navegable del documento completo.
- `prototipos.html`: galería de prototipos de interfaz.
- `assets/pantallas/`: imágenes individuales de las pantallas.
- `diagramas/`: diagramas fuente y versiones SVG/PNG.
- `PocketTicket_Documentacion_Entrega.zip`: paquete con todos los entregables anteriores para su distribución.

## Cómo visualizar

- Abrir `README.md` o cualquiera de los documentos en un visor de Markdown.
- Abrir `PocketTicket_Documentacion.html` en un navegador.
- Abrir `PocketTicket_Documentacion.pdf` para la entrega imprimible.

## Cómo regenerar el PDF

El PDF se genera con Chrome/Chromium en modo headless a partir de `PocketTicket_Documentacion.html`. Si se modifica el contenido, se debe volver a generar el HTML y el PDF para mantener la versión imprimible sincronizada.

## Nota

La documentación describe la versión del código disponible en el commit `0b91a24`. Los prototipos son representaciones de alta fidelidad construidas a partir de los layouts XML y no sustituyen una captura de un dispositivo real.
