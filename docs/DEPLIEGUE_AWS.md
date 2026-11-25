# Despliegue de Boost Level EP3 en AWS

Estado actualizado el 24/11/2026 a partir de los resultados y datos de infraestructura comunicados por el equipo. Esta documentación registra el despliegue manual existente; los cambios de esta revisión son archivos locales y no se aplicaron en EC2 ni en Supabase.

## Arquitectura desplegada

```text
Navegador (HTTPS, Elastic IP)
        │
        ▼
Nginx :443 y :80 (HTTP redirige a HTTPS)
  ├── React/Vite: /var/www/boost-level-ep3
  ├── /api/v1/ ───────────────┐
  ├── /swagger-ui/ ─────────────┤ proxy HTTPS verificado
  └── /v3/api-docs/ ────────────▼
                         Spring Boot :8080 (127.0.0.1)
                                  │ TLS, Session Pooler :5432
                                  ▼
                          Supabase PostgreSQL
```

La interfaz pública vigente es [https://23.21.222.209](https://23.21.222.209). La Elastic IP asignada es `23.21.222.209`; confirmar en EC2 que siga asociada a la instancia antes de operar. Si se asocia otra IP, revisar certificado, Nginx, CORS y esta guía. No publicar llaves privadas, tokens ni variables de entorno.

## Infraestructura reportada y verificada por el equipo

| Recurso | Estado reportado |
|---|---|
| AWS Academy Learner Lab | Cuenta de laboratorio académico. |
| EC2 | Instancia Bost-Level, región `us-east-1`, tipo `t3.medium`, 2 vCPU, 4 GiB RAM. |
| Volumen raíz | EBS gp3, 20 GB. |
| Sistema | Ubuntu 26.04.1 LTS, x86_64. |
| Runtime | OpenJDK 21.0.13.1; Node.js 24.22.2; npm 11.19.1; Git 2.53.0; Nginx 1.28.3. |
| Repositorio | Privado, `https://github.com/Jordan1798/Boost-Level--EP3`; EC2 clona en `/home/ubuntu/Boost-Level--EP3` con Deploy Key Ed25519 de solo lectura. |
| Aplicación web | `https://23.21.222.209/`; Nginx sirve React y usa `index.html` como fallback de React Router. |
| API | Spring Boot 4.0.10, JAR en `/opt/boost-level/backend.jar`, ligado a `127.0.0.1:8080`. |
| Servicio | `/etc/systemd/system/boost-level.service`, usuario sin privilegios `boostlevel`, memoria `-Xms256m -Xmx1024m`, reinicio ante error y arranque automático. Se verificó el arranque tras detener e iniciar EC2. |
| PostgreSQL | Supabase, PostgreSQL 17.12, Session Pooler puerto 5432 y TLS `sslmode=require`. HikariCP conecta. |
| Migraciones | `FLYWAY_ENABLED=false`; Hibernate `ddl-auto=none`; bootstrap ADMIN desactivado. |
| Frontend | React/Vite/Axios, build en `/var/www/boost-level-ep3`, `VITE_API_BASE_URL=/api/v1`; el equipo reportó 33/33 pruebas Vitest y build de producción exitosos en AWS. |
| Red | Security Group: HTTP 80, HTTPS 443 y SSH restringido. No exponer 5173 ni 8080. CORS permite el origen HTTPS de la aplicación. |
| TLS | Certbot 5.10.0 por Snap; el equipo reportó certificado para la IP, redirección HTTP→HTTPS, prueba `renew --dry-run` exitosa y hook de recarga de Nginx probado. Vencimiento indicado: 01/12/2026. |
| Swagger/OpenAPI | El equipo comprobó UI por HTTPS y `/v3/api-docs` con HTTP 200 y JSON OpenAPI. Nginx proxy hacia `127.0.0.1:8080`; `/swagger-ui.html` redirige a `/swagger-ui/index.html`. |
| Nginx multipart y proxy | `client_max_body_size 6m`; `SERVER_FORWARD_HEADERS_STRATEGY=framework`; `nginx -t` y recarga reportados exitosos. |
| Supabase Storage | Bucket `boost-level-productos` creado, lectura pública, límite 5 MB, MIME JPEG/PNG/WEBP y cero políticas adicionales. La escritura usa el backend privilegiado y endpoint autorizado solo a ADMIN. |
| Historial Flyway comprobado | V0 baseline `success=true`; V1 core schema, V2 seed EP2 y V3 JWT sessions `success=true`; V4 aún no aplicada. |

Estos son resultados comunicados por el equipo; no se consultó AWS ni se repitieron pruebas contra EC2 en esta actualización.

La disponibilidad de OpenJDK 21 en Ubuntu 26.04 y el archivo binario x64 de Node.js 24.22.2 se contrastaron con [la referencia oficial de Ubuntu](https://ubuntu.com/developers/docs/reference/availability/java/) y [el archivo oficial de Node.js](https://nodejs.org/en/download/archive/v24.22.2). El instalador valida el SHA-256 publicado para el tarball antes de extraerlo.

## Repositorio privado y actualización reproducible

La Deploy Key configurada en EC2 es de solo lectura. La clave privada permanece en el servidor y no debe copiarse a `deploy/`, documentación, variables de build, logs ni historial Git. No se requiere un PAT. La actualización en EC2 debe hacerse desde el clon existente y con un árbol limpio:

```bash
cd /home/ubuntu/Boost-Level--EP3
git status --short --branch
bash deploy/update-ec2.sh
```

`update-ec2.sh` verifica que el checkout esté en `main`, limpio y con Java 21/Node 24/npm 11; ejecuta `git pull --ff-only`, `bash ./mvnw clean package`, `npm ci`, Vitest y build con `VITE_API_BASE_URL=/api/v1`; copia los artefactos a las rutas reales, reinicia systemd y revisa HTTPS/API. Las validaciones Nginx/Swagger leen sus salidas desde variables/archivos temporales, sin pipes hacia `grep` bajo `pipefail`. Si falla el health check revierte el JAR o frontend correspondiente. Conserva un único respaldo anterior de cada artefacto para limitar uso de los 20 GB. No ejecuta Flyway ni toca PostgreSQL.

Antes de una actualización, comprueba la rama/remoto y el estado de Git. No ejecutar con cambios manuales en el clon. La sincronización usa fast-forward; no realiza commit, rebase, amend ni push.

## Variables y secretos

El único archivo real de entorno en EC2 está en `/etc/boost-level/backend.env`. Mantenerlo fuera de Git, con propietario `root:boostlevel` y modo `0640` o más restrictivo. El unit systemd lo lee mediante `EnvironmentFile`. La plantilla pública [`../deploy/backend.env.example`](../deploy/backend.env.example) contiene placeholders solamente.

Variables de ejecución: `PORT=8080`, `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET`, `CORS_ALLOWED_ORIGINS=https://23.21.222.209`, `FLYWAY_ENABLED=false` y `BOOSTLEVEL_BOOTSTRAP_ADMIN_ENABLED=false`. No compartir valores en capturas, línea de comandos, bitácora, GitHub ni soporte. No cambiar estas variables con esta guía; el equipo las mantiene en EC2.

El bucket `boost-level-productos` existe como público para lectura, con máximo de 5 MB y MIME `image/jpeg`, `image/png` y `image/webp`; el equipo no creó políticas de Storage adicionales. Spring Security restringe la carga a ADMIN. La credencial se conserva solo en `/etc/boost-level/backend.env` (según el equipo, protegido como `root:boostlevel`, modo `0640`): usa `SUPABASE_SECRET_KEY` para la clave moderna `sb_secret_...`, o `SUPABASE_SERVICE_ROLE_KEY` para la clave JWT legacy. Configura solo una. Ambas variables son únicamente del backend; nunca deben ir en Vite ni en el navegador. El backend limita cada archivo a `5MB` y cada petición multipart a `6MB` con `SPRING_SERVLET_MULTIPART_MAX_FILE_SIZE` y `SPRING_SERVLET_MULTIPART_MAX_REQUEST_SIZE`. La carga real debe validarse después de desplegar la corrección descrita abajo.

El service systemd pasa además `--server.address=127.0.0.1 --server.port=8080`. El puerto 8080 no debe aparecer como regla entrante del Security Group. En PostgreSQL usar el Session Pooler en puerto 5432 con `sslmode=require`; no cambiar ni migrar Supabase desde el script.

La URL de frontend es relativa (`/api/v1`), por lo que no requiere recompilar ante un cambio de IP. CORS sí debe coincidir con el origen HTTPS vigente. Al cambiar IP, validar el nuevo certificado y actualizar la variable en `/etc/boost-level/backend.env`, luego reiniciar backend de manera controlada.

### Supabase Storage para fotos de catálogo

El equipo reporta que ya creó el bucket `boost-level-productos` con lectura pública, máximo de 5 MB, MIME `image/jpeg`, `image/png` y `image/webp`, sin políticas adicionales. La escritura se realiza mediante el backend privilegiado y Spring Security la reserva a ADMIN. No hace falta volver a crear el bucket ni añadir políticas de cliente. El equipo informó que las tres variables de Storage ya están en el archivo protegido de EC2; queda probar la carga real. La plantilla de Git contiene solo placeholders.

El equipo también reporta haber revisado el historial: V0 baseline (`success=true`), V1 `create core schema`, V2 `seed ep2 catalog` y V3 `jwt sessions` exitosas; V4 todavía no aplicada. Antes de ejecutarla, repetir las consultas de solo lectura del paso **Verificar el historial de Flyway** abajo y confirmar que el estado no cambió. No habilitar Flyway si hay diferencia, checksum inesperado, constraint ausente o datos incompatibles.

`V4__allow_supabase_product_images.sql` mantiene las rutas `img/...` existentes y añade una constraint que acepta URL pública bajo el bucket/prefijo `/productos/`; no edita datos ni elimina filas. Esta revisión no crea buckets, políticas, ejecuta V4 ni modifica Supabase.

## Nginx y HTTPS

La configuración activa reportada está en `/etc/nginx/sites-available/boost-level-ep3`. El grupo de seguridad permite 80/443 y SSH restringido; 80 redirige a HTTPS. React usa fallback a `index.html`; Nginx pasa `/api/v1/` a `127.0.0.1:8080`. El ejemplo [boost-level-ep3.conf.example](../deploy/nginx/boost-level-ep3.conf.example) documenta esa topología. No copiarlo encima del sitio activo: Certbot modificó la configuración de producción y el archivo debe revisarse con `nginx -T` antes de cualquier ajuste.

El equipo ya configuró `client_max_body_size 6m;`, validó con `nginx -t` y recargó Nginx. También informó `SERVER_FORWARD_HEADERS_STRATEGY=framework` en el entorno protegido, necesario para que Swagger genere el esquema HTTPS detrás del proxy. No hace falta repetir esos cambios; antes de desplegar, el script comprueba que el límite siga aplicado y las comprobaciones públicas incluyen Swagger y OpenAPI.

Procedimiento manual cuando se autorice en EC2:

```bash
sudo cp -a /etc/nginx/sites-available/boost-level-ep3 \
  "/etc/nginx/sites-available/boost-level-ep3.backup.$(date -u +%Y%m%d-%H%M%S)"
sudoedit /etc/nginx/sites-available/boost-level-ep3
# Dentro del bloque server HTTPS, añadir: client_max_body_size 6m;
sudo nginx -t
sudo systemctl reload nginx
sudo nginx -T 2>/dev/null | grep -n 'client_max_body_size'
```

Si se hacen cambios futuros y `nginx -t` falla, no recargues: restaura el archivo de respaldo y valida de nuevo. Para la aplicación, primero publica y revisa los cambios; luego ejecuta el actualizador desde el clon limpio `/home/ubuntu/Boost-Level--EP3`. V4 sigue pendiente y las URLs nuevas de Storage no se podrán guardar hasta aplicarla.

La versión y modo de emisión son importantes para certificados de IP. Let’s Encrypt publica certificados de IP de vida corta (160 horas, poco más de seis días). Certbot soporta certificados de IP desde 5.4; su documentación indica usar `--ip-address`, perfil `shortlived` y un autenticador compatible como `webroot` o `standalone`. Al corte de la documentación de Let’s Encrypt, los plugins de instalación Nginx/Apache no emiten ni instalan certificados de IP; se debe configurar Nginx con `/etc/letsencrypt/live/<IP>/fullchain.pem` y `privkey.pem` y un deploy hook de recarga. Por ello, aunque el equipo reportó emisión con Certbot 5.10 y pruebas exitosas, confirma exactamente el método y el lineage local antes de la próxima renovación. [Guía oficial de Let’s Encrypt/Certbot para certificados de IP](https://letsencrypt.org/2026/03/11/shorter-certs-certbot).

La renovación necesita la instancia encendida, puerto 80 accesible para el desafío HTTP-01, temporizador/tarea automática y recarga de Nginx después de emitir. El hook fuente está en [`../deploy/certbot/reload-nginx.sh`](../deploy/certbot/reload-nginx.sh). Revisiones de solo lectura/prueba:

```bash
sudo certbot --version
sudo certbot certificates
sudo systemctl list-timers --all | grep -i certbot
sudo certbot renew --dry-run --run-deploy-hooks
sudo nginx -t
sudo /etc/letsencrypt/renewal-hooks/deploy/reload-nginx.sh
```

La instalación Snap oficial de Certbot recomienda `snap install --classic certbot`, enlace a `/usr/local/bin/certbot` y prueba de renovación. En Certbot, los deploy hooks no se ejecutan durante `--dry-run` a menos que se agregue `--run-deploy-hooks`; por eso se incluye al verificar el reload automatizado. [Instrucciones oficiales de Certbot para Nginx/Snap](https://certbot.eff.org/instructions?os=snap&ws=nginx) y [guía oficial de hooks de Certbot](https://eff-certbot.readthedocs.io/en/stable/using.html).

## Swagger/OpenAPI mediante HTTPS

El código real de `SeguridadConfig` permite `GET` de `/swagger-ui.html`, `/swagger-ui/**` y `/v3/api-docs/**` mediante `permitAll()`. Las rutas de negocio conservan autorización; los endpoints administrativos exigen JWT y roles. OpenAPI declara Bearer JWT. No se desactiva Spring Security.

El equipo comprobó el acceso por HTTPS a Swagger y OpenAPI; Nginx proxifica `/swagger-ui/` y `/v3/api-docs/` hacia `127.0.0.1:8080`. `/swagger-ui.html` redirige a `/swagger-ui/index.html`. Se informó `nginx -t` correcto, recarga realizada y `SERVER_FORWARD_HEADERS_STRATEGY=framework` configurado en el entorno protegido. El snippet [`../deploy/nginx/swagger-proxy-snippet.conf`](../deploy/nginx/swagger-proxy-snippet.conf) representa ese proxy; no sobrescribas el sitio activo de Certbot.

Direcciones para verificar desde navegador/curl:

- Swagger UI: `https://23.21.222.209/swagger-ui/index.html`
- OpenAPI JSON: `https://23.21.222.209/v3/api-docs`
- Catálogo: `https://23.21.222.209/api/v1/productos`

Swagger UI y el esquema OpenAPI son públicos según la configuración de Spring, de modo que muestran el contrato de rutas. HTTPS protege el transporte; no convierte la documentación en privada. Las operaciones sensibles siguen protegidas con JWT y roles. Si se requiere ocultar el esquema, se puede limitar solo esas rutas mediante una allowlist Nginx de IPs conocidas, sin tocar la autorización API ni abrir 8080.

Después del proxy, verificar status, content type y cuerpo JSON, no solo un HTTP 200: el fallback de React podría devolver `index.html` con status 200 si Nginx no enruta la ruta al backend. El script [`../deploy/check-ec2.sh`](../deploy/check-ec2.sh) valida React, catálogo, UI y JSON OpenAPI.

## Verificaciones manuales adicionales reportadas — 24/11/2026

El equipo confirmó nueve pruebas de autorización en Swagger: catálogo público `200`; administración de usuarios sin JWT `401`, como VENDEDOR `403`, como ADMIN `200` y como CLIENTE `403`; VENDEDOR consulta ventas (`200`); CLIENTE ve solo sus dos compras (`200`); una boleta ajena devuelve `404`; el JWT de CLIENTE tras logout devuelve `401`. Las nueve fueron reportadas exitosas.

En la prueba de descuento Duoc, el equipo reportó registro de un correo de prueba `@duoc.cl`, Catan a `$29.990`, descuento de `$5.998`, total de `$23.992` y comprobante `A6D6EFB3`. El stock inició en 15: siguió en 15 ante pago rechazado, quedó en 14 tras la compra normal y en 13 tras la compra con descuento. El panel reportó cuatro pedidos confirmados y `$149.966` en ventas simuladas. El umbral temporal de 15 detectó Catan con 13 unidades; el indicador de productos críticos cambió de cero a uno. El descuento utiliza el dominio del correo y no verifica identidad institucional.

La configuración de Storage, HTTPS/Swagger, límite multipart y Flyway descrita arriba fue comunicada por el equipo como ya realizada. Solo quedan por configurar las variables protegidas de Storage y aplicar V4 con las verificaciones de solo lectura de esta guía. Esta documentación no afirma que el nuevo código haya sido desplegado ni repite operaciones en AWS/Supabase.

## Certificados anteriores y retirada segura

No se borró ningún certificado. Esta revisión no tiene acceso al filesystem de EC2 para determinar si hay lineages de IP anteriores. Inspecciona primero:

```bash
sudo certbot certificates
sudo grep -R -nE 'ssl_certificate(_key)?[[:space:]]' /etc/nginx
sudo nginx -T 2>&1 | grep -E 'server_name|ssl_certificate(_key)?'
sudo openssl x509 -in /etc/letsencrypt/live/23.21.222.209/fullchain.pem -noout -subject -dates -ext subjectAltName
```

Compara el Subject Alternative Name/IP, expiración y lineage con la configuración activa y valida HTTPS desde un cliente. Para retirar un certificado viejo: haz copia segura y restringida de `/etc/letsencrypt` (contiene claves privadas), confirma que ningún bloque Nginx ni renewal config lo referencia, valida el certificado actual, corre el `renew --dry-run` del lineage vigente y solo entonces usa `sudo certbot delete --cert-name <LINEAGE_ANTIGUO>` con el nombre exacto mostrado por Certbot. No borres carpetas con `rm -rf`; no retires el certificado actual ni los respaldos de Nginx.

## Verificaciones manuales reportadas

El equipo informó: backend compilado con `./mvnw clean package` y `BUILD SUCCESS`; `GET /api/v1/productos` HTTP 200; frontend 33/33 pruebas Vitest y build exitoso; arranque systemd tras reiniciar EC2; frontend/API por HTTPS HTTP 200; redirección HTTP→HTTPS; `certbot renew --dry-run` exitoso; hook ejecutado manualmente con resultado OK; Swagger UI y `/v3/api-docs` HTTPS con HTTP 200, JSON OpenAPI válido, `nginx -t` y recarga exitosos. Estas comprobaciones fueron reportadas por el equipo y no se repitieron en esta sesión.

## Scripts locales

- [`../deploy/install-ubuntu-26.sh`](../deploy/install-ubuntu-26.sh): instala/revisa dependencias Ubuntu 26.04 x86_64 y templates. No reemplaza Nginx activo ni inicia el backend.
- [`../deploy/update-ec2.sh`](../deploy/update-ec2.sh): actualización fast-forward con pruebas, build, respaldo y health check. Ejecutar solo desde el clon EC2 limpio.
- [`../deploy/check-ec2.sh`](../deploy/check-ec2.sh): pruebas locales y públicas, incluido Swagger.
- [`../deploy/systemd/boost-level.service`](../deploy/systemd/boost-level.service): plantilla alineada a rutas y límites reales.
- [`../deploy/nginx/`](../deploy/nginx/): ejemplo TLS y snippet de proxy Swagger.

Los scripts fueron revisados localmente; no se ejecutaron contra EC2. Ver sus instrucciones en [`../deploy/README.md`](../deploy/README.md).

## Procedimiento de actualización de código y migración pendiente

Este procedimiento aún no se ejecutó desde esta sesión. El bucket, Nginx multipart y Swagger ya están configurados según el reporte del equipo. Requiere publicar los cambios y operar AWS/Supabase con autorización. Mantén Flyway desactivado hasta concluir las verificaciones previas. No pegues valores secretos en comandos, tickets, terminales compartidas ni capturas.

### 1. Confirmar Storage ya creado y sus variables protegidas

El bucket ya fue creado con lectura pública, límite de 5 MB y MIME JPEG/PNG/WEBP. No lo vuelvas a crear ni agregues políticas de escritura a `anon` o `authenticated`. El equipo informó que la URL, el nombre del bucket y una credencial de Storage están en el entorno protegido de EC2; esta sesión no leyó los valores ni determinó qué tipo de clave está configurado. Usa `SUPABASE_SECRET_KEY` para la moderna `sb_secret_...`, o `SUPABASE_SERVICE_ROLE_KEY` para la JWT legacy. El backend actualizado envía la moderna solo en `apikey` y la legacy en `apikey` más `Authorization: Bearer`. El commit desplegado antes de este ajuste enviaba ambas cabeceras para cualquier formato, lo que puede causar `Invalid Compact JWS` con `sb_secret_`. Solo ADMIN puede cargar imágenes.

### 2. Verificar el historial de Flyway y el esquema sin escritura

Antes de cambiar nada, toma/valida un respaldo recuperable de Supabase. En **SQL Editor**, ejecuta consultas de solo lectura:

```sql
SELECT installed_rank, version, description, type, script, success
FROM public.flyway_schema_history
ORDER BY installed_rank;

SELECT conname, pg_get_constraintdef(oid)
FROM pg_constraint
WHERE conrelid = 'public.producto'::regclass
  AND conname = 'ck_producto_imagen_local';

SELECT count(*) AS valores_imagen_no_compatibles
FROM public.producto
WHERE imagen !~ '^img/'
  AND imagen !~ '^https://[A-Za-z0-9.-]+[.]supabase[.]co/storage/v1/object/public/[A-Za-z0-9_-]+/productos/[A-Fa-f0-9-]+[.](jpg|png|webp)$';
```

Confirma el baseline `0` y que `1`, `2` y `3` tengan `success = true`, con sus scripts/descripciones y checksums originales; confirma que V4 no esté registrada, que exista la constraint consultada y que el conteo incompatible sea cero. Si ya aparece V4 exitosa, no la repitas. Si falta una versión previa, hay checksums distintos, aparecen filas incompatibles, falta la constraint o no hay respaldo restaurable, detente: no actives Flyway ni repares/baselines el historial para “hacerlo pasar”. La conexión de la aplicación actualmente está reportada con `ddl-auto=none` y Flyway apagado.

### 3. Verificar variables protegidas en EC2 sin mostrar sus valores

El equipo informó que `/etc/boost-level/backend.env` contiene las variables de Storage. Comprueba presencia y formato con un comando que no imprima el valor, y valida la clave con un GET de solo lectura; no muestres el archivo con `cat`, no uses `echo` con secretos y no copies la clave a React. Conserva `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET`, `CORS_ALLOWED_ORIGINS` y `BOOSTLEVEL_BOOTSTRAP_ADMIN_ENABLED=false`; deja `FLYWAY_ENABLED=false`. La carga funcional requiere desplegar el cambio local pendiente. Elige `SUPABASE_SECRET_KEY` para `sb_secret_...` (solo `apikey`) o `SUPABASE_SERVICE_ROLE_KEY` para el JWT legacy (ambas cabeceras). Las plantillas [`../deploy/backend.env.example`](../deploy/backend.env.example) y [`../backend/.env.example`](../backend/.env.example) tienen placeholders, no valores de producción.

### 4. Confirmar los ajustes Nginx ya instalados

El equipo reportó `/swagger-ui/` y `/v3/api-docs/` proxificados bajo HTTPS, `client_max_body_size 6m;`, `nginx -t` correcto y recarga exitosa. No es necesario modificar este archivo para el rollout. Comprueba el estado actual con `sudo nginx -t` y `bash deploy/check-ec2.sh`; si falla, detén el rollout. No abras 8080 ni 5173 en el Security Group.

### 5. Aplicar únicamente V4

Actualiza primero el código en la instancia según el paso 8 con `FLYWAY_ENABLED=false`; valida inicio y health. Solo si el paso 2 confirmó baseline/versions 1–3 sanos y V4 pendiente, usa `sudoedit /etc/boost-level/backend.env` para cambiar temporalmente `FLYWAY_ENABLED=true`, reinicia `boost-level` y revisa `sudo journalctl -u boost-level --since '10 minutes ago' --no-pager`. Debe informar la aplicación de `V4__allow_supabase_product_images` y terminar con la aplicación saludable. No debe intentar ejecutar otra migración pendiente. Si sale cualquier otro resultado, no hagas cambios manuales en `flyway_schema_history`: revierte inmediatamente `FLYWAY_ENABLED=false`, detén el rollout y diagnostica. Cuando V4 aparezca como exitosa en el historial, vuelve a dejar `FLYWAY_ENABLED=false` y reinicia. Repite las tres consultas de solo lectura del paso 2; V1–V3 deben seguir intactas y el valor incompatible debe seguir en cero.

V4 solo reemplaza la constraint de `producto.imagen`; no altera filas, pero permite guardar las nuevas URLs públicas de Storage. PostgreSQL ejecuta este DDL transaccionalmente. El rollback de la aplicación no revierte por sí solo una migración. Si no se han guardado URLs nuevas, confirma primero que ninguna fila incumple la antigua regla y luego el DBA puede restaurarla:

```sql
SELECT count(*) AS urls_no_legacy
FROM public.producto
WHERE imagen NOT LIKE 'img/%';

-- Ejecutar solo cuando el conteo anterior sea cero y V4 esté aplicada.
BEGIN;
ALTER TABLE public.producto DROP CONSTRAINT ck_producto_imagen_local;
ALTER TABLE public.producto ADD CONSTRAINT ck_producto_imagen_local CHECK (imagen LIKE 'img/%');
COMMIT;
```

Si ya se guardaron URLs nuevas, no restaures esa regla tal cual: las filas dejarían de cumplirla. Mantén la constraint V4 (compatible con código antiguo) mientras se corrige el servicio, o prepara y verifica una conversión/restauración de cada `imagen` a su valor anterior antes de volver a la constraint antigua. No borres objetos Storage ni datos de ventas para simular rollback.

### 6. Publicar código y ejecutar validaciones

Con los cambios ya revisados/publicados, en la instancia:

```bash
cd /home/ubuntu/Boost-Level--EP3
git status --short --branch
bash deploy/update-ec2.sh
bash deploy/check-ec2.sh
```

El actualizador exige árbol limpio en `main`, hace `git pull --ff-only origin main`, corre pruebas y builds, respalda artefactos y realiza health checks; no ejecuta Flyway. No hagas un pull separado si se utilizará ese script. Revisa sus resultados antes de aceptar la actualización.

### 7. Pruebas manuales finales

Usa solo HTTPS. Verifica: carga de React y catálogo; login y persistencia tras F5; CLIENTE ve/edita su perfil y solo su historial/comprobantes; una consulta de boleta ajena devuelve 404; VENDEDOR consulta productos/stock/pedidos/comprobantes y perfil, pero no usuarios, CRUD de catálogo ni upload (403); ADMIN conserva CRUD y es el único que puede cargar una imagen JPG/PNG/WEBP válida; cliente recibe 403 al cargar. Comprueba archivo inválido y >5 MB rechazados, imagen pública visible y que el stock se descuente solo en compra aceptada. Prueba descuento de `@duoc.cl` del 20%, sin descuento para invitado ni `@profesor.duoc.cl`; un importe de descuento enviado desde DevTools no cambia la respuesta. Valida rechazo 402 sin descuento de stock, reintento idempotente sin segundo descuento, refresh rotativo y logout que revoca sesión.

Comprueba endpoints por HTTPS (y que el JSON sea realmente OpenAPI, no el fallback HTML):

```bash
curl -fsS https://23.21.222.209/api/v1/productos
curl -fsS https://23.21.222.209/v3/api-docs | python3 -c 'import json,sys; d=json.load(sys.stdin); assert "openapi" in d and "/api/v1/auth/perfil" in d["paths"]'
curl -I https://23.21.222.209/swagger-ui/index.html
```

Swagger/OpenAPI se documentan públicamente en HTTPS, pero cada endpoint sigue sus filtros y roles; “Authorize” recibe el JWT de acceso. Evita usar o dejar tokens en terminal compartida, historial de shell o grabaciones.

## Comprobación posterior al reinicio reportada por el equipo — 2026-11-24

El equipo informó que apagó y encendió EC2 y comprobó: la Elastic IP permaneció asociada; Nginx y Spring Boot iniciaron automáticamente; la API HTTPS respondió después del encendido; Catan conservó stock `13` y umbral crítico `15`; y las tres variables de Storage están presentes en EC2, aunque su funcionamiento todavía no se validó mediante una carga real. Son resultados comunicados por el equipo; no se hicieron operaciones ni consultas a AWS/Supabase desde esta sesión. No se incluyen credenciales ni valores de variables.

### 8. Rollback de aplicación

Si el health check de `update-ec2.sh` falla, el script restaura automáticamente los artefactos que respaldó; confirma `systemctl status boost-level`, `journalctl -u boost-level` y la URL HTTPS antes de repetir. Si falla después del despliegue, usa el artefacto previo en `/opt/boost-level/backend.jar.bak` y el directorio estático de respaldo creado por el script, restaura con permisos/propietarios correctos, reinicia y valida API/web. Mantén `FLYWAY_ENABLED=false`. Esto revierte binarios solamente; no deshace V4 ni ninguna fila escrita después. La migración V4 es retrocompatible con versiones anteriores mientras no se exija de nuevo la constraint antigua; sigue la regla del paso 5 y no borres valores ni fotos sin respaldo y diagnóstico.
