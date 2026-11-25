# Bitácora de avances y commits sugeridos — Backend-Boost-Level EP3

Este archivo registra avances locales y mensajes sugeridos para futuros commits. No confirma que exista un commit ni asigna autorías sin confirmación. La carpeta de contexto está excluida por `.gitignore` y no debe subirse al repositorio.

## 2026-11-22 — Etapa 1: modelo y persistencia

- **Fecha y hora real de finalización:** 2026-11-22; la hora exacta no quedó registrada al cerrar este avance.
- **Funcionalidad implementada:** entidades y repositorios para Usuario, Categoria, Producto, Boleta y DetalleBoleta; enums de roles/estados/modalidad; migraciones Flyway V1 y V2; perfil H2 de pruebas; Flyway desactivado por defecto y Hibernate con `ddl-auto=none`.
- **Archivos creados o modificados:** `pom.xml`, `.gitignore`, `src/main/resources/application.properties`, `src/test/resources/application-test.properties`, `src/main/java/cl/boostlevel/backend/model/`, `src/main/java/cl/boostlevel/backend/repository/`, `src/main/resources/db/migration/V1__create_core_schema.sql`, `src/main/resources/db/migration/V2__seed_ep2_catalog.sql`, `src/test/java/cl/boostlevel/backend/BackendApplicationTests.java`, `src/test/java/cl/boostlevel/backend/repository/PersistenciaRepositoryTest.java`.
- **Resultado de pruebas:** `mvnw.cmd clean compile` y `mvnw.cmd test` finalizaron con `BUILD SUCCESS`; 4 pruebas, 0 fallos, 0 errores. Ejecutadas con JDK 21 y base H2 aislada. No se aplicaron migraciones a Supabase.
- **Mensaje sugerido para el commit:** `feat: agrega modelo JPA, repositorios y migraciones iniciales`
- **Integrante responsable:** No confirmado.

## 2026-11-22 19:30:27 -03:00 — Base Axios para integración React

- **Fecha y hora real de finalización:** 2026-11-22 19:30:27 -03:00, registrada tras completar `npm run build`.
- **Funcionalidad implementada:** se inició la conexión del frontend EP2 con el contrato real del backend. Se incorporó Axios, una URL configurable con `VITE_API_BASE_URL`, almacenamiento de access/refresh tokens en `sessionStorage`, envío Bearer, renovación coordinada ante `401` y limpieza de sesión cuando refresh falla. Se agregaron operaciones API para catálogo público, registro/login/logout, cambio de contraseña y compra/historial. Se dejó `.env.example` de frontend sin credenciales y se actualizó la guía para aclarar que esta es la base de transporte y que falta cablear las pantallas por etapas. El flujo visual y la persistencia local existente aún no fueron sustituidos.
- **Archivos creados o modificados:** `Contexto-Boost-Level-EP3/01_Frontend_EP2/Boost_Level_Frontend/package.json`; `Contexto-Boost-Level-EP3/01_Frontend_EP2/Boost_Level_Frontend/package-lock.json`; `Contexto-Boost-Level-EP3/01_Frontend_EP2/Boost_Level_Frontend/.env.example`; `Contexto-Boost-Level-EP3/01_Frontend_EP2/Boost_Level_Frontend/src/api/http.js`; `Contexto-Boost-Level-EP3/01_Frontend_EP2/Boost_Level_Frontend/src/api/session.tokens.js`; `Contexto-Boost-Level-EP3/01_Frontend_EP2/Boost_Level_Frontend/src/api/boostlevel.api.js`; `docs/INTEGRACION_FRONTEND.md`; `Contexto-Boost-Level-EP3/BITACORA_COMMITS.md`.
- **Resultado de pruebas:** `npm run build`: BUILD SUCCESS con Vite 8.3.5. No se ejecutaron pruebas frontend. La suite de backend se ejecutó inmediatamente antes, a las 19:27:38 -03:00, con Java 21.0.11: BUILD SUCCESS, 36 pruebas, 0 fallos y 0 errores.
- **Mensaje sugerido para el commit:** `feat(frontend): agrega cliente Axios y renovación de sesión`
- **Integrante responsable:** No confirmado.

## 2026-11-22 — Etapa 2: revisión de migraciones

- **Fecha y hora real de finalización:** 2026-11-22; la hora exacta de cierre de la revisión no quedó registrada.
- **Funcionalidad implementada:** revisión estática de compatibilidad PostgreSQL, relaciones, restricciones, baja lógica, datos de catálogo y ofertas. No se modificó ni ejecutó SQL. Se preparó un procedimiento de preflight y aplicación controlada pendiente de autorización.
- **Archivos creados o modificados:** Ninguno en esta revisión.
- **Resultado de pruebas:** catálogo cotejado con el frontend EP2: 9 categorías, 11 productos y 4 ofertas (AC001, AC002, CO001, MS001). Revisión estática; no se ejecutó contra PostgreSQL ni contra Supabase.
- **Mensaje sugerido para el commit:** `docs: documenta revisión de migraciones V1 y V2`
- **Integrante responsable:** No confirmado.

## 2026-11-22 03:13:30 -03:00 — Inicio de esta bitácora

- **Fecha y hora real de finalización:** 2026-11-22 03:13:30 -03:00.
- **Funcionalidad implementada:** creación de esta bitácora y registro de los avances previos conocidos. Las horas previas se dejan explícitamente como no registradas.
- **Archivos creados o modificados:** `Contexto-Boost-Level-EP3/BITACORA_COMMITS.md`.
- **Resultado de pruebas:** no aplica; se verificó que el archivo no existía antes de crearlo. No se ejecutaron pruebas del proyecto.
- **Mensaje sugerido para el commit:** `docs: inicia bitácora local de avances EP3`
- **Integrante responsable:** No confirmado.

## 2026-11-22 03:30:48 -03:00 — Preflight Supabase pendiente

- **Fecha y hora real de finalización:** 2026-11-22 03:30:48 -03:00 (intento detenido antes de conectarse).
- **Funcionalidad implementada:** ninguna. El preflight de solo lectura se detuvo antes de abrir conexión porque `DB_PASSWORD` no está disponible en el entorno de este proceso ni en las variables de usuario/sistema.
- **Archivos creados o modificados:** `Contexto-Boost-Level-EP3/BITACORA_COMMITS.md`.
- **Resultado de pruebas:** no aplica; no se ejecutó ninguna consulta, migración, prueba o conexión a Supabase.
- **Mensaje sugerido para el commit:** `docs: registra estado pendiente del preflight Supabase`
- **Integrante responsable:** No confirmado.

## 2026-11-22 03:37:10 -03:00 — Segundo intento de preflight

- **Fecha y hora real de finalización:** 2026-11-22 03:37:10 -03:00.
- **Funcionalidad implementada:** ninguna. Revisión del entorno repetida tras la confirmación del usuario; `DB_PASSWORD` continúa ausente en el proceso y en las variables de usuario/sistema.
- **Archivos creados o modificados:** `Contexto-Boost-Level-EP3/BITACORA_COMMITS.md`.
- **Resultado de pruebas:** no aplica; no se abrió conexión, no se ejecutó SQL y no se aplicaron migraciones.
- **Mensaje sugerido para el commit:** `docs: registra segundo intento de preflight Supabase`
- **Integrante responsable:** No confirmado.

## 2026-11-22 11:47:05 -03:00 — Corrección de autoconfiguración Flyway

- **Fecha y hora real de finalización:** 2026-11-22 11:47:05 -03:00.
- **Funcionalidad implementada:** se reemplazó la dependencia directa `flyway-core` por `spring-boot-starter-flyway` 4.0.10; se mantuvo `flyway-database-postgresql` 11.14.1 y la configuración `spring.flyway.enabled=${FLYWAY_ENABLED:false}`. Se conservó `spring.jpa.hibernate.ddl-auto=none`.
- **Archivos creados o modificados:** `pom.xml`, `Contexto-Boost-Level-EP3/BITACORA_COMMITS.md`.
- **Resultado de pruebas:** `mvnw.cmd clean test` con JDK 21 y perfil H2: BUILD SUCCESS, 4 pruebas, 0 fallos y 0 errores. `mvnw.cmd dependency:tree` confirmó el starter de Boot 4.0.10 y Flyway PostgreSQL/core 11.14.1. No se inició la aplicación con Flyway habilitado ni se conectó a Supabase.
- **Mensaje sugerido para el commit:** `fix: activa autoconfiguración Flyway para PostgreSQL`
- **Integrante responsable:** No confirmado.

## 2026-11-22 11:53:43 -03:00 — Aplicación inicial de V1 y V2 en Supabase

- **Fecha y hora real de finalización:** 2026-11-22 11:53:43, informadas por el usuario.
- **Funcionalidad implementada:** aplicación de las migraciones V1 y V2 en Supabase Boost-Level con baseline 0 por la función `rls_auto_enable`. El usuario confirma 9 categorías, 11 productos y 4 ofertas.
- **Archivos creados o modificados:** ninguno para la aplicación remota; este registro se añade a `BITACORA_COMMITS.md`.
- **Resultado de pruebas/verificación:** resultado reportado por el usuario: 5 tablas, 9 categorías, 11 productos y 4 ofertas. No se volvió a consultar Supabase desde este entorno.
- **Mensaje sugerido para el commit:** `docs: registra aplicación de migraciones iniciales`
- **Integrante responsable:** No confirmado; ejecución reportada por el usuario.

## 2026-11-22 16:44:28 -03:00 — CRUD inicial de categorías y productos

- **Fecha y hora real de finalización:** 2026-11-22 16:44:28 -03:00 (registro de compilación completada).
- **Funcionalidad implementada:** DTO de entrada/salida, servicios de catálogo, validaciones de dominio, baja lógica, manejo HTTP de errores, controladores `/api/v1`, OpenAPI/Swagger 3.0.3 y filtro de Spring Security por ruta. Lecturas GET del catálogo son públicas; escrituras requieren autenticación HTTP Basic.
- **Archivos creados o modificados:** `pom.xml`; repositorios `CategoriaRepository.java` y `ProductoRepository.java`; paquetes `dto/categoria/`, `dto/producto/`, `service/`, `controller/`, `exception/`, `config/`.
- **Resultado de pruebas:** `mvnw.cmd -DskipTests compile` con JDK 21: BUILD SUCCESS, 27 archivos Java compilados con `release 21`. La suite de pruebas de la etapa aún está pendiente. No se conectó ni modificó Supabase.
- **Mensaje sugerido para el commit:** `feat: implementa CRUD de categorías con baja lógica`
- **Mensaje sugerido para el commit:** `feat: implementa CRUD de productos con validaciones EP2`
- **Mensaje sugerido para el commit:** `feat: documenta API de catálogo con OpenAPI`
- **Integrante responsable:** No confirmado.

## 2026-11-22 16:48:11 -03:00 — Pruebas de catálogo y OpenAPI

- **Fecha y hora real de finalización:** 2026-11-22 16:48:11 -03:00.
- **Funcionalidad implementada:** vista administrativa autenticada que incluye registros inactivos; actualización de registros ya desactivados sin reactivarlos; pruebas de integración de rutas, autenticación, validación, CRUD, baja lógica y OpenAPI; pruebas unitarias de creación/normalización y ofertas.
- **Archivos creados o modificados:** `src/main/java/cl/boostlevel/backend/controller/CatalogoAdministracionController.java`; `src/main/java/cl/boostlevel/backend/repository/CategoriaRepository.java`; `src/main/java/cl/boostlevel/backend/repository/ProductoRepository.java`; `src/main/java/cl/boostlevel/backend/service/CategoriaService.java`; `src/main/java/cl/boostlevel/backend/service/ProductoService.java`; `src/test/java/cl/boostlevel/backend/controller/CatalogoCrudIntegrationTest.java`; `src/test/java/cl/boostlevel/backend/service/ProductoServiceTest.java`; `Contexto-Boost-Level-EP3/BITACORA_COMMITS.md`.
- **Resultado de pruebas:** `mvnw.cmd clean test` con JDK 21 y perfil H2: BUILD SUCCESS, 10 pruebas, 0 fallos y 0 errores. El primer intento encontró una inyección Jackson 2 incompatible con Boot 4 en el test; se cambió el test a JsonPath y la ejecución siguiente pasó. No se conectó a Supabase.
- **Mensaje sugerido para el commit:** `feat: implementa CRUD de categorías con baja lógica`
- **Mensaje sugerido para el commit:** `feat: implementa CRUD de productos con validaciones EP2`
- **Mensaje sugerido para el commit:** `feat: documenta API de catálogo con OpenAPI y seguridad por ruta`
- **Mensaje sugerido para el commit:** `test: cubre CRUD de catálogo y reglas de negocio`
- **Integrante responsable:** No confirmado.

## 2026-11-22 16:59:21 -03:00 — Verificación manual de consultas Swagger

- **Fecha y hora real de finalización:** El usuario informó que la verificación ya estaba realizada; no indicó la hora de ejecución. Registro agregado el 2026-11-22 16:59:21 -03:00.
- **Funcionalidad verificada:** `GET /api/v1/productos/AC002` y `GET /api/v1/categorias/cat-3` responden HTTP 200; identificadores inexistentes responden HTTP 404.
- **Archivos creados o modificados:** `Contexto-Boost-Level-EP3/BITACORA_COMMITS.md`.
- **Resultado de pruebas:** resultado manual reportado por el usuario. No se repitieron las consultas.
- **Mensaje sugerido para el commit:** `test: registra verificación manual de consultas Swagger`
- **Integrante responsable:** Usuario que reporta los resultados; integrante específico no confirmado.

## 2026-11-22 17:08:53 -03:00 — Autenticación JWT y autorización por roles (etapa 3, base funcional)

- **Fecha y hora real de finalización:** 2026-11-22 17:08:53 -03:00, según la finalización de `mvnw.cmd clean test`.
- **Funcionalidad implementada:** reemplazo de HTTP Basic por JWT HS256 de 15 minutos y sesiones revocables; registro público que crea exclusivamente CLIENTE, login, refresh token opaco rotativo (persistido como SHA-256), logout que revoca la sesión, hash BCrypt (coste 12), roles vigentes ADMIN/VENDEDOR/CLIENTE, 401/403 y esquema Bearer JWT en OpenAPI. Se añadió V3 para tablas de sesión y refresh token. Se mantuvo `ddl-auto=none` y no se aplicó V3 ni se conectó a Supabase. El registro requiere correos `duoc.cl`, `profesor.duoc.cl` o `gmail.com`, RUN normalizado, mayoría de edad y contraseña de al menos 12 caracteres con máximo de 72 bytes para BCrypt.
- **Archivos creados o modificados:** `pom.xml`; `src/main/java/cl/boostlevel/backend/config/SeguridadConfig.java`; `src/main/java/cl/boostlevel/backend/config/OpenApiConfig.java`; `src/main/java/cl/boostlevel/backend/security/JwtUserConverter.java`; `src/main/java/cl/boostlevel/backend/model/SesionJwt.java`; `src/main/java/cl/boostlevel/backend/model/TokenRefresco.java`; `src/main/java/cl/boostlevel/backend/repository/SesionJwtRepository.java`; `src/main/java/cl/boostlevel/backend/repository/TokenRefrescoRepository.java`; `src/main/java/cl/boostlevel/backend/dto/auth/RegistroRequest.java`; `src/main/java/cl/boostlevel/backend/dto/auth/LoginRequest.java`; `src/main/java/cl/boostlevel/backend/dto/auth/RefreshRequest.java`; `src/main/java/cl/boostlevel/backend/dto/auth/AuthResponse.java`; `src/main/java/cl/boostlevel/backend/service/AutenticacionService.java`; `src/main/java/cl/boostlevel/backend/controller/AutenticacionController.java`; `src/main/java/cl/boostlevel/backend/controller/CategoriaController.java`; `src/main/java/cl/boostlevel/backend/controller/ProductoController.java`; `src/main/java/cl/boostlevel/backend/controller/CatalogoAdministracionController.java`; `src/main/resources/application.properties`; `src/main/resources/db/migration/V3__jwt_sessions.sql`; `src/test/resources/application-test.properties`; `src/test/java/cl/boostlevel/backend/controller/AutenticacionSecurityIntegrationTest.java`; `src/test/java/cl/boostlevel/backend/controller/CatalogoCrudIntegrationTest.java`; `src/test/java/cl/boostlevel/backend/service/AutenticacionServiceTest.java`; `Contexto-Boost-Level-EP3/BITACORA_COMMITS.md`.
- **Resultado de pruebas:** JDK 21.0.11 y H2 local. `mvnw.cmd clean test`: BUILD SUCCESS, 14 pruebas, 0 fallos y 0 errores. Se verificaron registro/login, BCrypt, cliente sin acceso ADMIN, vendedor de solo lectura, refresh y rechazo de reutilización, logout que invalida acceso y refresh, respuestas 401/403 y esquema Bearer de Swagger. No se ejecutó ninguna migración contra Supabase.
- **Mensaje sugerido para el commit:** `feat: agrega autenticacion JWT y control de acceso por roles`
- **Integrante responsable:** No confirmado.

## 2026-11-22 17:43:45 -03:00 — Documentación OpenAPI y errores de seguridad

- **Fecha y hora real de finalización:** 2026-11-22 17:43:45 -03:00, hora reportada al finalizar `mvnw.cmd clean test`.
- **Funcionalidad implementada:** se documentaron las respuestas exitosas y los errores aplicables de todos los endpoints existentes de autenticación, categorías, productos y administración, con esquema y ejemplos JSON compatibles con `ApiError`. Swagger ahora explica expiración del access token, vigencia y rotación del refresh token, y revocación de la sesión. Los errores de Spring Security 401/403 ahora devuelven JSON `ApiError` con los mensajes solicitados. Se retiraron las referencias residuales a Basic Auth en OpenAPI.
- **Archivos creados o modificados:** `src/main/java/cl/boostlevel/backend/config/SeguridadConfig.java`; `src/main/java/cl/boostlevel/backend/config/OpenApiConfig.java`; `src/main/java/cl/boostlevel/backend/controller/AutenticacionController.java`; `src/main/java/cl/boostlevel/backend/controller/CategoriaController.java`; `src/main/java/cl/boostlevel/backend/controller/ProductoController.java`; `src/main/java/cl/boostlevel/backend/controller/CatalogoAdministracionController.java`; `src/main/java/cl/boostlevel/backend/dto/auth/AuthResponse.java`; `src/test/java/cl/boostlevel/backend/controller/CatalogoCrudIntegrationTest.java`; `src/test/java/cl/boostlevel/backend/controller/AutenticacionSecurityIntegrationTest.java`; `Contexto-Boost-Level-EP3/BITACORA_COMMITS.md`.
- **Resultado de pruebas:** con JDK 21.0.11 y H2, `mvnw.cmd clean test`: BUILD SUCCESS, 14 pruebas, 0 fallos y 0 errores. Las pruebas comprueban la presencia de ejemplos/esquema de error en OpenAPI, ausencia del esquema Basic Auth y los mensajes JSON reales 401/403. Una aserción inicial esperaba el ejemplo escapado como texto; se ajustó al objeto JSON que devuelve springdoc y la ejecución completa posterior pasó.
- **Mensaje sugerido para el commit:** `docs: completa respuestas y ejemplos OpenAPI para todos los endpoints`
- **Integrante responsable:** No confirmado.

## 2026-11-22 17:59:10 -03:00 — CRUD administrativo y provisionamiento seguro de usuarios

- **Fecha y hora real de finalización:** 2026-11-22 17:59:10 -03:00, según la finalización de `mvnw.cmd clean test`.
- **Funcionalidad implementada:** endpoints ADMIN-only para listar, consultar, crear, actualizar y desactivar usuarios (`/api/v1/admin/usuarios`). El rol solo se asigna desde estas operaciones administrativas; el alta pública conserva el rol CLIENTE. DTO de respuesta explícito sin contraseña ni hash; las altas aplican BCrypt y validan dominio de correo, formato RUN, edad mínima y longitud de contraseña. La baja lógica revoca sesiones y refresh tokens en la misma transacción. Se bloquea la baja o degradación del último ADMIN activo. Se añadió provisionamiento inicial opcional, desactivado por defecto, que lee todos los datos del ADMIN desde variables de entorno y solo crea la cuenta si no hay un ADMIN activo. Se añadieron GET de ventas confirmadas (`/api/v1/admin/ventas` y `/{id}`) para lectura de ADMIN/VENDEDOR; las modificaciones no están habilitadas para VENDEDOR. VENDEDOR no puede consultar categorías administrativas ni usuarios. Se añadió manejo HTTP 403 para denegaciones de `@PreAuthorize`, que las pruebas detectaron inicialmente respondían 500.
- **Archivos creados o modificados:** `src/main/java/cl/boostlevel/backend/model/Usuario.java`; `src/main/java/cl/boostlevel/backend/repository/UsuarioRepository.java`; `src/main/java/cl/boostlevel/backend/repository/SesionJwtRepository.java`; `src/main/java/cl/boostlevel/backend/repository/TokenRefrescoRepository.java`; `src/main/java/cl/boostlevel/backend/dto/usuario/UsuarioAdminCreateRequest.java`; `src/main/java/cl/boostlevel/backend/dto/usuario/UsuarioAdminUpdateRequest.java`; `src/main/java/cl/boostlevel/backend/dto/usuario/UsuarioAdminResponse.java`; `src/main/java/cl/boostlevel/backend/dto/venta/VentaDetalleResponse.java`; `src/main/java/cl/boostlevel/backend/dto/venta/VentaResponse.java`; `src/main/java/cl/boostlevel/backend/service/UsuarioAdminService.java`; `src/main/java/cl/boostlevel/backend/service/VentaLecturaService.java`; `src/main/java/cl/boostlevel/backend/controller/UsuarioAdminController.java`; `src/main/java/cl/boostlevel/backend/controller/VentaLecturaController.java`; `src/main/java/cl/boostlevel/backend/config/PrimerAdminProvisioner.java`; `src/main/java/cl/boostlevel/backend/controller/CatalogoAdministracionController.java`; `src/main/java/cl/boostlevel/backend/exception/ApiExceptionHandler.java`; `src/test/java/cl/boostlevel/backend/controller/UsuarioAdminIntegrationTest.java`; `docs/PRIMER_ADMIN.md`; `Contexto-Boost-Level-EP3/BITACORA_COMMITS.md`.
- **Resultado de pruebas:** JDK 21.0.11 con H2. `mvnw.cmd clean test`: BUILD SUCCESS, 22 pruebas, 0 fallos y 0 errores. Incluye pruebas de 401/403 por rol, documentación Swagger de usuarios y ventas, lectura permitida del vendedor para productos y ventas, rechazo de administración de usuarios/categorías y escritura de ventas, alta y cambio de rol, BCrypt, DTO y esquema OpenAPI sin password/hash, bloqueo del último ADMIN, revocación de sesiones/refresh tokens y provisión inicial única. No se ejecutaron migraciones ni consultas contra Supabase.
- **Mensaje sugerido para el commit:** `feat: agrega administracion segura de usuarios y roles`
- **Integrante responsable:** No confirmado.

## 2026-11-22 18:07:37 -03:00 — Corrección de activación del provisionador ADMIN

- **Fecha y hora real de finalización:** 2026-11-22 18:07:37 -03:00, según la finalización de `mvnw.cmd clean test`.
- **Funcionalidad implementada:** se corrigió la discrepancia: la condición del provisionador consultaba `BOOTSTRAP_ADMIN_ENABLED`, mientras que la guía indicaba `BOOSTLEVEL_BOOTSTRAP_ADMIN_ENABLED`. Ahora `application.properties` enlaza `BOOSTLEVEL_BOOTSTRAP_ADMIN_ENABLED` a `boostlevel.bootstrap-admin.enabled`, que es la propiedad que evalúa `@ConditionalOnProperty`. Se alineó la guía y el mensaje de log. Se añadió una prueba de arranque H2 que activa la misma propiedad, comprueba la creación del primer ADMIN y verifica que la contraseña se persiste con BCrypt.
- **Archivos creados o modificados:** `src/main/resources/application.properties`; `src/main/java/cl/boostlevel/backend/config/PrimerAdminProvisioner.java`; `docs/PRIMER_ADMIN.md`; `src/test/java/cl/boostlevel/backend/config/PrimerAdminProvisionerIntegrationTest.java`; `Contexto-Boost-Level-EP3/BITACORA_COMMITS.md`.
- **Resultado de pruebas:** con JDK 21.0.11 y H2, `mvnw.cmd clean test`: BUILD SUCCESS, 23 pruebas, 0 fallos y 0 errores. La prueba de provisionamiento aisló un esquema H2 y confirmó el arranque con el provisionador activado. No se conectó ni modificó Supabase.
- **Mensaje sugerido para el commit:** `fix: alinea variable de entorno del provisionamiento ADMIN`
- **Integrante responsable:** No confirmado.

## 2026-11-22 18:36:21 -03:00 — Gestión segura de contraseñas (etapa 3.3)

- **Fecha y hora real de finalización:** 2026-11-22 18:36:21 -03:00, registrada al finalizar `mvnw.cmd clean test` con Java 21.0.11.
- **Funcionalidad implementada:** `PATCH /api/v1/admin/usuarios/{id}/password` permite al ADMIN restablecer la contraseña de una cuenta activa sin pedir la anterior; `PATCH /api/v1/auth/password` permite el cambio al usuario autenticado tras verificar la clave actual con BCrypt y confirmar la nueva. Ambos aplican la política compartida (mínimo 12 caracteres y máximo 72 bytes para BCrypt), guardan únicamente BCrypt, responden sin incluir secretos y revocan todas las sesiones y refresh tokens en la misma transacción. El cambio propio invalida también el token con que se hizo la llamada. El restablecimiento administrativo no altera el perfil ni el rol. Se documentaron en OpenAPI los códigos HTTP y ejemplos `ApiError`; no se integró recuperación por correo ni se modificó Supabase.
- **Archivos creados o modificados:** `src/main/java/cl/boostlevel/backend/dto/auth/CambioPasswordRequest.java`; `src/main/java/cl/boostlevel/backend/dto/usuario/RestablecerPasswordRequest.java`; `src/main/java/cl/boostlevel/backend/service/PoliticaContrasenas.java`; `src/main/java/cl/boostlevel/backend/service/RevocadorSesiones.java`; `src/main/java/cl/boostlevel/backend/service/AutenticacionService.java`; `src/main/java/cl/boostlevel/backend/service/UsuarioAdminService.java`; `src/main/java/cl/boostlevel/backend/repository/UsuarioRepository.java`; `src/main/java/cl/boostlevel/backend/controller/AutenticacionController.java`; `src/main/java/cl/boostlevel/backend/controller/UsuarioAdminController.java`; `src/main/java/cl/boostlevel/backend/config/SeguridadConfig.java`; `src/test/java/cl/boostlevel/backend/controller/AutenticacionSecurityIntegrationTest.java`; `src/test/java/cl/boostlevel/backend/controller/UsuarioAdminIntegrationTest.java`; `src/test/java/cl/boostlevel/backend/service/AutenticacionServiceTest.java`; `Contexto-Boost-Level-EP3/BITACORA_COMMITS.md`.
- **Resultado de pruebas:** Java 21.0.11, perfil H2; `mvnw.cmd clean test`: BUILD SUCCESS, 28 pruebas, 0 fallos, 0 errores. Incluye contraseña actual incorrecta, confirmación distinta, solo ADMIN en el restablecimiento, usuario inactivo, BCrypt y ausencia de exposición en respuestas, revocación de múltiples sesiones y refresh tokens, rechazo de access/refresh tras el cambio y existencia de ambos PATCH/respuestas en `/v3/api-docs`.
- **Mensaje sugerido para el commit:** `feat: agrega cambio y restablecimiento seguro de contrasenas`
- **Integrante responsable:** No confirmado.

## 2026-11-22 18:49:40 -03:00 — Compras, boletas y stock (etapa 4)

- **Fecha y hora real de finalización:** 2026-11-22 18:49:40 -03:00, registrada al terminar `mvnw.cmd clean test` con Java 21.0.11.
- **Funcionalidad implementada:** se revisaron ERS 2.2, reglas y flujo del checkout EP2, y el esquema/entidades existentes. `POST /api/v1/compras` admite invitado o CLIENTE autenticado; calcula montos con precios vigentes/oferta del catálogo, usa el precio informado solo para detectar cambios desde el resumen, aplica 20% únicamente a CLIENTE activo con dominio exacto `duoc.cl`, y mantiene despacho/retiro a costo cero y pago simulado. En rechazo responde 402 sin boleta ni descuento de stock. En aprobación persiste boleta y detalles con instantánea histórica y actualiza existencias en una transacción. Las compras bloquean filas de productos en orden estable; `intento_id` único y revalidación protegen frente a overselling y reintentos. Se añadieron `GET /api/v1/compras/mias` y `GET /api/v1/compras/mias/{id}` para historial propio; el cliente se deriva del JWT y boletas ajenas devuelven 404. ADMIN/VENDEDOR mantienen lectura confirmada por `/api/v1/admin/ventas`. No se reciben ni almacenan tarjetas. El esquema V1 ya contiene boletas, detalles, `intento_id` único y versión de producto; no hizo falta nueva migración. No se ejecutó nada en Supabase.
- **Archivos creados o modificados:** `src/main/java/cl/boostlevel/backend/dto/compra/CompraLineaRequest.java`; `src/main/java/cl/boostlevel/backend/dto/compra/ContactoCompraRequest.java`; `src/main/java/cl/boostlevel/backend/dto/compra/EntregaCompraRequest.java`; `src/main/java/cl/boostlevel/backend/dto/compra/CompraRequest.java`; `src/main/java/cl/boostlevel/backend/service/CompraService.java`; `src/main/java/cl/boostlevel/backend/service/RegionesEntrega.java`; `src/main/resources/regiones-entrega.json` (catálogo de regiones y comunas tomado del frontend EP2); `src/main/java/cl/boostlevel/backend/controller/CompraController.java`; `src/main/java/cl/boostlevel/backend/config/SeguridadConfig.java`; `src/main/java/cl/boostlevel/backend/repository/ProductoRepository.java`; `src/main/java/cl/boostlevel/backend/repository/BoletaRepository.java`; `src/test/java/cl/boostlevel/backend/controller/CompraIntegrationTest.java`; `Contexto-Boost-Level-EP3/BITACORA_COMMITS.md`.
- **Resultado de pruebas:** Java 21.0.11, H2; `mvnw.cmd clean test`: BUILD SUCCESS, 35 pruebas, 0 fallos, 0 errores. Las nuevas pruebas verifican compra invitada, oferta e importes históricos, descuento Duoc, pago rechazado, falta de stock, precio cambiado, reintento duplicado, concurrencia con inventario unitario, acceso de vendedor denegado a comprar, propiedad de boletas y documentación OpenAPI. Se mantienen pasando las pruebas existentes de ventas para ADMIN/VENDEDOR. Supabase no fue contactado.
- **Mensaje sugerido para el commit:** `feat: agrega checkout transaccional con boletas y control de stock`
- **Integrante responsable:** No confirmado.


## 2026-11-22 19:27:38 -03:00 — Preparación de integración React y despliegue

- **Fecha y hora real de finalización:** 2026-11-22 19:27:38 -03:00, según `mvnw.cmd clean test` con Java 21.0.11.
- **Funcionalidad implementada:** CORS por lista de orígenes exactos en `CORS_ALLOWED_ORIGINS`, limitado a `/api/v1/**`, con autorización Bearer y sin cookies/credenciales CORS; la lista rechaza comodines. El puerto y los datos de conexión PostgreSQL ahora se parametrizan por `PORT`, `DB_URL`, `DB_USERNAME` y `DB_PASSWORD`. Se creó la guía de integración con contratos de rutas, DTO, roles, códigos de error, formato ApiError, flujos JWT/refresh/logout/compra y una lista de configuración AWS. Se añadió `.env.example` con placeholders únicamente; `.env` sigue ignorado. Flyway queda desactivado por defecto, Hibernate conserva `ddl-auto=none`. Se agregó prueba de preflight CORS; no se implementó Axios ni otra funcionalidad y no se contactó Supabase.
- **Archivos creados o modificados:** `src/main/java/cl/boostlevel/backend/config/CorsConfig.java`; `src/main/java/cl/boostlevel/backend/config/SeguridadConfig.java`; `src/main/resources/application.properties`; `docs/INTEGRACION_FRONTEND.md`; `.env.example`; `src/test/java/cl/boostlevel/backend/controller/CompraIntegrationTest.java`; `Contexto-Boost-Level-EP3/BITACORA_COMMITS.md`.
- **Resultado de pruebas:** JDK 21.0.11 y perfil H2; `mvnw.cmd clean test`: BUILD SUCCESS, 36 pruebas, 0 fallos, 0 errores. Incluye las 35 pruebas existentes y una nueva prueba CORS que confirma localhost permitido y origen no configurado rechazado. Se confirmó compilación con release 21. No se probaron credenciales ni conexiones AWS/Supabase.
- **Mensaje sugerido para el commit:** `docs: prepara contratos y configuración para integrar frontend`
- **Integrante responsable:** No confirmado.

## 2026-11-22 20:02:17 -03:00 — Guía de estudio EP3

- **Fecha y hora real de finalización:** 2026-11-22 20:02:17 -03:00.
- **Funcionalidad implementada:** se creó una guía didáctica basada en la implementación actual y las instrucciones EP3. Prioriza los criterios de backend, API REST/Swagger, integración, seguridad por roles y defensa individual; describe capas, estructura, relaciones JPA, DTO, CRUD, errores, BCrypt/JWT, refresh, Axios, compras/transacciones/stock, pruebas Spring/Vitest, preparación AWS y preguntas de defensa. Los ejemplos se contrastaron con el código real. Se aclara que Axios está preparado, pero el frontend todavía conserva el estado local de EP2 y no está integrado extremo a extremo. No se incluyeron secretos ni credenciales.
- **Archivos creados o modificados:** `material de estudio privado excluido de la entrega`; `Contexto-Boost-Level-EP3/BITACORA_COMMITS.md`.
- **Resultado de las verificaciones:** revisión documental de las instrucciones EP3 y lectura de controladores, servicios, entidades, configuración de seguridad, repositorios, módulos Axios y configuración de pruebas. No correspondía ejecutar pruebas automatizadas por ser un cambio exclusivamente documental. No se tocó Supabase.
- **Mensaje sugerido para el commit:** `docs: agrega guia de estudio y defensa de EP3`
- **Integrante responsable:** No confirmado.

## 2026-11-22 20:17:46 -03:00 — Integración de pantallas React con Axios

- **Fecha y hora real de finalización:** 2026-11-22 20:17:46 -03:00, hora registrada por Git al crear el commit `ec33310`.
- **Funcionalidad implementada:** la app React ahora habilita modo API en producción. Catálogo, sesión, registro y checkout quedaron conectados en el avance previo; esta etapa conecta CRUD de productos, categorías y usuarios, lecturas de ventas, historial/boletas y perfil. Se limitó la interfaz VENDEDOR a lectura de productos y pedidos, y la sesión guarda en `sessionStorage` solo tokens y datos básicos de identidad. El carrito sigue local al navegador; al confirmar, el backend decide precios, descuentos y stock. No se hizo compra end-to-end contra Supabase.
- **Archivos creados o modificados:** en el repositorio frontend `Contexto-Boost-Level-EP3/01_Frontend_EP2/Boost_Level_Frontend/`: `src/api/session.tokens.js`; `src/services/api.tienda.service.js`; `src/contexto/SessionProvider.jsx`; `src/contexto/TiendaProvider.jsx`; `src/hooks/useApp.js`; `src/componentes/formularios/UsuarioForm.jsx`; `src/componentes/layout/AdminLayout.jsx`; `src/componentes/navegacion/RutaAdmin.jsx`; páginas de productos, categorías, usuarios, perfil, pedidos y sus detalles.
- **Resultado de las pruebas:** Vitest: 5 archivos, 33 pruebas aprobadas; Vite `npm run build`: BUILD SUCCESS. No se llamó a Supabase. No se afirma prueba de red real entre navegador y backend.
- **Commit local:** `ec33310` — `feat: conecta panel CRUD y permisos de vendedor` — creado 2026-11-22 20:17:46 -03:00.
- **Integrante responsable:** Jordan Guzmán, identidad Git configurada y confirmada por el usuario.

## 2026-11-22 20:18:15 -03:00 — Actualización de guía tras integrar pantallas

- **Fecha y hora real de finalización:** 2026-11-22 20:18:15 -03:00, hora registrada por Git al crear el commit `7e38beb`.
- **Funcionalidad implementada:** se actualizó la guía de estudio y el contrato de integración para reflejar la conexión real de pantallas, el uso local del carrito, el rol VENDEDOR de solo lectura y el límite de las pruebas (sin end-to-end contra Supabase).
- **Archivos creados o modificados:** `material de estudio privado excluido de la entrega`; `docs/INTEGRACION_FRONTEND.md`.
- **Resultado de las verificaciones:** contenido contrastado con los componentes React conectados y los contratos backend. El build y Vitest indicados en la entrada anterior están verdes; este commit fue solo documental.
- **Commit local:** `7e38beb` — `docs: actualiza guia con integracion React` — creado 2026-11-22 20:18:15 -03:00.
- **Integrante responsable:** Jordan Guzmán, identidad Git configurada y confirmada por el usuario.

## Registro de commits locales iniciales — 2026-11-22

No existía una carpeta `.git` en ninguno de los proyectos. Se inicializaron repositorios independientes y se agruparon los archivos actuales según las funcionalidades de la bitácora. Los timestamps siguientes son los tiempos reales en que Git creó los commits hoy; no reconstruyen fechas históricas de desarrollo. Todos usan la identidad Git configurada y confirmada de Jordan Guzmán. No se asignó contribución a Luis ni a Mario.

### Backend (`Backend-Boost-Level`)

| Fecha/hora local | Commit | Mensaje | Autor |
|---|---|---|---|
| 2026-11-22 20:04:59 -03:00 | `99776d1` | `feat: configura base Maven y modelo de persistencia` | Jordan Guzmán |
| 2026-11-22 20:05:08 -03:00 | `f9c9b4e` | `feat: implementa CRUD del catalogo y errores API` | Jordan Guzmán |
| 2026-11-22 20:05:18 -03:00 | `05f9e8b` | `feat: agrega autenticacion JWT y administracion de usuarios` | Jordan Guzmán |
| 2026-11-22 20:05:24 -03:00 | `89c6276` | `feat: procesa compras y conserva boletas historicas` | Jordan Guzmán |
| 2026-11-22 20:05:30 -03:00 | `3594c55` | `docs: documenta contratos e implementacion EP3` | Jordan Guzmán |
| 2026-11-22 20:18:15 -03:00 | `7e38beb` | `docs: actualiza guia con integracion React` | Jordan Guzmán |

### Frontend (`Boost_Level_Frontend`)

| Fecha/hora local | Commit | Mensaje | Autor |
|---|---|---|---|
| 2026-11-22 20:05:54 -03:00 | `a86a6d7` | `chore: inicializa repositorio del frontend EP2` | Jordan Guzmán |
| 2026-11-22 20:12:19 -03:00 | `98df8ab` | `feat: conecta catalogo sesion y checkout con la API` | Jordan Guzmán |
| 2026-11-22 20:17:46 -03:00 | `ec33310` | `feat: conecta panel CRUD y permisos de vendedor` | Jordan Guzmán |

Todos los commits son locales. No se añadió remoto ni se hizo push. El `.gitignore` del backend excluye toda la carpeta de contexto; los `.gitignore` de frontend/backend excluyen `.env` real, `target`, `node_modules` y `dist`. Los únicos archivos de entorno incorporados son `.env.example` con placeholders.

## 2026-11-22 20:27:39 -03:00 — Desactiva el catálogo demo en ejecución API

- **Fecha y hora real de finalización:** 2026-11-22 20:27:39 -03:00, timestamp del commit local `a7c95b7`.
- **Funcionalidad implementada:** el proveedor prepara el repositorio React en modo API antes del primer render y limpia catálogo, categorías, usuarios y pedidos de demostración del estado local; evita mostrar registros EP2 mientras se cargan datos del backend. El carrito sigue siendo local.
- **Archivos creados o modificados:** frontend `Contexto-Boost-Level-EP3/01_Frontend_EP2/Boost_Level_Frontend/src/contexto/TiendaProvider.jsx` y `src/repositories/tienda.repository.js`.
- **Resultado de las pruebas:** `npm run test:ejecutar`: 5 archivos y 33 pruebas aprobadas. `npm run build`: Vite 8.3.5 finalizado correctamente.
- **Commit local:** `a7c95b7` — `fix: desactiva datos demo en modo API` — 2026-11-22 20:27:39 -03:00.
- **Mensaje sugerido para el commit:** `fix: desactiva datos demo en modo API`.
- **Integrante responsable:** Jordan Guzmán, identidad Git configurada y confirmada por el usuario.

## 2026-11-22 20:27:43 -03:00 — Preparación de ejecución integrada local

- **Fecha y hora real de finalización:** 2026-11-22 20:27:43 -03:00, timestamp del commit local `8d3f007`.
- **Funcionalidad implementada:** se permitió explícitamente en CORS el origen `127.0.0.1:5173`, que utiliza Vite, además de `localhost`; se verificó el preflight de ambos orígenes y rechazo de orígenes ajenos. Se documentaron las variables locales, la URL Axios, el modo API sin datos demo, comandos PowerShell contra el Session Pooler de Supabase y pruebas manuales seguras. Flyway y el provisionador ADMIN permanecen apagados para este arranque. No se conectó ni modificó Supabase.
- **Archivos creados o modificados:** `.env.example`; `src/main/resources/application.properties`; `src/test/java/cl/boostlevel/backend/controller/CompraIntegrationTest.java`; `docs/INTEGRACION_FRONTEND.md`; `material de estudio privado excluido de la entrega`.
- **Resultado de las pruebas:** con Java 21.0.11, `mvnw clean test` terminó `BUILD SUCCESS`, 36 pruebas, 0 fallos, 0 errores, usando H2. La compilación detectó un matcher faltante en la aserción nueva; se corrigió y la suite completa pasó. Frontend: Vitest 33/33 y Vite build correcto. No se ejecutaron pruebas manuales contra Supabase.
- **Commit local:** `8d3f007` — `chore: prepara ejecucion local React y Supabase` — 2026-11-22 20:27:43 -03:00.
- **Mensaje sugerido para el commit:** `chore: prepara ejecucion local React y Supabase`.
- **Integrante responsable:** Jordan Guzmán, identidad Git configurada y confirmada por el usuario.

La verificación final confirmó que ambos repositorios siguen separados, no tienen remoto Git configurado y no contienen `.env` real, `target`, `node_modules` ni `dist` versionados. `target` existe localmente como artefacto ignorado de Maven. No se hizo push ni despliegue.

## 2026-11-22 20:28:32 -03:00 — Corrección de puerto del Session Pooler

- **Fecha y hora real de finalización:** 2026-11-22 20:28:32 -03:00, timestamp del commit local `bbac9dd`.
- **Funcionalidad implementada:** se contrastó la cadena JDBC de la guía con documentación oficial actual de Supabase y se corrigió el Session Pooler compartido a puerto `5432`; el puerto `6543` es Transaction Pooler. Se conserva la conexión TLS mediante `sslmode=require`.
- **Archivos creados o modificados:** `docs/INTEGRACION_FRONTEND.md`.
- **Resultado de las pruebas:** cambio documental; `git diff --check` pasó. La compilación y pruebas automatizadas no se repitieron porque no hubo cambio de código.
- **Commit local:** `bbac9dd` — `docs: corrige puerto del session pooler Supabase` — 2026-11-22 20:28:32 -03:00.
- **Mensaje sugerido para el commit:** `docs: corrige puerto del session pooler Supabase`.
- **Integrante responsable:** Jordan Guzmán, identidad Git configurada y confirmada por el usuario.

## 2026-11-22 23:55:00 -03:00 — Registro de pruebas manuales de integración

- **Fecha y hora real de finalización:** 2026-11-22 23:55:00 -03:00, timestamp del commit local `cc068c8`.
- **Funcionalidad implementada:** se registraron los resultados manuales de integración informados por el equipo para catálogo, CORS, compra aprobada/rechazada, boleta, idempotencia, stock, consultas de ventas/historial, refresh token y logout. Se documentaron Access Token, Refresh Token, rotación, revocación de sesión e idempotencia con base en la implementación. Los resultados manuales se atribuyen al equipo en conjunto porque no se confirmó qué integrante ejecutó cada prueba; no se guardaron tokens ni capturas.
- **Archivos creados o modificados:** `docs/INTEGRACION_FRONTEND.md`; `material de estudio privado excluido de la entrega`; `Contexto-Boost-Level-EP3/BITACORA_COMMITS.md` (local, excluida del repositorio backend).
- **Resultado de las pruebas automatizadas ejecutadas en esta sesión:** backend con Java 21.0.11 y H2: 36 pruebas, 0 fallos, 0 errores, `BUILD SUCCESS`; frontend Vitest: 5 archivos y 33 pruebas aprobadas; `npm run build`: build Vite correcto. Las pruebas automatizadas no conectan con Supabase. La prueba manual en Supabase fue informada por el equipo, no repetida por Codex.
- **Commit local backend:** `cc068c8` — `docs: registra pruebas manuales de integracion EP3` — 2026-11-22 23:55:00 -03:00.
- **Mensaje sugerido para el commit:** `docs: registra pruebas manuales de integracion EP3`.
- **Integrante responsable:** Jordan Guzmán para el cambio documental, según identidad Git configurada y confirmada. Los integrantes que ejecutaron las pruebas manuales no fueron identificados.

El repositorio frontend fue revisado por separado y no tenía cambios pendientes; no se creó un commit vacío ni se duplicó el informe. Ambos repositorios permanecen en `main`, limpios y sin remotos configurados. No hubo push, cambios en Supabase ni despliegue.

## 2026-11-23 19:16:33 -03:00 — Integración local y separación de documentación privada

- **Fecha y hora real de finalización:** 2026-11-23 19:16:33 -03:00, hora local registrada durante la integración.
- **Funcionalidad implementada:** integración del backend y frontend bajo `backend/` y `frontend/`, con documentación de evaluación reunida en `docs/`. Se incorporó README general, arquitectura, contratos de API, procedimiento seguro del primer ADMIN, bitácora y autoría verificable. Las guías de estudio se excluyeron del árbol de entrega; no se borraron de sus ubicaciones originales. Las rutas antiguas que aparecen en las entradas anteriores de esta bitácora son referencias históricas al diseño de carpetas de los repositorios fuente.
- **Archivos creados o modificados:** `.gitignore`, `README.md`, `frontend/README.md`, `docs/README.md`, `docs/ARQUITECTURA.md`, `docs/INTEGRACION_FRONTEND.md`, `docs/PRIMER_ADMIN.md`, `docs/CONTRIBUCIONES.md`, `docs/BITACORA_COMMITS.md`; el material privado de estudio se quitó únicamente del árbol de trabajo integrado en esta etapa.
- **Resultado de verificación:** enlaces Markdown relativos revisados; `git diff --check` correcto. La suite backend ya ejecutada con Java 21.0.11 y H2 terminó `BUILD SUCCESS`, 36/36 pruebas. Frontend: Vitest 33/33, `npm run build` correcto y `npm ci` sin vulnerabilidades reportadas. No se conectó a Supabase durante esta integración.
- **Historial y publicación:** los 9 commits backend y 4 frontend permanecen alcanzables con sus hashes y metadatos originales. La guía privada sí aparece en cuatro commits del historial fuente backend, y un commit fuente frontend contiene una tabla histórica de cuentas de demostración. Se excluyeron del árbol actual, pero siguen en la historia preservada; por ello, publicar el historial requiere resolver esta exposición sin reescritura no autorizada.
- **Commit de integración:** `691fe55` — `docs: organiza documentacion tecnica de entrega EP3` — 2026-11-23 19:16:30 -03:00.
- **Mensaje sugerido para el commit de bitácora:** `docs: registra integración local y separación de guías`.
- **Integrante responsable:** Jordan Guzmán, según la identidad Git configurada y confirmada por el usuario. Los historiales fuente no verifican commits de Mario ni Luis.

## 2026-11-23 19:18:45 -03:00 — Verificación final de la integración local

- **Fecha y hora real de finalización:** 2026-11-23 19:18:45 -03:00.
- **Funcionalidad implementada:** repetición de las pruebas en el repositorio integrado, fijando explícitamente Java 21.0.11 para Maven. La ejecución automatizada utiliza H2; Vitest usa sus adaptadores de prueba y no contacta Supabase.
- **Archivos creados o modificados:** `docs/BITACORA_COMMITS.md`.
- **Resultado de las pruebas:** backend `mvnw.cmd clean test`: `BUILD SUCCESS`, 36 pruebas, 0 fallos, 0 errores. Frontend `npm run test:ejecutar`: 33 pruebas aprobadas en 5 archivos. `npm run build`: correcto.
- **Mensaje sugerido para el commit:** `docs: registra verificación final de integración`.
- **Integrante responsable:** Jordan Guzmán, identidad Git configurada por instrucción del usuario.

## 2026-11-23 19:35:10 -03:00 — Saneamiento del historial para publicación

- **Fecha y hora real de finalización:** 2026-11-23 19:35:10 -03:00.
- **Funcionalidad implementada:** se generó una copia aislada y se filtraron los commits alcanzables con `git-filter-repo`. Se retiró el archivo privado de todos los árboles históricos; se quitó la sección con cuentas de demostración del README fuente y se vació el dataset de cuentas demo con contraseñas fijas. Las pruebas del frontend usan ahora usuarios ficticios solo en sus fixtures y una clave generada en cada ejecución. Se mantuvieron las 13 contribuciones fuente, sus mensajes y sus metadatos de autoría y fecha.
- **Archivos modificados en el árbol final:** `frontend/src/data/usuarios.demo.js`, `frontend/src/App.test.jsx`, `frontend/src/test/factories.js`, `docs/CONTRIBUCIONES.md`, `docs/BITACORA_COMMITS.md`; además se sanearon los blobs de README, bitácora y guía privada en el historial. La tabla de correspondencia entre hashes fuente y publicables está en `docs/CONTRIBUCIONES.md`.
- **Resultado de pruebas:** JDK 21.0.11 y H2; backend `mvnw.cmd clean test`: `BUILD SUCCESS`, 36/36 pruebas. Frontend `npm ci`: 0 vulnerabilidades reportadas; Vitest: 33/33 pruebas; `npm run build`: correcto.
- **Resultado de auditoría:** 19 commits alcanzables antes de este registro; cero rutas de guías privadas, cero secciones de cuentas demo en README histórico y cero contraseñas en el dataset de cuentas demo. Los 13 commits fuente se compararon campo por campo; sus fechas y horas no cambiaron. No se publicó ni se configuró un remoto en esta copia.
- **Mensaje sugerido para el commit:** `docs: registra saneamiento del historial publicable`.
- **Integrante responsable:** Jordan Guzmán, identidad Git configurada por instrucción del usuario.

## 2026-11-23 23:08:22 -03:00 — Preparación local de despliegue en AWS EC2

- **Fecha y hora real de finalización:** 2026-11-23 23:08:22 -03:00.
- **Funcionalidad implementada:** se preparó `deploy/` para compilar y empaquetar el backend y frontend, instalar dependencias en Ubuntu o Amazon Linux, servir React con Nginx y proxy `/api/v1`, ejecutar Spring Boot en `127.0.0.1:8080` mediante systemd, actualizar releases con rollback y comprobar el servidor. Se documentaron HTTPS, secretos, restricciones de Learner Lab y publicación desde el equipo local por SCP, sin clonar el repositorio privado desde EC2.
- **Archivos creados:** `deploy/.gitignore`, `deploy/backend.env.example`, `deploy/install-dependencies.sh`, `deploy/nginx/boost-level.conf`, `deploy/systemd/boost-level.service`, `deploy/server/deploy-release.sh`, `deploy/check-server.sh`, `deploy/deploy.ps1`, `deploy/build.ps1`, `deploy/build.sh`, `deploy/README.md`.
- **Archivos modificados:** `docs/BITACORA_COMMITS.md`.
- **Resultado de las pruebas:** `deploy/build.ps1 -ReleaseId local-20261123-01` completó el paquete de producción. Backend: 36/36 pruebas; frontend: 33/33; compilación Vite exitosa; `npm ci` informó 0 vulnerabilidades. El entorno local dispone de JDK 24.0.2, no Java 21; Maven compiló con `--release 21` y ejecutó las pruebas con H2. Los scripts Bash pasaron `bash -n`. El bundle usa `/api/v1` y no contiene `localhost:8080`. El artefacto y su contenido fueron revisados para excluir `.env` real, guías privadas, `target` y `node_modules`.
- **Alcance verificado:** no se realizó despliegue en EC2 ni conexión o modificación de Supabase. No se hicieron commits ni push.
- **Mensaje sugerido para el commit:** `chore: prepara despliegue EC2 con Nginx y systemd`.
- **Integrante responsable:** no confirmado; no se atribuye esta preparación a Jordan, Mario ni Luis.

## 2026-11-24 18:48:01 -03:00 — Actualización de documentación y operación del despliegue EC2

- **Fecha y hora real de finalización:** 2026-11-24 18:48:01 -03:00.
- **Funcionalidad/documentación:** se registró la infraestructura productiva reportada por el equipo, operación del repo privado con Deploy Key read-only, paths de Nginx/systemd/entorno, TLS y Elastic IP, CORS, actualización con pruebas/rollback, renovación Certbot y revisión segura de lineages antiguos. Se documentó el estado real de Swagger: Spring Security permite UI/OpenAPI sin autenticación pero protege operaciones con JWT/roles; falta configurar y verificar su proxy en el Nginx productivo. Se preparó un snippet HTTPS para ello, sin aplicarlo en EC2.
- **Archivos modificados:** `README.md`; `frontend/README.md`; `docs/README.md`; `docs/ARQUITECTURA.md`; `docs/INTEGRACION_FRONTEND.md`; `docs/BITACORA_COMMITS.md`.
- **Archivos creados:** `docs/DEPLIEGUE_AWS.md`; `deploy/.gitignore`; `deploy/backend.env.example`; `deploy/install-ubuntu-26.sh`; `deploy/update-ec2.sh`; `deploy/check-ec2.sh`; `deploy/systemd/boost-level.service`; `deploy/nginx/boost-level-ep3.conf.example`; `deploy/nginx/swagger-proxy-snippet.conf`; `deploy/certbot/reload-nginx.sh`; `deploy/certbot/verify-renewal.sh`; `deploy/README.md`.
- **Ficha privada creada fuera de Git:** `%LOCALAPPDATA%\Boost-Level-EP3-privado\CUENTAS_PRUEBA.md`. En fixtures/README locales del antiguo frontend EP2 solo se verificaron `admin@duoc.cl` (ADMIN demo) y `usuario@gmail.com` (CLIENTE demo); no se confirmó que existan en la base AWS/Supabase. No se encontró VENDEDOR ni CLIENTE Duoc verificable. Las claves mock solo se referencian por ubicación local; no se incluyeron sus valores en esta ficha ni en documentación pública. No se encontró `.env` real local.
- **Pruebas locales:** backend `mvnw.cmd clean test`: `BUILD SUCCESS`, 36 pruebas, 0 fallos/errores, H2. El runtime local fue Java 24.0.2 (compilación `--release 21`), por lo que no se declara que estas pruebas locales corrieran en Java 21. Frontend Vitest: 33/33 en 5 archivos; `npm run build`: exitoso. Cinco scripts Bash pasaron `bash -n`; enlaces relativos de Markdown resuelven y `git diff --check` no reportó errores.
- **Certbot/IP:** el equipo informó vencimiento el 01/12/2026, `renew --dry-run` exitoso y ejecución manual del hook. Certbot no ejecuta deploy hooks en dry-run salvo con `--run-deploy-hooks`; el script de verificación ahora usa esa opción para probar el hook completo. Esta prueba compuesta no se ejecutó en AWS. No se inspeccionó EC2 ni se retiró certificado alguno.
- **Separación de evidencia:** los resultados de AWS/HTTPS/Certbot y las pruebas 33/33 de AWS son datos reportados por el equipo. No se accedió a EC2 ni Supabase. Se confirmó por consulta Git de solo lectura que `main` de `Boost-Level--EP3` está en `8a41cce81c0ebf0b3c76119d4cf7c40a554c69fe`; la copia de trabajo tiene los mismos 20 commits y ese HEAD. No se hicieron commits ni push.
- **Mensaje sugerido para commits futuros:** se proponen seis bloques y mensajes en el informe; no son commits realizados ni atribuciones históricas.
- **Integrante responsable:** no asignado todavía; cada integrante deberá ejecutar y confirmar su trabajo real.

## 2026-11-24 19:12:22 -03:00 — Carga segura de imágenes, reactivación y estados del panel

- **Fecha y hora real de finalización:** 2026-11-24 19:12:22 -03:00 (reloj del cliente en America/Santiago).
- **Funcionalidad:** se añadió un endpoint multipart autenticado que valida la firma binaria JPG/PNG/WEBP, limita fotos a 5 MB, crea objetos con nombre UUID en Supabase Storage y devuelve solo la URL pública. Se agregó Flyway V4 para conservar `img/...` y aceptar URLs públicas bajo `/productos/`; no se ejecutó. El frontend muestra selección y vista previa y maneja errores de carga. Se añadieron PATCH de estado reversible para productos, categorías y usuarios, sin borrar relaciones; no deja desactivar la propia cuenta ni al último ADMIN, y revoca sesiones al desactivar usuario. El dashboard diferencia carga, error de conexión y datos vacíos/cargados.
- **Permisos (corregidos en la revisión siguiente):** ADMIN mantiene las operaciones de catálogo/usuarios y es el único rol que puede cargar imágenes. VENDEDOR conserva lectura de productos y ventas; no carga imágenes, no crea ni modifica productos. No se desactivó Spring Security.
- **Archivos creados:** `backend/src/main/java/cl/boostlevel/backend/config/HttpClientConfig.java`; `backend/src/main/java/cl/boostlevel/backend/controller/ImagenProductoController.java`; `backend/src/main/java/cl/boostlevel/backend/dto/EstadoActivoRequest.java`; `backend/src/main/java/cl/boostlevel/backend/dto/producto/ImagenProductoResponse.java`; `backend/src/main/java/cl/boostlevel/backend/service/SupabaseStorageService.java`; `backend/src/main/resources/db/migration/V4__allow_supabase_product_images.sql`; pruebas `backend/src/test/java/cl/boostlevel/backend/controller/ImagenProductoSecurityTest.java`, `backend/src/test/java/cl/boostlevel/backend/service/SupabaseStorageServiceTest.java` y `frontend/src/api/boostlevel.imagen.test.js`, `frontend/src/paginas/admin/DashboardPage.test.jsx`.
- **Archivos modificados:** `README.md`; `backend/.env.example`; `backend/src/main/java/cl/boostlevel/backend/config/SeguridadConfig.java`; controladores `CategoriaController.java`, `ProductoController.java`, `UsuarioAdminController.java`; `ProductoRequest.java`; `ApiExceptionHandler.java`; modelos `Producto.java`, `Usuario.java`; `UsuarioRepository.java`; servicios `CategoriaService.java`, `ProductoService.java`, `UsuarioAdminService.java`; `backend/src/main/resources/application.properties`; pruebas `CatalogoCrudIntegrationTest.java`, `UsuarioAdminIntegrationTest.java`; `docs/ARQUITECTURA.md`, `docs/INTEGRACION_FRONTEND.md`, `docs/DEPLIEGUE_AWS.md`; `deploy/backend.env.example`, `deploy/nginx/boost-level-ep3.conf.example`, `deploy/update-ec2.sh`, `deploy/check-ec2.sh`, `deploy/README.md`; React: `frontend/src/App.test.jsx`, `frontend/src/api/boostlevel.api.js`, `frontend/src/componentes/administracion/BajaButton.jsx`, `frontend/src/contexto/TiendaProvider.jsx`, páginas `CategoriasAdminPage.jsx`, `DashboardPage.jsx`, `ProductoFormPage.jsx`, `ProductosPage.jsx`, `UsuariosPage.jsx`, servicios `api.tienda.service.js`, `tienda.service.js` y `utils/moneda.js`.
- **Pruebas automatizadas locales:** JDK `21.0.11`, perfil H2, `mvnw.cmd clean test`: `BUILD SUCCESS`, 44 pruebas, 0 fallos y 0 errores. Vitest: 7 archivos, 38 pruebas aprobadas. `npm run build` pasó y `npm run lint` pasó. Las pruebas de Storage usan un servidor HTTP simulado y no escriben en Supabase; las pruebas H2 tampoco alteran la base remota.
- **Compatibilidad de AWS preparada, no aplicada:** el ejemplo Nginx y la validación previa del actualizador requieren `client_max_body_size 6m;`; Spring acepta 5 MB por archivo y 6 MB por request. La guía documenta bucket público de lectura, MIME y tamaño, sin políticas de escritura desde el navegador; variables protegidas del backend y la aplicación controlada de V4 después de confirmar `flyway_schema_history`.
- **Alcance externo:** no se hicieron llamadas de escritura a AWS/Supabase, no se ejecutó la migración V4, no hubo commits ni push. El working tree sigue con cambios locales y el historial de `main` conserva 20 commits, HEAD `8a41cce81c0ebf0b3c76119d4cf7c40a554c69fe`.
- **Mensaje sugerido para el commit:** `feat: agrega carga segura de imágenes y reactivación de registros`.
- **Integrante responsable:** no confirmado; no se atribuye esta implementación a Jordan, Mario ni Luis. La futura asignación de commits debe hacerse al revisar y confirmar el trabajo real de cada integrante.

## 2026-11-24 19:30:18 -03:00 — Cuenta personal, permisos, pruebas y preparación de cierre

- **Fecha y hora real de finalización:** 2026-11-24 19:30:18 -03:00 (America/Santiago).
- **Funcionalidad:** se implementó GET/PUT /api/v1/auth/perfil, autenticado para todos los roles y limitado a los campos personales editables; el servidor deriva al usuario del JWT y no permite cambiar correo, RUN, rol ni estado. CLIENTE y VENDEDOR abren /mi-cuenta; el cliente ve perfil, historial y comprobante usando sus endpoints propios, y el vendedor solo su perfil. La ruta React del vendedor conserva lectura de catálogo/pedidos, pero bloquea creación/edición y rutas ADMIN. La carga multipart queda exclusiva de ADMIN en filtro HTTP y controlador. React normaliza el correo antes de mostrar el descuento Duoc; el backend calcula el 20% a partir del usuario y precios propios y no usa descuento/total arbitrarios enviados desde el cliente.
- **Pruebas locales ejecutadas:** backend mvnw.cmd clean test, Java 21.0.11, perfil H2: BUILD SUCCESS, 49 pruebas, 0 fallos/errores. Frontend npm run test:ejecutar: 9 archivos, 49 pruebas aprobadas; npm run lint y npm run build exitosos. La compilación y pruebas backend no tocaron Supabase. Las pruebas frontend no son una sesión contra AWS.
- **Pruebas AWS comunicadas por el equipo el 24/11/2026:** ADMIN login, F5, pedidos históricos y usuarios; producto MANDO 00075 creado, editado y desactivado lógicamente y oculto del catálogo; VENDEDOR login, lectura de catálogo/stock/pedidos/comprobantes y redirección al probar ruta ADMIN; CLIENTE login, carrito Catan, pago rechazado con stock 15, aprobado con stock 15 → 14, comprobante D1ECC63B por $29.990 y consulta HTTPS de stock con 200. Son resultados comunicados por el equipo, no repetidos en esta sesión. No se afirma que Mi cuenta/historial ya se haya comprobado en AWS: la nueva pantalla solo fue verificada localmente y debe probarse después del despliegue.
- **Archivos implementados/modificados en esta etapa:** backend: controller/PerfilPropioController.java, dto/usuario/PerfilPropioRequest.java, dto/usuario/PerfilPropioResponse.java, service/PerfilPropioService.java, config/SeguridadConfig.java, controller/ImagenProductoController.java y pruebas PerfilPropioIntegrationTest.java, CompraIntegrationTest.java, ImagenProductoSecurityTest.java. Frontend: App.jsx, App.test.jsx, componentes/layout/Layout.jsx, componentes/navegacion/RutaCuenta.jsx, componentes/navegacion/RutaAdmin.jsx, componentes/navegacion/RutaAdmin.test.jsx, paginas/MiCuentaPage.jsx, paginas/MiCuentaPage.test.jsx, api/boostlevel.api.js, services/api.tienda.service.js, services/tienda.service.js, domain/precios.js y domain/dominio.test.js. Documentación: ARQUITECTURA.md, INTEGRACION_FRONTEND.md, DEPLIEGUE_AWS.md y este archivo.
- **Documentación de despliegue:** se añadió un procedimiento paso a paso, aún no ejecutado, para crear el bucket público solo de lectura, revisar Flyway de solo lectura, asegurar variables de EC2, ajustar Nginx para 6 MB y Swagger HTTPS, aplicar exclusivamente V4 bajo precondiciones, actualizar desde GitHub, verificar y hacer rollback de aplicación/base de datos. Flyway sigue apagado; V4 no se ejecutó.
- **Historial/privacidad:** main conserva 20 commits y no se cambiaron sus metadatos; no hay remoto configurado en esta copia. No se crearon commits ni se hizo push. El escaneo local no encontró JWT, clave privada ni valores reales en las variables sensibles; no hay .env real, guías privadas ni artefactos target, dist o node_modules rastreados. El árbol tiene cambios locales pendientes.
- **Propuesta equilibrada de seis commits (no ejecutados; autorías sujetas a revisión y confirmación individual):** Jordan revisaría “feat: agrega perfil propio protegido y validado” (endpoint/DTO/servicio/test de perfil) y “test: verifica descuento Duoc calculado en servidor” (CompraIntegrationTest, domain/precios.js, dominio.test.js); Mario revisaría “feat: integra Mi cuenta e historial de compras” (rutas, página, Axios, servicios y pruebas React de cuenta) y “feat: mejora estados y mantenimiento administrativo” (bajas lógicas, páginas/dashboard y pruebas admin pendientes ya listadas en el árbol); Luis revisaría “fix: limita permisos de vendedor y carga de imágenes a ADMIN” (Security, upload/Storage, V4, rutas y pruebas de permisos) y “docs: documenta despliegue y verificaciones de cierre EP3” (deploy/, README y documentación técnica/bitácora). Los nombres indican revisores propuestos, no autoría verificada; cada persona debe confirmar qué cambios implementó antes de crear sus commits.
- **Mensaje sugerido para el primer commit de esta etapa:** feat: incorpora cuenta personal e historial seguro del cliente.
- **Integrante responsable:** no confirmado. La asignación de autores queda pendiente de que cada integrante revise y ratifique su contribución real.


## 2026-11-24 20:17:46 -03:00 — Normalización de RUN, reportes y cierre local de integración

- **Funcionalidad:** registro y alta administrativa aceptan RUN con puntos y guion opcionales; `RunValidador` normaliza a forma canónica antes de comprobar unicidad y persistir. Los errores indican en español el formato admitido. La validación es sintáctica; no valida identidad ni checksum del RUN. El frontend aplica las mismas reglas y detecta duplicados con formatos equivalentes.
- **Reportes:** `/admin/reportes` ahora presenta una vista diferente del resumen, con filtros inclusivos por fecha, gráfico diario sin dependencia adicional, ranking de productos, unidades, descuentos y ventas confirmadas del período. Se revisó el ERS y la planilla: no exigen CSV, por eso no se añadió exportación.
- **Infraestructura/documentación:** se corrigieron README y guías para marcar como ya realizadas por el equipo la creación/configuración del bucket, Nginx 6 MB, Swagger/OpenAPI HTTPS y el historial Flyway V0–V3. Solo se dejan pendientes las variables protegidas de Storage y V4. `update-ec2.sh` también valida Swagger UI y el documento OpenAPI antes de aceptar una release; ante fallo restituye los artefactos previos.
- **Pruebas AWS comunicadas por el equipo:** se anotaron las nueve comprobaciones de autorización de Swagger y la prueba funcional del descuento Duoc, compra, stock y stock crítico del 24/11/2026. No contienen JWT, contraseñas ni datos personales y no se presentan como pruebas ejecutadas desde esta sesión.
- **Archivos modificados/creados:** `backend/src/main/java/cl/boostlevel/backend/service/RunValidador.java`; `backend/src/main/java/cl/boostlevel/backend/dto/auth/RegistroRequest.java`; `backend/src/main/java/cl/boostlevel/backend/dto/usuario/UsuarioAdminCreateRequest.java`; `backend/src/main/java/cl/boostlevel/backend/service/AutenticacionService.java`; `backend/src/main/java/cl/boostlevel/backend/service/UsuarioAdminService.java`; `backend/src/main/resources/application.properties`; `backend/.env.example`; `backend/src/test/java/cl/boostlevel/backend/controller/AutenticacionSecurityIntegrationTest.java`; `backend/src/test/java/cl/boostlevel/backend/controller/UsuarioAdminIntegrationTest.java`; `frontend/src/domain/validaciones.js`; `frontend/src/domain/dominio.test.js`; `frontend/src/componentes/formularios/UsuarioForm.jsx`; `frontend/src/App.jsx`; `frontend/src/paginas/admin/ReportesPage.jsx`; `frontend/src/paginas/admin/ReportesPage.test.jsx`; `frontend/src/styles.css`; `deploy/backend.env.example`; `deploy/update-ec2.sh`; `deploy/README.md`; `README.md`; `docs/DEPLIEGUE_AWS.md`; `docs/INTEGRACION_FRONTEND.md`; `docs/BITACORA_COMMITS.md`.
- **Resultado de pruebas locales:** Java 21.0.11, Maven/H2 `52/52`, 0 fallos ni errores (`BUILD SUCCESS`); Vitest `53/53` en 10 archivos; lint sin advertencias; build Vite exitoso. El escaneo del árbol no encontró secretos, archivos `.env` reales, guías privadas ni artefactos generados rastreados. `bash -n` validó los cinco scripts shell; `git diff --check` no encontró errores de whitespace.
- **Historial:** se conservan los 20 commits existentes y el HEAD `8a41cce81c0ebf0b3c76119d4cf7c40a554c69fe`. No se crearon commits ni se configuró remoto; no hubo push ni operaciones en AWS/Supabase.
- **Mensaje sugerido:** `feat: normaliza RUN y agrega reportes de ventas por período`.
- **Integrante responsable:** no confirmado; cada integrante debe revisar y validar su contribución antes de atribuir autoría o crear commits.

## 2026-11-24 20:31:10 -03:00 — Corrección de avisos y carga del perfil después de F5

- **Funcionalidad:** los avisos globales de éxito se cierran después de 3 segundos y los errores después de 5. El temporizador anterior se limpia al reemplazar o desmontar el aviso; cambiar la ruta y usar X también lo cierra. Los errores de campo siguen en sus componentes y no pasan por este cierre automático.
- **Perfil:** `/admin/perfil` reutiliza `MiCuentaPage` y `GET/PUT /api/v1/auth/perfil`. En modo API los campos no usan como fuente final la copia de usuario restaurada en el navegador: el formulario espera el GET del perfil autenticado. Una carga fallida muestra el error y no permite guardar campos vacíos. CLIENTE, VENDEDOR y ADMIN cubiertos con pruebas del frontend y del backend. En el modo demo se eliminó una llamada a un callback API inexistente que impedía guardar el perfil local.
- **AWS reportado por el equipo el 24/11/2026:** se registró la lista y edición de las nueve categorías, creación/renombre/baja de “Teclados Gamerrr”, rechazo de baja de “Juegos de Mesa” con productos activos; gestión y baja del segundo vendedor, validación de dominios y rechazo de login inactivo. También se registró que la dirección ADMIN persistió en el detalle administrativo, aunque el formulario perdió campos tras F5. La pantalla nueva todavía requiere prueba manual después del despliegue; Reportes diferenciado también queda pendiente de verificación AWS. Los valores de prueba informados para el siguiente despliegue se documentan en `docs/INTEGRACION_FRONTEND.md`. No se accedió ni se escribió en AWS/Supabase.
- **Archivos modificados en este avance:** `frontend/src/componentes/layout/Layout.jsx`; prueba nueva `frontend/src/componentes/layout/Layout.test.jsx`; `frontend/src/paginas/MiCuentaPage.jsx`; prueba `frontend/src/paginas/MiCuentaPage.test.jsx`; `frontend/src/App.jsx`; `frontend/src/App.test.jsx`; `frontend/src/services/tienda.service.js`; eliminación de la implementación duplicada `frontend/src/paginas/admin/PerfilPage.jsx`; `backend/src/test/java/cl/boostlevel/backend/controller/PerfilPropioIntegrationTest.java`; `docs/INTEGRACION_FRONTEND.md`; y esta bitácora.
- **Resultado final de pruebas:** Java `21.0.11`, perfil H2, `backend\\mvnw.cmd clean test`: `BUILD SUCCESS`, 53 pruebas, 0 fallos/errores. Frontend `npm run test:ejecutar`: 11 archivos, 60 pruebas aprobadas; `npm run lint` y `npm run build` exitosos. Los scripts Bash de `deploy/` pasaron `bash -n`. La primera pasada detectó fixtures de prueba persistentes y una expectativa síncrona antigua; se aislaron los datos del test ADMIN mediante transacción y se actualizaron las pruebas. La segunda ejecución completa quedó aprobada.
- **Revisión Git/privacidad:** rama `main`, HEAD `8a41cce81c0ebf0b3c76119d4cf7c40a554c69fe`, 20 commits originales alcanzables. Los cambios siguen sin commit; esta copia no tiene remoto configurado. El chequeo Git reportó solo avisos de conversión LF/CRLF, sin errores de whitespace. Los resultados del escaneo no encontraron guías privadas, `.env` real ni artefactos generados rastreados; las únicas coincidencias del patrón de secretos fueron las plantillas `.env.example` con placeholders.
- **Propuesta revisada de seis commits (no ejecutados):** (1) `fix: normaliza RUN antes de validar registros` — DTO/validador, persistencia, mensajes y pruebas RUN; (2) `feat: completa administración y baja lógica del catálogo` — API, permisos y pantallas administrativas; (3) `feat: agrega carga segura de imágenes de producto` — Storage, endpoint, V4 sin ejecutar y pruebas; (4) `fix: recupera perfiles y limpia avisos de navegación` — endpoint/perfil UI y notificaciones con pruebas; (5) `feat: diferencia reportes por período de ventas` — Reportes, gráfico, filtros y pruebas; (6) `docs: actualiza operación y despliegue de Boost Level` — README, `docs/` y `deploy/`. Cada bloque se validará en secuencia sobre el anterior. Hay archivos con cambios de más de un bloque (`App.jsx`, `App.test.jsx`, `boostlevel.api.js`, `api.tienda.service.js`, `tienda.service.js`, `application.properties`, `styles.css`); se requieren hunks parciales (`git add -p`) y revisar `git diff --cached` antes de cada commit para no mezclar contenido. El orden 1→2→3→4→5→6 conserva dependencias. No se asignan autores ni se afirman pruebas por commit hasta que cada integrante confirme sus contribuciones.
- **Mensaje sugerido para el primer commit:** `fix: normaliza RUN antes de validar registros`.
- **Integrante responsable:** no confirmado. No se hicieron commits ni push y no se modificaron AWS, Supabase ni sus datos.

## 2026-11-24 22:11:56 -03:00 - Seis commits locales de cierre y pruebas finales

- Fecha y hora real de registro: 2026-11-24 22:11:56 -03:00 (America/Santiago).
- Base preservada: main y origin/main coincidían en 8a41cce81c0ebf0b3c76119d4cf7c40a554c69fe antes de los nuevos commits. Los 20 commits base continúan intactos y alcanzables; no se hizo push ni se contactó AWS o Supabase.
- Autoría: los seis commits usan la identidad Git autorizada y configurada de Jordan Guzmán (jordan guzman, jordanguzman09@hotmail.com). No se atribuye autoría a Mario ni Luis, ni se agregan coautores, porque no se confirmó quién desarrolló cada bloque.

### Bloque 1 — 4693408a7311bab5035ec02a80c4115d931e3853 — fix: normaliza RUN y aplica reglas Duoc
- Finalización: 2026-11-24 22:07:53 -03:00.
- Contenido: RUN normalizado y validado con mensajes en español; prevención de duplicados con formatos equivalentes; ajuste visual del descuento Duoc por dominio, manteniendo el cálculo definitivo en backend. El formato RUN no comprueba identidad.
- Archivos: backend RegistroRequest, AutenticacionService y RunValidador; pruebas AutenticacionSecurityIntegrationTest y CompraIntegrationTest; frontend UsuarioForm, domain/validaciones.js, domain/precios.js y domain/dominio.test.js.

### Bloque 2 — 5d1ff23051b97f09d069778178b4c6049bc6ce9e — feat: completa administracion y bajas logicas
- Finalización: 2026-11-24 22:08:16 -03:00.
- Contenido: cambio reversible de estado de productos, categorías y usuarios, restricciones de negocio, protección del último ADMIN y servicios de catálogo. Se incluyeron adaptadores API usados por bloques dependientes posteriores.
- Archivos: controladores CategoriaController, ProductoController y UsuarioAdminController; EstadoActivoRequest, UsuarioAdminCreateRequest, modelos Producto/Usuario, UsuarioRepository, servicios CategoriaService/ProductoService/UsuarioAdminService, pruebas CatalogoCrudIntegrationTest y UsuarioAdminIntegrationTest; frontend boostlevel.api.js, api.tienda.service.js, tienda.service.js, BajaButton, RutaAdmin y páginas administrativas de categorías/productos/usuarios.

### Bloque 3 — f8c8db08cd4eadf1a6253e44fb95722a827bb917 — feat: agrega carga segura de imagenes
- Finalización: 2026-11-24 22:08:28 -03:00.
- Contenido: endpoint y servicio de imágenes, autorización ADMIN, validación y límites multipart, configuración de Storage, pruebas y migración V4. V4 no fue aplicada.
- Archivos: backend .env.example; HttpClientConfig, SeguridadConfig, ImagenProductoController, ImagenProductoResponse, ProductoRequest, ApiExceptionHandler, SupabaseStorageService, application.properties, V4__allow_supabase_product_images.sql, ImagenProductoSecurityTest y SupabaseStorageServiceTest; frontend boostlevel.imagen.test.js, ProductoFormPage y utils/moneda.js.
- Alcance: pruebas automatizadas aprobadas; la carga funcional en AWS continúa pendiente de validación.

### Bloque 4 — 5502f01af2485946e3d2fdcafd1a047ba07a6737 — fix: recupera perfiles y limpia avisos
- Finalización: 2026-11-24 22:08:42 -03:00.
- Contenido: perfil propio e historial/boletas propias, recuperación del perfil tras carga de sesión, rutas protegidas y notificaciones con autocierre, limpieza al navegar y cancelación de temporizadores.
- Archivos: backend PerfilPropioController, PerfilPropioRequest/Response, PerfilPropioService y PerfilPropioIntegrationTest; frontend Layout y su test, RutaAdmin.test, RutaCuenta, TiendaProvider, MiCuentaPage y su test; se eliminó la página duplicada PerfilPage.

### Bloque 5 — 9e04af202cc4fb406e80edb8dca35a230ab4f4ba — feat: diferencia reportes por periodo de ventas
- Finalización: 2026-11-24 22:08:50 -03:00.
- Contenido: página Reportes separada del Resumen, filtros por fecha, ventas diarias, productos/unidades vendidos, descuentos y total; pruebas y rutas. No se agregó CSV porque el ERS y la planilla no lo requieren.
- Archivos: frontend App.jsx y App.test.jsx, DashboardPage y test, ReportesPage y test, styles.css.
- Alcance: Vitest aprobó; la visualización nueva aún debe comprobarse manualmente en AWS tras su publicación.

### Bloque 6 — documentación y operación
- Finalización del commit documental: 2026-11-24 22:22:15 -03:00.
- Contenido: README y documentación de arquitectura, API, operación y scripts; se añadieron los resultados comunicados por el equipo el 24/11/2026 tras reiniciar EC2: Elastic IP persistió, Nginx y Spring Boot iniciaron automáticamente, API HTTPS respondió, Catan conservó stock 13 y umbral 15. El equipo reporta las tres variables de Storage configuradas; carga funcional pendiente. Son datos comunicados por el equipo, no comprobaciones ejecutadas desde esta sesión.
- Archivos: README.md, docs/ARQUITECTURA.md, docs/BITACORA_COMMITS.md, docs/INTEGRACION_FRONTEND.md, docs/README.md, docs/DEPLIEGUE_AWS.md, frontend/README.md y deploy/ (sin deploy/out/).
- Mensaje: docs: actualiza operación y despliegue de Boost Level.
- Responsable de los commits locales: Jordan Guzmán, según la identidad Git configurada y autorización recibida. No se afirma contribución individual de otro integrante.

### Pruebas finales locales
- Ejecutadas inicialmente el 2026-11-24 y completadas a las 22:10:19 -03:00; repetidas después de crear los seis commits y completadas a las 22:13:19 -03:00. Backend con Java 21.0.11, Maven y H2: BUILD SUCCESS, 53 pruebas, 0 fallos, 0 errores, 0 omitidas. Frontend: Vitest 60/60 en 11 archivos, lint exitoso y build de producción exitoso.
- Los artefactos de deploy/out, backend/target, frontend/dist y node_modules no se añadieron. La copia no contiene guías privadas ni archivos de entorno reales. No se hizo push ni se modificaron AWS, Supabase o datos.


## 2026-11-24 22:22:07 -03:00 - Registro de responsabilidades para revisión y defensa

- **Registro solicitado por el equipo:** Jordan revisará RUN, reglas Duoc e imágenes; Mario, administración/bajas lógicas y reportes; Luis, perfiles/notificaciones y documentación/despliegue.
- **Tratamiento de autoría:** se registra como distribución para revisión y defensa, no como prueba de quién escribió el código. Los autores y committers de los seis commits nuevos no se cambian sin la confirmación individual indicada por el equipo.
- **Archivos modificados:** `docs/CONTRIBUCIONES.md` y `docs/BITACORA_COMMITS.md`.
- **Pruebas:** documentación solamente; las pruebas finales registradas arriba siguen aplicando porque no se modificó código.
- **Mensaje del commit documental:** `docs: registra responsabilidades para revision EP3` (se integra al commit documental local más reciente para conservar los seis bloques).

## 2026-11-24 23:11:36 -03:00 - Diagnóstico de autenticación de Supabase Storage

- **Hallazgo MCP de solo lectura:** existe el bucket `boost-level-productos`, público para lectura, con límite de 5 MB y MIME JPEG/PNG/WEBP. Los logs de Storage registran solicitudes de inspección y carga con `AccessDenied`, `Invalid Compact JWS` y estado HTTP 400 (error interno 403). Los metadatos de Edge marcan las credenciales de esas solicitudes como no interpretables como JWT; no se leyó ni se mostró ningún valor secreto.
- **Corrección local pendiente de revisión:** `SupabaseStorageService` envía claves `sb_secret_` solo en `apikey`; para `service_role` legacy JWT mantiene `apikey` y `Authorization: Bearer`. `application.properties` prefiere `SUPABASE_SECRET_KEY` y conserva `SUPABASE_SERVICE_ROLE_KEY` como compatibilidad. Se añadieron pruebas de ambos encabezados y de formato inválido.
- **Archivos modificados:** `backend/src/main/java/cl/boostlevel/backend/service/SupabaseStorageService.java`, `backend/src/main/resources/application.properties`, `backend/src/test/java/cl/boostlevel/backend/service/SupabaseStorageServiceTest.java`, `backend/.env.example`, `deploy/backend.env.example` y esta bitácora.
- **Pruebas:** suite backend Maven completa: BUILD SUCCESS, 55/55 pruebas aprobadas con H2. Este entorno ejecutó Java 24.0.2 con compilación `--release 21`; no se encontró un JDK 21 instalado aquí. Las pruebas específicas de Storage y autorización ADMIN fueron 9/9.
- **Restricciones:** no se modificaron Supabase, Storage, base de datos, RLS, migraciones ni AWS. No se creó commit ni se hizo push. La carga real tras aplicar la corrección en EC2 queda pendiente.
- **Mensaje sugerido:** `fix: admite clave secreta moderna de Supabase Storage`.
- **Responsable:** no confirmado; no atribuido.

## 2026-11-25 00:00:00 -03:00 - Corrección local del historial tras restaurar sesión

- **Hallazgo:** en modo API había dos cargas iniciales concurrentes: una pública sin usuario desde `TiendaProvider` y otra con la sesión restaurada desde `SessionProvider`. La respuesta tardía podía reemplazar el estado del CLIENTE con una lista vacía. La pantalla también confundía error o estado aún no cargado con lista vacía.
- **Cambios:** centralizar la carga inicial con la sesión restaurada; descartar respuestas obsoletas mediante secuencia de petición; mostrar `Cargando historial...`, error diferenciado y vacío solo tras una respuesta exitosa vacía.
- **Archivos:** `frontend/src/contexto/SessionProvider.jsx`, `frontend/src/contexto/TiendaProvider.jsx`, `frontend/src/contexto/TiendaProvider.test.jsx`, `frontend/src/paginas/MiCuentaPage.jsx`, `frontend/src/paginas/MiCuentaPage.test.jsx` y esta bitácora.
- **Pruebas:** Vitest 65/65; lint exitoso; build de producción exitoso. Las pruebas incluyen una carga pública antigua que termina después de la carga CLIENTE y restauración de sesión bajo StrictMode.
- **Restricciones:** no se modificaron backend, PostgreSQL, Storage, Flyway ni AWS. Sin commit ni push; pendiente de revisión del usuario.
- **Mensaje sugerido:** `fix: evita perder el historial al restaurar la sesión`.
- **Responsable:** no confirmado; no atribuido.

## 2026-11-24 23:15:53 -03:00 - Cierre local de corrección de Storage y scripts EC2

- **Contenido:** documentación actualizada para `SUPABASE_SECRET_KEY` (clave moderna, solo `apikey`) y `SUPABASE_SERVICE_ROLE_KEY` (JWT legacy); `update-ec2.sh` ejecuta `bash ./mvnw` y evita tuberías con `grep` bajo `pipefail`. Se aplicó el mismo arreglo de tuberías al health check `check-ec2.sh`.
- **Archivos:** `backend/src/main/java/cl/boostlevel/backend/service/SupabaseStorageService.java`, `backend/src/main/resources/application.properties`, `backend/src/test/java/cl/boostlevel/backend/service/SupabaseStorageServiceTest.java`, `backend/.env.example`, `deploy/backend.env.example`, `deploy/update-ec2.sh`, `deploy/check-ec2.sh`, `deploy/README.md`, `docs/DEPLIEGUE_AWS.md`, `docs/INTEGRACION_FRONTEND.md` y `docs/BITACORA_COMMITS.md`.
- **Verificación:** Maven `test`: BUILD SUCCESS, 55 pruebas, 0 fallos/errores/omitidas. `bash -n deploy/update-ec2.sh deploy/check-ec2.sh` y `git diff --check`: éxito. Las pruebas locales corrieron con Java 24.0.2 y compilación `--release 21`; Java 21 no está instalado en este entorno.
- **Seguridad y alcance:** revisión del diff sin credenciales reales; las cadenas de credenciales son fixtures sintéticos de pruebas/placeholders. No se tocaron V1–V4, datos, Supabase, AWS ni funcionalidades ajenas a Storage/operación. Sin commit ni push.
- **Mensaje sugerido:** `fix: corrige autenticacion de Storage y scripts EC2`.
- **Responsable:** no confirmado; no atribuido.

