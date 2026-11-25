# Contribuciones verificables

Esta relación se basa exclusivamente en los metadatos Git de los repositorios fuente importados. No reconstruye tareas a partir de nombres de archivos ni asigna trabajo por conveniencia.

Las tablas de abajo describen los historiales fuente antes de la integración y saneamiento. Para los autores registrados en la historia publicable actual, consulta `git log`; las responsabilidades de revisión/defensa indicadas al final no cambian ni prueban por sí mismas la autoría Git.

## Historial backend

| Commit original | Mensaje | Autor registrado |
|---|---|---|
| `99776d1` | `feat: configura base Maven y modelo de persistencia` | Jordan Guzmán |
| `f9c9b4e` | `feat: implementa CRUD del catalogo y errores API` | Jordan Guzmán |
| `05f9e8b` | `feat: agrega autenticacion JWT y administracion de usuarios` | Jordan Guzmán |
| `89c6276` | `feat: procesa compras y conserva boletas historicas` | Jordan Guzmán |
| `3594c55` | `docs: documenta contratos e implementacion EP3` | Jordan Guzmán |
| `7e38beb` | `docs: actualiza guia con integracion React` | Jordan Guzmán |
| `8d3f007` | `chore: prepara ejecucion local React y Supabase` | Jordan Guzmán |
| `bbac9dd` | `docs: corrige puerto del session pooler Supabase` | Jordan Guzmán |
| `cc068c8` | `docs: registra pruebas manuales de integracion EP3` | Jordan Guzmán |

## Historial frontend

| Commit original | Mensaje | Autor registrado |
|---|---|---|
| `a86a6d7` | `chore: inicializa repositorio del frontend EP2` | Jordan Guzmán |
| `98df8ab` | `feat: conecta catalogo sesion y checkout con la API` | Jordan Guzmán |
| `ec33310` | `feat: conecta panel CRUD y permisos de vendedor` | Jordan Guzmán |
| `a7c95b7` | `fix: desactiva datos demo en modo API` | Jordan Guzmán |

En los 13 commits fuente consultados no hay commits atribuidos a Mario ni a Luis. Esto significa que sus contribuciones no pueden verificarse con estos historiales; no demuestra que no hayan colaborado por otros medios. Los resultados de las pruebas manuales de integración se reportaron colectivamente y no se atribuyeron a una persona específica.

Las fusiones `git subtree` y los commits de organización de este repositorio integrado son commits reales de integración. La limpieza posterior modificó los hashes que se indican en la tabla siguiente, pero conservó autoría, mensaje y fechas fuente.

## Correspondencia de hashes de los commits fuente

Los hashes de la izquierda identifican los commits originales; los de la derecha, los mismos cambios en el historial sanitizado. Se conservaron los 13 commits fuente.

| Repositorio | Hash fuente | Hash publicable | Fecha y hora del autor | Mensaje |
|---|---|---|---|---|
| Backend | `99776d1` | `99776d1` | 2026-11-22 20:04:59 -03:00 | `feat: configura base Maven y modelo de persistencia` |
| Backend | `f9c9b4e` | `f9c9b4e` | 2026-11-22 20:05:08 -03:00 | `feat: implementa CRUD del catalogo y errores API` |
| Backend | `05f9e8b` | `05f9e8b` | 2026-11-22 20:05:18 -03:00 | `feat: agrega autenticacion JWT y administracion de usuarios` |
| Backend | `89c6276` | `89c6276` | 2026-11-22 20:05:24 -03:00 | `feat: procesa compras y conserva boletas historicas` |
| Backend | `3594c55` | `39ba401` | 2026-11-22 20:05:30 -03:00 | `docs: documenta contratos e implementacion EP3` |
| Backend | `7e38beb` | `ead37b1` | 2026-11-22 20:18:15 -03:00 | `docs: actualiza guia con integracion React` |
| Backend | `8d3f007` | `6c45abb` | 2026-11-22 20:27:43 -03:00 | `chore: prepara ejecucion local React y Supabase` |
| Backend | `bbac9dd` | `7c52312` | 2026-11-22 20:28:32 -03:00 | `docs: corrige puerto del session pooler Supabase` |
| Backend | `cc068c8` | `b46d13e` | 2026-11-22 23:55:00 -03:00 | `docs: registra pruebas manuales de integracion EP3` |
| Frontend | `a86a6d7` | `4824093` | 2026-11-22 20:05:54 -03:00 | `chore: inicializa repositorio del frontend EP2` |
| Frontend | `98df8ab` | `75f508e` | 2026-11-22 20:12:19 -03:00 | `feat: conecta catalogo sesion y checkout con la API` |
| Frontend | `ec33310` | `9800c32` | 2026-11-22 20:17:46 -03:00 | `feat: conecta panel CRUD y permisos de vendedor` |
| Frontend | `a7c95b7` | `101050d` | 2026-11-22 20:27:39 -03:00 | `fix: desactiva datos demo en modo API` |

La verificación comparó autor, correo de autor, fecha y hora de autor, committer, fecha y hora de commit y mensaje de cada commit fuente. No hubo discrepancias. Los commits de integración que descienden de los cambios sanitizados también tienen nuevos hashes.

## Responsabilidades para revisión y defensa — 2026-11-24

El equipo distribuyó estos bloques para que cada integrante los revise y pueda explicarlos en la defensa. Este reparto es una guía de responsabilidad académica; no se usa como evidencia para reatribuir commits.

| Integrante | Bloques a revisar y explicar |
|---|---|
| Jordan Guzmán (`Jordan1798`) | Normalización de RUN, reglas del descuento Duoc y carga segura de imágenes en Supabase Storage. |
| Mario Tepe (`MarioTepe`) | Administración de catálogo, bajas lógicas y reportes por período de ventas. |
| Luis Contreras (`Luis007contreras`) | Perfiles, notificaciones, documentación y despliegue AWS. |

Los seis commits locales de cierre conservan los autores y committers que constan actualmente. En ausencia de confirmación individual del desarrollo, no se atribuyen a otro integrante. Si alguien participó solo en revisión, se registra como revisor y no como autor.
