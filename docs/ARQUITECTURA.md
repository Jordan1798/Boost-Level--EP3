# Arquitectura del sistema

## Componentes

Boost Level EP3 se entrega como una aplicación web con un backend Spring Boot y un frontend React, en un repositorio con los directorios `backend/`, `frontend/` y `docs/`.

```mermaid
flowchart LR
  U[Browser React] -->|Axios: JSON y Bearer JWT| API[Spring Boot REST /api/v1]
  API --> CTRL[Controllers y DTO]
  CTRL --> SVC[Servicios de negocio]
  SVC --> REPO[Repositorios Spring Data JPA]
  SVC --> IMG[Servicio Supabase Storage]
  REPO --> DB[(PostgreSQL / Supabase)]
  DB --> REPO --> SVC --> CTRL --> U
```

## Backend

El backend es un monolito organizado por capas. Su código está en `backend/src/main/java/cl/boostlevel/backend/`.

| Capa | Responsabilidad |
|---|---|
| `controller` | Rutas HTTP `/api/v1`, parámetros, códigos de respuesta y documentación OpenAPI. |
| `dto` | Contratos de entrada/salida; no exponen entidades ni hashes de contraseña. |
| `service` | Casos de uso y reglas de negocio para catálogo, autenticación, administración, compras y carga de imágenes. |
| `repository` | Lectura y persistencia mediante Spring Data JPA. |
| `model` | Entidades y enums relacionados con usuario, categoría, producto, sesión y boletas. |
| `security` / `config` | JWT, roles, CORS, Spring Security, OpenAPI y provisionador inicial de ADMIN. |
| `exception` | Conversión de errores de validación/reglas a respuestas HTTP `ApiError`. |

Las migraciones Flyway están en `backend/src/main/resources/db/migration/`. Hibernate conserva `ddl-auto=none`; las migraciones no se ejecutan solo por iniciar la aplicación. `V4` permite rutas locales anteriores y URLs públicas de imágenes Supabase dentro del prefijo `productos/`.

## Frontend

La aplicación React + Vite está en `frontend/`. `src/paginas/` y `src/componentes/` presentan las vistas; `src/contexto/` coordina estado de tienda/sesión; `src/api/` configura Axios, DTO mappers y tokens de sesión. La URL se establece con `VITE_API_BASE_URL`, normalmente `http://localhost:8080/api/v1` durante desarrollo.

En producción, Nginx sirve `frontend/dist` desde `/var/www/boost-level-ep3` y conserva el fallback de React Router a `index.html`. Axios usa `/api/v1` en el mismo origen HTTPS; Nginx envía esa ruta a `127.0.0.1:8080`. Systemd ejecuta el JAR como usuario sin privilegios `boostlevel`, con límites de memoria y reinicio automático. Las variables de base de datos y JWT permanecen fuera del repositorio en `/etc/boost-level/backend.env`; Flyway y el bootstrap ADMIN se mantienen desactivados. Detalles operativos: [`DEPLIEGUE_AWS.md`](DEPLIEGUE_AWS.md).

El punto de entrada usa el modo API. El catálogo, sesión, paneles, perfil e historial consultan la API; el carrito mantiene estado local hasta confirmar la compra. CLIENTE y VENDEDOR usan `/mi-cuenta`; el perfil propio toma el usuario del JWT y solo cambia nombre/dirección. El historial de CLIENTE usa las rutas `/compras/mias`, limitadas en backend a su propio usuario. El panel distingue carga, error de conexión y respuesta exitosa con cero o más registros. Spring Security valida el Bearer token y los permisos del lado servidor, además de la protección de rutas en React.

Los archivos de imágenes se envían como `multipart/form-data` desde React al backend. Solo ADMIN puede cargar; el servicio detecta la firma binaria, crea nombres únicos y usa la clave de servidor para escribir en Supabase Storage. La respuesta expone solo la URL pública; nunca devuelve ni registra la clave. Los objetos no se eliminan al reemplazar una foto para conservar referencias.

Los estados de producto y categoría se cambian con PATCH y baja lógica. Una categoría no puede desactivarse si conserva productos activos; un producto no se reactiva mientras su categoría esté inactiva. ADMIN puede reactivar usuarios; la baja revoca sesiones y bloquea la auto desactivación y la del último ADMIN. VENDEDOR conserva lectura de productos y ventas, pero no puede escribir en Storage, modificar el catálogo ni administrar usuarios.

## Persistencia y reglas sensibles

PostgreSQL contiene categorías, productos, usuarios, sesiones JWT, tokens refresh, boletas y detalles. Los endpoints de compras delegan cálculo de precios, descuentos, disponibilidad y totales en el backend. La confirmación y descuento de stock se ejecutan dentro de una transacción. El `intentoId` único hace idempotentes los reintentos con el mismo cliente y solicitud; si el pago simulado se rechaza, no se crea boleta ni se descuenta stock.

El Access Token JWT es de corta duración. El Refresh Token opaco se rota y se almacena como hash en la base; logout revoca la sesión, y el backend consulta la vigencia de esa sesión en solicitudes autenticadas. Las claves de PostgreSQL y JWT se entregan mediante variables de entorno, nunca en código.

## Pruebas

- Backend: `backend/src/test/java/`; JUnit/Spring Boot con perfil H2.
- Frontend: tests Vitest en `frontend/src/`; verifican la UI y las utilidades del modo de pruebas.
- El detalle de las ejecuciones automatizadas y de las pruebas manuales reportadas está en [INTEGRACION_FRONTEND.md](INTEGRACION_FRONTEND.md).

Los tests automáticos no se conectan a Supabase. Las pruebas manuales contra Supabase se identifican como resultados comunicados por el equipo, no como resultados de la suite automatizada.
