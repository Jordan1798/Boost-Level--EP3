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
