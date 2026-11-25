# Guía de integración del frontend EP2

Esta guía describe los contratos que expone actualmente el backend Boost Level para conectar el frontend React. La base de las rutas es `/api/v1`; los importes de compra se calculan en el backend. No se reciben datos de tarjetas.

## Configuración de Axios

En el frontend configura `VITE_API_BASE_URL` con la URL pública del backend, por ejemplo `https://api.example.com`. En desarrollo puede apuntar a `http://localhost:8080/api/v1`. La URL completa de una llamada agrega el path documentado aquí.

Envía JSON con `Content-Type: application/json`. En rutas protegidas usa `Authorization: Bearer <accessToken>`. El servidor permite los orígenes listados en `CORS_ALLOWED_ORIGINS`; configura el origen exacto del frontend, sin comodines y separado por comas.

Ante `401`, si conservas el refresh token puedes llamar una vez a `/auth/refresh`; guarda el nuevo par recibido y repite la operación original. Si falla, limpia la sesión y lleva al usuario al login. Ante `403`, conserva la sesión y muestra que el rol no permite la operación. Un `409` de compra requiere actualizar el resumen antes de confirmar otra vez. `402` indica rechazo del pago simulado.

## Roles

| Rol | Acceso |
|---|---|
| Invitado | Catálogo público, registro/login y `POST /compras`. No puede consultar historial. |
| CLIENTE | Acceso de invitado, cambio de su contraseña, compra autenticada y lectura exclusiva de sus boletas. |
| VENDEDOR | Lectura de productos/stock, pedidos y comprobantes, además de su perfil propio. No gestiona usuarios/categorías, no modifica catálogo, no escribe en Storage ni compra como cliente. |
| ADMIN | Administración de productos, categorías y usuarios y lectura de ventas confirmadas. Una sesión ADMIN no puede realizar compras; checkout queda disponible para invitado o CLIENTE. |

## Contratos de endpoints

`—` significa que el endpoint no recibe body. Las rutas de lectura pública no requieren token. Los códigos de error se serializan con el formato `ApiError` descrito más abajo.

### Autenticación

| Método y ruta | Acceso | Body | Respuesta y errores |
|---|---|---|---|
| `POST /auth/registro` | Público | `RegistroRequest` | `201 AuthResponse`; `400` validación/dominio/edad/contraseña; `409` correo o RUN duplicado. Siempre crea CLIENTE. RUN acepta puntos y guion opcionales, valida formato, se normaliza antes de guardar y se compara por su forma canónica. No verifica identidad ni el dígito verificador. |
| `POST /auth/login` | Público | `LoginRequest` | `200 AuthResponse`; `400` formato; `401` credenciales incorrectas. |
| `POST /auth/refresh` | Público | `RefreshRequest` | `200 AuthResponse`; `400` body inválido; `401` refresh inválido, usado, expirado o revocado. Cada refresh se consume una sola vez. |
| `POST /auth/logout` | Autenticado, cualquier rol | — | `200 {"mensaje":"Sesión cerrada correctamente."}`; `401` token ausente, inválido, expirado o revocado. Revoca toda la sesión. |
| `PATCH /auth/password` | Autenticado, cualquier rol | `CambioPasswordRequest` | `204`; `400` contraseña actual incorrecta, nueva inválida o confirmación distinta; `401` sesión inválida. Revoca todas las sesiones del usuario, incluida la actual. |
| `GET /auth/perfil` | Autenticado, cualquier rol | — | `200 PerfilPropioResponse`; `401` sesión inválida. La identidad viene del JWT. |
| `PUT /auth/perfil` | Autenticado, cualquier rol | `PerfilPropioRequest` | `200 PerfilPropioResponse`; `400` datos personales inválidos; `401` sesión inválida. Solo permite nombre, apellidos y datos de dirección; correo, RUN, rol y estado quedan protegidos. |

`RegistroRequest`: `run`, `nombre`, `apellidos`, `correo`, `fechaNacimiento` (`YYYY-MM-DD`), `region`, `comuna`, `direccion`, `password`, `confirmarPassword`. Correo permitido: `duoc.cl`, `profesor.duoc.cl` o `gmail.com`; requiere mayoría de edad. Contraseña de mínimo 12 caracteres y máximo 72 bytes para BCrypt.

`LoginRequest`: `correo`, `password`. `RefreshRequest`: `refreshToken`. `CambioPasswordRequest`: `passwordActual`, `nuevaPassword`, `confirmarPassword`.

`AuthResponse`: `accessToken`, `tokenType` (`Bearer`), `refreshToken`, `accessTokenExpiresAt`, `id`, `correo`, `nombre`, `rol`.

`PerfilPropioRequest`: `nombre`, `apellidos`, `region`, `comuna`, `direccion`. `PerfilPropioResponse` entrega `id`, `run`, esos datos personales, `correo`, `fechaNacimiento`, `rol` y `activo`; nunca devuelve contraseña ni hash.

### Catálogo público

| Método y ruta | Acceso | Body/params | Respuesta y errores |
|---|---|---|---|
| `GET /categorias` | Público | — | `200 CategoriaResponse[]` (activas). |
| `GET /categorias/{id}` | Público | ID de categoría | `200 CategoriaResponse`; `404` no encontrada/inactiva. |
| `GET /productos` | Público | Query opcional `categoriaId` | `200 ProductoResponse[]` (activos); `400` categoría inexistente/inactiva cuando se entrega filtro. |
| `GET /productos/{id}` | Público | ID/código de producto | `200 ProductoResponse`; `404` no encontrado/inactivo. |

`CategoriaResponse`: `id`, `nombre`, `activo`.

`ProductoResponse`: `id`, `codigo`, `nombre`, `descripcion`, `imagen`, `precio`, `precioOferta` (null si no hay oferta), `stock`, `umbralCritico`, `activo`, `categoriaId`, `categoriaNombre`. `precioOferta` no nulo es el precio vigente de oferta.

### Administración del catálogo

| Método y ruta | Acceso | Body/params | Respuesta y errores |
|---|---|---|---|
| `GET /admin/productos` | ADMIN, VENDEDOR | — | `200 ProductoResponse[]`, incluye inactivos; `401`, `403`. |
| `GET /admin/categorias` | ADMIN | — | `200 CategoriaResponse[]`, incluye inactivas; `401`, `403`. |
| `POST /productos` | ADMIN | `ProductoRequest` | `201 ProductoResponse`; `400` campos/reglas; `401`, `403`; `409` código duplicado. |
| `PUT /productos/{id}` | ADMIN | `ProductoRequest` completo | `200 ProductoResponse`; `400` datos o código inmutable; `401`, `403`; `404` producto; `400` categoría inactiva. |
| `DELETE /productos/{id}` | ADMIN | — | `204` baja lógica; `401`, `403`; `404` producto. |
| `PATCH /productos/{id}/estado` | ADMIN | `{"activo":true}` o `false` | `200 ProductoResponse`; `400`, `401`, `403`, `404`; `409` si se activa con categoría inactiva. Conserva relaciones y compras anteriores. |
| `POST /productos/imagenes` | Solo ADMIN | `multipart/form-data`, parte `archivo` | `200 {"url":"https://..."}`; `400` archivo/formato/tamaño; `401`, `403`; `413` solicitud multipart mayor a 6 MB; `502` Storage; `503` Storage no configurado. VENDEDOR no puede escribir en Storage ni cargar, reemplazar o asociar imágenes. |
| `POST /categorias` | ADMIN | `CategoriaRequest` | `201 CategoriaResponse`; `400` nombre inválido; `401`, `403`; `409` nombre duplicado. |
| `PUT /categorias/{id}` | ADMIN | `CategoriaRequest` | `200 CategoriaResponse`; `400` nombre inválido; `401`, `403`; `404` categoría; `409` nombre duplicado. |
| `DELETE /categorias/{id}` | ADMIN | — | `204` baja lógica; `401`, `403`; `404` categoría; `409` si tiene productos activos. |
| `PATCH /categorias/{id}/estado` | ADMIN | `{"activo":true}` o `false` | `200 CategoriaResponse`; `400`, `401`, `403`, `404`; `409` al desactivar mientras conserve productos activos. |

`ProductoRequest`: `codigo`, `nombre`, `descripcion`, `imagen` (ruta local `img/...` o URL pública generada bajo Supabase Storage), `precio` (entero CLP), `precioOferta` (entero CLP o null, debe ser menor al precio base), `stock`, `umbralCritico` (entero o null), `categoriaId`. El código del producto es inmutable al actualizar. `CategoriaRequest`: `nombre`.

La carga solo admite firmas binarias reales JPG/JPEG, PNG y WEBP, con máximo 5 MB. El nombre es aleatorio y único; la API no reemplaza objetos y no borra fotografías antiguas, incluso al sustituirlas en un producto, para no romper referencias históricas. La `service_role` key permanece en el servidor Spring; React recibe solamente la URL pública del bucket.

### Usuarios

Todas estas rutas requieren ADMIN. El rol solo puede asignarse desde las operaciones administrativas.

| Método y ruta | Body | Respuesta y errores |
|---|---|---|
| `GET /admin/usuarios` | — | `200 UsuarioAdminResponse[]`; `401`, `403`. |
| `GET /admin/usuarios/{id}` | — | `200 UsuarioAdminResponse`; `401`, `403`; `404` usuario. |
| `POST /admin/usuarios` | `UsuarioAdminCreateRequest` | `201 UsuarioAdminResponse`; `400` campos/reglas; `401`, `403`; `409` correo/RUN duplicado. |
| `PUT /admin/usuarios/{id}` | `UsuarioAdminUpdateRequest` | `200 UsuarioAdminResponse`; `400` campos; `401`, `403`; `404` usuario; `409` correo duplicado o último ADMIN. |
| `PATCH /admin/usuarios/{id}/password` | `RestablecerPasswordRequest` | `204`; `400` contraseña no cumple política; `401`, `403`; `404` usuario inactivo/inexistente. Revoca sus sesiones. |
| `DELETE /admin/usuarios/{id}` | — | `204` baja lógica y revocación; `401`, `403`; `404`; `409` si es el último ADMIN activo. |
| `PATCH /admin/usuarios/{id}/estado` | `{"activo":true}` o `false` | `200 UsuarioAdminResponse`; `400`, `401`, `403`, `404`; `409` al auto desactivarse o desactivar al último ADMIN. Desactivar revoca sesiones. |

`UsuarioAdminCreateRequest`: `run`, `nombre`, `apellidos`, `correo`, `fechaNacimiento`, `region`, `comuna`, `direccion`, `rol` (`ADMIN`, `VENDEDOR`, `CLIENTE`), `password`.

`UsuarioAdminUpdateRequest`: `nombre`, `apellidos`, `correo`, `fechaNacimiento`, `region`, `comuna`, `direccion`, `rol`. El RUN no cambia. `RestablecerPasswordRequest`: `nuevaPassword`.

`UsuarioAdminResponse`: `id`, `run`, `nombre`, `apellidos`, `correo`, `fechaNacimiento`, `region`, `comuna`, `direccion`, `rol`, `activo`. Nunca incluye contraseña ni hash.

### Compras y boletas

| Método y ruta | Acceso | Body/params | Respuesta y errores |
|---|---|---|---|
| `POST /compras` | Invitado o CLIENTE; si se envía JWT inválido responde `401` | `CompraRequest` | `201 VentaResponse` creada; `200` reintento idempotente; `400` body/contacto/entrega/líneas; `401` JWT inválido; `402` pago simulado rechazado; `403` rol distinto de CLIENTE; `409` stock/precio cambió o conflicto de `intentoId`. |
| `GET /compras/mias` | CLIENTE | — | `200 VentaResponse[]`; `401`, `403`. |
| `GET /compras/mias/{id}` | CLIENTE | UUID de boleta | `200 VentaResponse`; `401`, `403`; `404` si no existe o pertenece a otro usuario. |
| `GET /admin/ventas` | ADMIN, VENDEDOR | — | `200 VentaResponse[]` confirmadas; `401`, `403`. |
| `GET /admin/ventas/{id}` | ADMIN, VENDEDOR | UUID de boleta | `200 VentaResponse`; `401`, `403`; `404`. |

`CompraRequest`: `intentoId`, `items`, `contacto`, `entrega`, `resultadoSimulado` (`aceptado` o `rechazado`). `items` contiene de 1 a 50 líneas únicas con `productoId`, `cantidad` positiva y `precioUnitarioConfirmado`. Este último se usa solo para detectar cambios desde el resumen; el servidor no lo usa como precio de cobro. No envíes subtotal, descuento ni total: el servidor los calcula.

`contacto`: `nombre`, `apellidos`, `correo` (dominios permitidos: `duoc.cl`, `profesor.duoc.cl`, `gmail.com`). `entrega`: `modalidad` (`DOMICILIO` o `RETIRO`, acepta minúsculas), y para domicilio `regionId`, `comunaId`, `direccion`. En retiro los campos de dirección pueden omitirse. El costo de ambas modalidades es cero según EP2.

El descuento es 20% del subtotal a precio vigente solo para CLIENTE activo autenticado cuyo correo termina exactamente en `@duoc.cl`; se aplica también sobre precios de oferta y se redondea al peso. Invitados y otros dominios no reciben descuento. Aunque `profesor.duoc.cl` sea dominio admitido para registro/contacto, no recibe el descuento de CLIENTE `@duoc.cl`. React puede mostrar el cálculo como ayuda visual; el backend vuelve a calcularlo desde el usuario autenticado y el catálogo, e ignora cualquier `descuento` o `total` añadido al JSON.

### Mi cuenta e historial del CLIENTE

Después de iniciar sesión, el enlace con el nombre lleva a `/mi-cuenta` para CLIENTE y VENDEDOR. La vista propia del CLIENTE obtiene su perfil desde `GET /auth/perfil`, guarda campos autorizados con `PUT /auth/perfil`, carga el historial con `GET /compras/mias` y abre cada comprobante mediante `GET /compras/mias/{id}`. No se envía un ID de cliente: el backend determina la identidad por JWT y limita la consulta a boletas confirmadas de ese usuario; una boleta ajena responde 404. El VENDEDOR ve solamente su perfil y no la sección de compras propias. ADMIN conserva acceso directo a su panel y su pantalla de perfil administrativa.

Ejemplo de compra simulada:

```json
{
  "intentoId": "checkout-8d3409c4",
  "items": [{ "productoId": "AC001", "cantidad": 1, "precioUnitarioConfirmado": 29990 }],
  "contacto": { "nombre": "Alex", "apellidos": "Comprador", "correo": "alex@gmail.com" },
  "entrega": { "modalidad": "RETIRO" },
  "resultadoSimulado": "aceptado"
}
```

Reutiliza el mismo `intentoId` y body para reintentar una compra. Si ya se confirmó y coincide el payload/propietario, el backend devuelve la boleta existente y no descuenta stock de nuevo. El rechazo no genera boleta ni descuenta stock. La respuesta conserva nombres, códigos y precios históricos en `VentaResponse.detalles`.

`VentaResponse`: `id`, `intentoId`, `creadoEn`, `estado`, `clienteCorreo` (null para invitado), `contactoNombre`, `contactoApellidos`, `contactoCorreo`, `modalidadEntrega`, `regionEntrega`, `comunaEntrega`, `direccionEntrega`, `subtotal`, `descuento`, `costoEntrega`, `total`, `detalles`.

Cada detalle (`VentaDetalleResponse`) incluye `id`, `posicion`, `codigoProducto`, `nombreProducto`, `precioLista`, `precioUnitario`, `cantidad`, `subtotal`.

### Formato de errores

Las respuestas de error usan el mismo DTO:

```json
{
  "timestamp": "2026-11-22T17:00:00Z",
  "status": 409,
  "error": "Conflict",
  "message": "No hay stock suficiente para uno o más productos.",
  "path": "/api/v1/compras",
  "campos": { "AC001": "Stock disponible: 1." }
}
```

`campos` puede estar vacío. Para validaciones agrupa mensajes por nombre de campo. Códigos habituales: `400` solicitud inválida, `401` no autenticado/token inválido, `403` rol insuficiente, `404` recurso no encontrado, `409` conflicto, `402` pago simulado rechazado.

## Flujo JWT recomendado para React

1. Login o registro devuelve access token de 15 minutos y refresh token opaco (máximo 7 días). Usa el access token como `Authorization: Bearer ...`.
2. Al recibir `401` por expiración, llama `POST /auth/refresh` con `{ "refreshToken": "..." }`. El anterior queda invalidado; reemplaza ambos tokens con la respuesta antes de reintentar.
3. Si refresh falla, elimina los tokens del estado de sesión y muestra login. No reintentes automáticamente más de una vez la misma petición.
4. Logout llama `POST /auth/logout` con Bearer; cambiar contraseña también revoca todas las sesiones y obliga a entrar otra vez.
5. El backend guarda el refresh solo como hash SHA-256 y valida el rol vigente en servidor. No guardes el token en logs.

## Variables de entorno

`application.properties` consume estas variables. `.env.example` contiene únicamente valores de muestra; configura valores reales fuera del repositorio. En desarrollo CORS permite `http://localhost:5173` y `http://127.0.0.1:5173`, porque Vite anuncia por defecto la segunda dirección.

| Variable | Uso |
|---|---|
| `PORT` | Puerto HTTP; default `8080`, debe coincidir con el puerto destino del balanceador. |
| `DB_URL` | JDBC URL PostgreSQL, por ejemplo `jdbc:postgresql://<host>:5432/postgres?sslmode=require`. |
| `DB_USERNAME` | Usuario PostgreSQL. |
| `DB_PASSWORD` | Contraseña PostgreSQL; requerida, no se guarda en el código. |
| `JWT_SECRET` | Clave HS256 codificada en Base64, mínimo 32 bytes. Mantén el mismo valor entre réplicas/despliegues para conservar sesiones. |
| `CORS_ALLOWED_ORIGINS` | Orígenes web exactos separados por coma. Default de desarrollo: `http://localhost:5173,http://127.0.0.1:5173`. |
| `SUPABASE_URL` | URL HTTPS del proyecto, usada solo por el servicio backend de imágenes. |
| `SUPABASE_STORAGE_BUCKET` | Bucket Storage configurado en Supabase; propuesta `boost-level-productos`. |
| `SUPABASE_SECRET_KEY` | Clave moderna `sb_secret_` del servidor. Spring la envía solo en `apikey`; únicamente en el entorno protegido del backend, nunca en React ni en `VITE_*`. |
| `SUPABASE_SERVICE_ROLE_KEY` | Alternativa legacy: JWT `service_role`. Spring la envía en `apikey` y `Authorization: Bearer`; úsala solo si no se configura `SUPABASE_SECRET_KEY`. Nunca en React ni en `VITE_*`. |
| `SPRING_SERVLET_MULTIPART_MAX_FILE_SIZE` | Límite de una imagen, default `5MB`. |
| `SPRING_SERVLET_MULTIPART_MAX_REQUEST_SIZE` | Límite de petición multipart, default `6MB` para cabeceras; Nginx debe admitir al menos `6m`. |
| `FLYWAY_ENABLED` | Flyway permanece desactivado por defecto. Habilítalo solo para una ejecución de migración planificada y con el historial de esquema revisado. Hibernate usa `ddl-auto=none`. |
| `BOOSTLEVEL_BOOTSTRAP_ADMIN_ENABLED` | Default `false`. Solo para provisionar el primer ADMIN; desactívalo inmediatamente tras el arranque. |
| `BOOTSTRAP_ADMIN_RUN`, `BOOTSTRAP_ADMIN_NOMBRE`, `BOOTSTRAP_ADMIN_APELLIDOS`, `BOOTSTRAP_ADMIN_CORREO`, `BOOTSTRAP_ADMIN_FECHA_NACIMIENTO`, `BOOTSTRAP_ADMIN_REGION`, `BOOTSTRAP_ADMIN_COMUNA`, `BOOTSTRAP_ADMIN_DIRECCION`, `BOOTSTRAP_ADMIN_PASSWORD` | Requeridas únicamente durante el provisionamiento inicial activado. Gestiona la contraseña en el almacén de secretos y no la publiques. |

## Ejecución local integrada contra Supabase

Abre dos terminales PowerShell. En el backend, utiliza los datos de conexión **Session pooler** que muestra `Connect` en el panel del proyecto Supabase Boost-Level. Sustituye `<HOST_POOLER>` y `<PROJECT_REF>` localmente por el host y el identificador de proyecto; no los publiques. El formato del usuario pooler es `postgres.<PROJECT_REF>`. El proceso usa TLS con `sslmode=require`. Flyway y el provisionador del primer ADMIN quedan apagados para impedir migraciones o altas accidentales al iniciar la aplicación.

En la **Terminal 1 — backend**:

```powershell
$repoRoot = 'C:\ruta\Boost-Level-EP3'
Set-Location (Join-Path $repoRoot 'backend')
java -version
java -version
$env:PORT = '8080'
$env:DB_URL = 'jdbc:postgresql://<HOST_POOLER>:5432/postgres?sslmode=require'
$env:DB_USERNAME = 'postgres.<PROJECT_REF>'
$env:FLYWAY_ENABLED = 'false'
$env:BOOSTLEVEL_BOOTSTRAP_ADMIN_ENABLED = 'false'
$env:CORS_ALLOWED_ORIGINS = 'http://localhost:5173,http://127.0.0.1:5173'
$secure = Read-Host 'Contraseña de Supabase' -AsSecureString
$ptr = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($secure)
try { $env:DB_PASSWORD = [Runtime.InteropServices.Marshal]::PtrToStringBSTR($ptr) }
finally { [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($ptr) }
$secure = Read-Host 'JWT_SECRET Base64 (la clave estable del entorno local)' -AsSecureString
$ptr = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($secure)
try { $env:JWT_SECRET = [Runtime.InteropServices.Marshal]::PtrToStringBSTR($ptr) }
finally { [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($ptr) }
.\mvnw.cmd spring-boot:run
```

Usa el `JWT_SECRET` local estable que tengas provisionado para esta aplicación; debe ser una clave Base64 de al menos 32 bytes y mantenerse igual entre reinicios locales para renovar las sesiones creadas en este entorno. La contraseña se solicita sin mostrarla ni incluirla en el historial de comandos. No pegues valores secretos en esta guía ni en el chat.

En la **Terminal 2 — frontend**:

```powershell
$repoRoot = 'C:\ruta\Boost-Level-EP3'
Set-Location (Join-Path $repoRoot 'frontend')
node --version
npm ci
$env:VITE_API_BASE_URL = 'http://localhost:8080/api/v1'
npm run dev
```

Abre la URL que anuncie Vite, actualmente `http://127.0.0.1:5173`. `src/main.jsx` activa explícitamente `apiMode` para tienda y sesión; el repositorio limpia los datos de catálogo demo antes del primer render. `src/api/http.js` toma `VITE_API_BASE_URL` y el interceptor adjunta Bearer y renueva el access token. No existe fallback a la autenticación demo en el punto de entrada de la aplicación.

Comprueba el estado del backend en `http://localhost:8080/swagger-ui/index.html` y `http://localhost:8080/v3/api-docs`. La URL de Axios termina en `/api/v1`; los controladores agregan rutas como `/productos`, `/auth/login` y `/compras`. `CorsConfig` acepta solo los orígenes explícitos listados arriba, incluidos los dos hostnames locales; la prueba de integración ejecuta preflight para ambos y rechaza un origen externo. Las pruebas de CORS usan H2; no equivalen a una prueba de conexión del navegador contra Supabase.

## Lista de pruebas manuales desde React

Realiza estas comprobaciones con cuentas y productos de prueba autorizados. Catálogo, roles y lectura no deberían modificar el esquema. Para probar escritura/compras contra la base compartida, prepara productos y stock desechables: CRUD puede crear o dar de baja lógicamente filas y una compra aprobada descuenta stock. No pruebes con productos reales importantes. Las pruebas automatizadas no hicieron escrituras en Supabase y este procedimiento no ejecuta migraciones.

1. **Arranque y API**: confirma que Java informa versión 21, Spring Boot escucha en `8080`, Swagger abre, React carga en `127.0.0.1:5173` y la consola del navegador no muestra errores CORS. En Network, verifica `GET /api/v1/categorias` y `GET /api/v1/productos` con `200` y respuestas procedentes de la API.
2. **Catálogo y modo API**: recarga la página, busca/filtra categorías, abre detalle de producto y revisa ofertas y stock. Deben aparecer solo datos del backend, sin el catálogo de demostración EP2 si una llamada falla.
3. **Login/registro**: inicia sesión con cuentas de prueba ya existentes para cada rol. Verifica rechazo de contraseña incorrecta y validaciones de registro. No uses ni compartas contraseñas reales en capturas. Inspecciona `sessionStorage`: access token, refresh token y perfil mínimo; en `localStorage` no deben guardarse tokens.
4. **CLIENTE**: confirma acceso a perfil, carrito, checkout e historial propio. Comprueba que la UI impide entrar al panel administrativo y que una llamada protegida a recursos de otros usuarios responde `403` o `404` según la ruta.
5. **ADMIN**: en el panel, lista y administra productos, categorías y usuarios con registros de prueba. Prueba crear, editar y baja lógica (confirmando el estado inactivo); verifica errores de validación y duplicados. Confirma que no se exponen hashes ni campos de contraseña. No desactives el último ADMIN.
   Prueba también reactivar el registro. Debe cambiar a activo al responder el API; no debe borrarse historial, y una categoría con productos activos no debe desactivarse. Un producto ligado a categoría inactiva no se puede activar.
   En el formulario de producto, selecciona una imagen válida, revisa la vista previa y reemplaza una foto ya asociada. Verifica JPG, PNG y WEBP, archivo >5 MB, archivo de texto renombrado a `.png`, error de Storage y URL final. Las imágenes antiguas `img/...` deben continuar funcionando. Solo ADMIN puede cargar fotos.
6. **VENDEDOR**: verifica lectura de catálogo administrativo y ventas confirmadas. Las opciones de edición, categorías y administración de usuarios no deben estar disponibles; prueba también la ruta directa y espera `403` desde el backend.
7. **Compra exitosa**: compra un producto de prueba con stock suficiente. Revisa la boleta, detalle y precio histórico; confirma que el stock baja exactamente una vez y que aparece en historial del cliente o ventas administrativas. Repite la misma solicitud/idempotency key solo si el flujo de prueba permite reutilizarla y verifica que no duplica boleta ni descuento.
8. **Compra rechazada/sin stock**: simula pago rechazado y confirma que no se crea boleta ni cambia el stock. Intenta comprar más unidades que el stock y confirma conflicto sin stock negativo.
9. **Reglas comerciales**: prueba invitado y cliente autenticado; para el descuento Duoc usa solo cuenta `@duoc.cl` de prueba. Compara modalidad de retiro y domicilio. Valida que precio, total, descuentos y stock finales correspondan a lo calculado y respondido por backend.
10. **Sesión persistente**: recarga con sesión iniciada; debe restaurar el perfil. Deja vencer el access token o provoca una respuesta 401 controlada y confirma renovación única con refresh token. Cierra sesión, verifica que se revocó y se eliminaron tokens de `sessionStorage`; recargar debe llevar a estado anónimo. Si el refresh fue revocado o expiró, la app debe pedir iniciar sesión.

La lista anterior sirve para repetir las verificaciones. Los resultados de la sesión manual reportados por el equipo el 22/11/2026 se registran en la tabla siguiente; no incluyen capturas ni valores de tokens.

## Resultados de integración manual reportados por el equipo — 2026-11-22

Los resultados siguientes corresponden a las pruebas manuales de hoy comunicadas por el equipo; no son una segunda ejecución de mi parte. Se informó que React + Axios + Spring Boot consultó la base Supabase real. No se almacenaron JWT, refresh tokens, contraseñas ni capturas que pudieran contenerlos.

| Recorrido | Resultado comunicado |
|---|---|
| GET de productos y categorías desde el frontend | `200 OK`; CORS y llamadas React → Axios → Spring Boot funcionaron. |
| Compra simulada rechazada | `402`; no se descontó stock. |
| Compra simulada aprobada | `201`; se generó boleta y se descontó stock. |
| Repetir una compra con el mismo `intentoId` y solicitud | `200`; se devolvió la compra existente, sin duplicar la boleta ni volver a descontar stock. |
| Stock de `AC001` | Pasó de 20 a 19 y luego a 18 tras dos compras confirmadas. |
| GET administrativo de ventas e historial del CLIENTE | `200` en ambos recorridos. |
| GET de boleta propia / ajena | `200` para la propia; `404` para la boleta de otro usuario. |
| Renovar refresh token / volver a usar el anterior | `200` para la rotación; `401` para el token anterior ya revocado. |
| Logout / usar después el access JWT de esa sesión | `200` al cerrar sesión; `401` al presentar luego el JWT revocado. |
| Presentación en React | Se observó confirmación de compra, boleta y stock actualizado. |

La tabla registra evidencia reportada por el equipo y no incluye identificadores de boletas ni valores de tokens. El stock de `AC001` quedó modificado por las dos compras aprobadas; no se revirtió ni se reinició desde esta sesión.

### Qué demuestran las pruebas automatizadas

Después de preparar el árbol integrado, el 23/11/2026 se volvieron a ejecutar las suites: backend `mvnw clean test` con Java 21.0.11 y H2 terminó con 36 pruebas, 0 fallos y 0 errores; frontend `npm run test:ejecutar` terminó con 5 archivos y 33 pruebas aprobadas, y `npm run build` finalizó correctamente. `npm ci` instaló dependencias y reportó 0 vulnerabilidades. La suite backend usa H2 y la suite frontend conserva los proveedores de pruebas EP2; ninguna de estas órdenes prueba Supabase en vivo. La integración real descrita en la tabla es el resultado manual comunicado por el equipo el 22/11/2026, separado de las pruebas automatizadas.

## Despliegue en AWS

El despliegue reportado por el equipo ya está activo en AWS Academy Learner Lab. La topología, rutas, HTTPS, renovación Certbot, CORS, systemd, Swagger y scripts de actualización están documentados en [`DEPLIEGUE_AWS.md`](DEPLIEGUE_AWS.md). La interfaz pública vigente reportada es `https://23.21.222.209`; el backend Spring Boot escucha solo en `127.0.0.1:8080`.

En producción `VITE_API_BASE_URL=/api/v1` usa el mismo origen HTTPS. `CORS_ALLOWED_ORIGINS` debe coincidir exactamente con `https://23.21.222.209`; no se usa comodín. Flyway y el bootstrap ADMIN permanecen desactivados y Hibernate usa `ddl-auto=none`.

El equipo reportó `GET /api/v1/productos` HTTP 200, build backend exitoso, 33/33 pruebas Vitest en AWS y renovación simulada del certificado exitosa. En una comprobación posterior del 24/11/2026 el equipo verificó Swagger y OpenAPI mediante HTTPS; el detalle está en `DEPLIEGUE_AWS.md`. Los endpoints de negocio mantienen JWT y roles según `SeguridadConfig`.

Los comandos locales y las pruebas automatizadas documentadas anteriormente no se modifican; las suites H2/Vitest no equivalen a comprobaciones en AWS/Supabase.

## Autorización verificada desde Swagger en AWS — 24/11/2026

Resultados manuales comunicados por el equipo. No se registran JWT, Refresh Tokens, correos ni datos personales.

| Solicitud | Resultado esperado y observado |
|---|---|
| `GET /api/v1/productos` sin JWT | `200` |
| `GET /api/v1/admin/usuarios` sin JWT | `401` |
| `GET /api/v1/admin/usuarios` como VENDEDOR | `403` |
| `GET /api/v1/admin/ventas` como VENDEDOR | `200` |
| `GET /api/v1/admin/usuarios` como ADMIN | `200` |
| `GET /api/v1/admin/usuarios` como CLIENTE | `403` |
| `GET /api/v1/compras/mias` como CLIENTE | `200`, muestra solo sus dos compras |
| `GET /api/v1/compras/mias/{id}` con boleta ajena | `404` |
| Reutilizar JWT de CLIENTE tras logout | `401` |

El equipo reportó las nueve verificaciones exitosas. Las suites automatizadas locales no simulan esta ejecución contra AWS.

## Validación del RUN y compras con descuento en AWS — 24/11/2026

El equipo informó un registro con correo de prueba `@duoc.cl`, compra aprobada y descuento calculado a partir del dominio. Para Catan, el precio reportado fue `$29.990`, descuento `$5.998` y total `$23.992`; comprobante `A6D6EFB3`. El producto comenzó con 15 unidades; rechazo mantuvo 15, compra normal aprobada dejó 14 y compra Duoc aprobada dejó 13. El panel mostró cuatro pedidos confirmados y `$149.966` en ventas simuladas. Al fijar temporalmente un umbral crítico de 15, Catan con 13 unidades apareció en Stock crítico y el indicador subió de cero a un producto.

El 20% se aplica por el dominio del correo; ese criterio no verifica identidad ni condición institucional. Estas son pruebas manuales informadas por el equipo, no una validación ejecutada desde esta sesión.

La sección administrativa **Reportes** usa pedidos confirmados ya cargados por la aplicación, permite filtrar desde/hasta y presenta ventas por día, productos y unidades más vendidos, descuentos y total del período. **No se implementa exportación CSV:** el ERS (RF-19) y la planilla de requisitos exigen indicadores de pedidos, ventas y stock crítico, pero no mencionan CSV.

## Pruebas adicionales reportadas por el equipo — 2026-11-24 (AWS)

El equipo informó estas comprobaciones directas en la versión que ya estaba desplegada. No se repitieron desde esta sesión y no prueban la nueva sección Mi cuenta, que debe validarse después de desplegar esta revisión.

| Rol/flujo | Resultado comunicado |
|---|---|
| ADMIN | Login y persistencia tras F5; recuperación de pedidos históricos y listado de usuarios; creación de MANDO `00075`, edición de descripción/precios/stock/umbral, baja lógica y desaparición del catálogo público. |
| VENDEDOR | Login; consulta de productos/stock, pedidos y comprobantes; redirección al intentar abrir una ruta exclusiva de ADMIN. |
| CLIENTE | Login y agregar Catan al carrito; pago rechazado mantiene stock en 15; compra aprobada reduce stock de 15 a 14; comprobante `D1ECC63B` reportado por `$29.990`; consulta HTTPS del stock actualizado con `200`. |
| Sección de cuenta | La interfaz anterior enviaba el nombre al catálogo y el historial propio aún no estaba comprobado visualmente. Esta revisión implementa `/mi-cuenta` y añade prueba Vitest de carga del perfil, historial y comprobante; la prueba manual contra AWS queda pendiente tras publicar/desplegar. |

## Pruebas administrativas adicionales reportadas por el equipo — 2026-11-24 (AWS)

Estas acciones fueron comunicadas por el equipo como realizadas directamente en AWS. No se repitieron desde esta sesión y no se incluyen identificadores personales ni credenciales.

| Área | Resultado comunicado |
|---|---|
| Categorías | Se listaron las nueve originales; se creó “Teclados Gamer”, se renombró a “Teclados Gamerrr” y se comprobó persistencia tras F5. La baja lógica fue exitosa. Se rechazó desactivar “Juegos de Mesa” porque mantiene productos activos y se mostró el mensaje de regla de negocio. |
| Usuarios | Se listaron cuatro cuentas; ADMIN creó un segundo VENDEDOR, se rechazó `example.com` por dominio no permitido, se validaron dominios permitidos, se editó el apellido y se desactivó lógicamente la cuenta. El login de esa cuenta inactiva fue rechazado. El recuento comunicado después fue cinco usuarios: cuatro activos y uno inactivo. |
| Perfil ADMIN | La dirección se editó y se confirmó guardada en el detalle administrativo del usuario. Después de F5, el formulario de perfil dejó apellidos, región, comuna y dirección vacíos. Esta revisión cambia la ruta ADMIN para reutilizar `GET/PUT /api/v1/auth/perfil`, espera el GET antes de mostrar el formulario y añade pruebas para ADMIN, VENDEDOR y CLIENTE. La corrección local aún requiere despliegue y prueba manual en AWS. |
| Reportes | El equipo confirmó que la versión antigua repetía Resumen. La versión diferenciada con fechas, ventas por día, productos/unidades, descuentos y total del período todavía debe probarse manualmente en AWS. |

### Estado de datos de prueba comunicado para validar el despliegue

El equipo informó que al preparar la siguiente validación se encontraban MANDO (`00075`) inactivo, “Teclados Gamerrr” inactiva, el segundo VENDEDOR inactivo, Catan con 13 unidades y umbral crítico 15, cuatro pedidos confirmados, `$149.966` de ventas simuladas acumuladas y un producto crítico. Son valores reportados; esta sesión no consultó ni modificó AWS o Supabase. Se recomienda usarlos para comprobar reactivación, persistencia e indicadores tras desplegar.

### Carga del perfil y notificaciones en esta revisión local

La pantalla ADMIN `/admin/perfil` reutiliza Mi cuenta y los endpoints propios. En modo API el formulario permanece en carga hasta recibir el perfil autenticado; una respuesta fallida deja el formulario oculto para impedir guardar valores vacíos. El resultado del GET, y no el objeto de sesión restaurado desde almacenamiento local, alimenta los campos. Los avisos globales de éxito se cierran en 3 segundos y los de error en 5; el cambio de ruta y el botón X los cierran antes. Los errores de campo se representan por separado y no usan el temporizador global.

Las pruebas locales nuevas cubren estos comportamientos y el acceso al perfil de los tres roles. No equivalen a una sesión contra AWS ni sustituyen la comprobación manual pendiente de Mi cuenta y Reportes después del despliegue.

## Encendido y persistencia reportados por el equipo — 2026-11-24

Después de apagar y encender EC2, el equipo comprobó que la Elastic IP permaneció asociada, Nginx y Spring Boot arrancaron automáticamente y la API respondió por HTTPS. También confirmó que Catan conserva 13 unidades y umbral crítico 15. Las variables `SUPABASE_URL`, `SUPABASE_STORAGE_BUCKET` y `SUPABASE_SERVICE_ROLE_KEY` están configuradas en EC2; su funcionamiento de carga sigue pendiente de una prueba funcional. Esta información fue reportada por el equipo; no se consultó ni modificó infraestructura desde esta sesión.
