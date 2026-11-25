# Operación y actualización en EC2

Configuración de referencia para el despliegue existente Boost Level EP3. La instancia y los archivos `/etc` pertenecen al servidor AWS; los scripts se preparan en Git pero no cambian EC2 por sí solos. Revisar primero [`../docs/DEPLIEGUE_AWS.md`](../docs/DEPLIEGUE_AWS.md).

## Antes de ejecutar

- Repo privado clonado con Deploy Key de solo lectura en `/home/ubuntu/Boost-Level--EP3`.
- Instancia Ubuntu 26.04 x86_64 con Java 21, Node 24, npm 11 y permisos `sudo` de `ubuntu`.
- Servicio `boost-level`, directorios `/opt/boost-level`, `/var/www/boost-level-ep3` y archivo de entorno protegido ya configurados.
- Nginx y HTTPS operativos; puertos públicos 80/443, SSH restringido. Nunca abrir 8080 o 5173.
- El equipo ya configuró `client_max_body_size 6m;` y los proxies de Swagger/OpenAPI en Nginx. El actualizador verifica el límite y, tras el rollout, comprueba Swagger y el JSON OpenAPI. Spring Boot limita cada archivo a 5 MB. No modifica la configuración Nginx.
- No ejecutar con cambios locales en el clon. El despliegue no debe activar Flyway ni el bootstrap ADMIN.

## Instalación de dependencias

`install-ubuntu-26.sh` apunta a la versión/plataforma real. Instala OpenJDK 21, Nginx, Git, snapd y herramientas; descarga Node.js 24.22.2 x64 desde Node.js y valida su SHA-256 con el manifiesto oficial; instala Certbot Snap, systemd template y hook. No modifica ni sobrescribe el sitio Nginx activo, el entorno existente o la base de datos.

En una instancia nueva, copia esta carpeta de forma segura y ejecuta tras revisar el script:

```bash
sudo bash deploy/install-ubuntu-26.sh
```

En el EC2 actual no hace falta volver a instalar. Si se reutiliza el script, revisa primero cada cambio, el estado de Snap/Certbot y las rutas activas.

## Actualizar desde el clon privado

Ejecutar como `ubuntu`, no como root:

```bash
cd /home/ubuntu/Boost-Level--EP3
bash deploy/update-ec2.sh
```

El script exige branch `main`, árbol limpio y runtime esperado, además del límite Nginx de 6 MB; ejecuta `git pull --ff-only origin main`, tests y build, instala el JAR y frontend, reinicia systemd, prueba la API local, la web HTTPS, Swagger y el JSON OpenAPI y revierte artefactos si un health check falla. Mantiene un respaldo previo de cada artefacto. No corre migraciones. Se puede sobreescribir la URL de comprobación sin editar el script:

```bash
BOOSTLEVEL_PUBLIC_URL=https://23.21.222.209 bash deploy/update-ec2.sh
```

## Revisar servidor, TLS y Swagger

```bash
bash deploy/check-ec2.sh
bash deploy/certbot/verify-renewal.sh
```

El equipo informó Swagger y OpenAPI ya proxificados por Nginx y verificados sobre HTTPS, con `nginx -t` exitoso. El snippet [`nginx/swagger-proxy-snippet.conf`](nginx/swagger-proxy-snippet.conf) documenta el proxy; no reemplaces la configuración activa de Certbot. Para un cambio futuro, valida `sudo nginx -t` antes de recargar.

El ejemplo [`nginx/boost-level-ep3.conf.example`](nginx/boost-level-ep3.conf.example) usa la Elastic IP y el lineage de Certbot típico para IP, pero confirma las rutas con `sudo certbot certificates`; no lo actives si la ruta de certificado no coincide. Los certificados de IP de Let’s Encrypt son de vida muy corta, así que confirma timer y hook después de cada modificación.

URLs de comprobación:

- `https://23.21.222.209/`
- `https://23.21.222.209/api/v1/productos`
- `https://23.21.222.209/swagger-ui/index.html`
- `https://23.21.222.209/v3/api-docs`

## Variables y protección de datos

El servicio carga `/etc/boost-level/backend.env`; usa permisos `root:boostlevel` y `0640`. La plantilla `backend.env.example` contiene placeholders, nunca valores reales. Mantener `FLYWAY_ENABLED=false`, `BOOSTLEVEL_BOOTSTRAP_ADMIN_ENABLED=false`, `DB_URL` con `sslmode=require`, CORS con el origen HTTPS exacto y JWT persistente. No agregar archivos `.env`, credenciales, llaves SSH/TLS, tokens o cuentas reales a Git.

El bucket público `boost-level-productos` ya existe con límite de 5 MB, MIME JPEG/PNG/WEBP y sin políticas adicionales, según el equipo. Las claves de Storage viven solo en `/etc/boost-level/backend.env`: `SUPABASE_SECRET_KEY` para la clave moderna `sb_secret_` (solo encabezado `apikey`) o `SUPABASE_SERVICE_ROLE_KEY` para la clave JWT legacy (también `Authorization: Bearer`). Configura una sola, nunca en React. La carga funcional debe comprobarse después de publicar y desplegar la corrección local. El estado y el procedimiento de V4 están en `docs/DEPLIEGUE_AWS.md`.

El JAR corre como usuario `boostlevel`, con `-Xms256m -Xmx1024m`, bind de loopback y reinicio automático systemd. El Security Group no debe exponer TCP 8080/5173. Los scripts no contactan ni modifican Supabase directamente, excepto el build/arranque normal de la aplicación al comprobar la API, que usa el entorno que ya configuró el equipo.
