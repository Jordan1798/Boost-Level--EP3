# Boost Level EP3

Aplicación universitaria de tienda en línea, organizada en un repositorio con el backend Spring Boot, el frontend React y la documentación técnica.

## Requisitos

- Java 21 para compilar y ejecutar el backend.
- Node.js `>=22.12.0` y npm para el frontend.
- PostgreSQL configurado en variables de entorno para una ejecución integrada. No se incluyen credenciales.

## Estructura

```text
backend/    API REST monolítica por capas, persistencia JPA, Spring Security/JWT y pruebas Maven/H2.
frontend/   Interfaz React + Vite, Axios, pruebas Vitest y recursos visuales.
docs/       Arquitectura, contratos de API, instalación, bitácora y contribuciones verificables.
```

El backend separa controladores REST, DTO, servicios de negocio, entidades JPA, repositorios y configuración de seguridad. El frontend usa proveedores React para estado, Axios para consumir `/api/v1` y rutas por rol. La documentación técnica de `docs/` describe los flujos y responsabilidades del proyecto.

La administración permite reactivar productos, categorías y usuarios mediante baja lógica reversible, con reglas de historial, categorías activas y último ADMIN. La carga de fotos se hace por Spring Boot hacia Supabase Storage con JWT y clave solo del servidor; las imágenes anteriores continúan disponibles. La migración `V4` amplía la restricción de URL de producto y debe aplicarse antes de asociar fotos nuevas.

El registro acepta el RUN con o sin puntos y guion, valida solo el formato, lo guarda normalizado y evita duplicados equivalentes; esto no comprueba la identidad del usuario. En el panel, Resumen presenta indicadores generales y Reportes calcula ventas confirmadas por período, ventas diarias, productos y unidades más vendidos, descuentos y total. El ERS y la planilla de requerimientos no exigen exportación CSV.

## Despliegue actual

Boost Level EP3 está desplegado en AWS Academy Learner Lab, sobre EC2 en `us-east-1`, con React servido por Nginx y Spring Boot en `127.0.0.1:8080`. La dirección HTTPS vigente es [https://23.21.222.209](https://23.21.222.209). La instancia usa una Elastic IP; si se reemplaza, deben revisarse el certificado, Nginx y `CORS_ALLOWED_ORIGINS`.

La guía con la configuración verificada, actualización segura, HTTPS/Certbot, systemd, CORS, Swagger y Storage está en [`docs/DEPLIEGUE_AWS.md`](docs/DEPLIEGUE_AWS.md). Los scripts reproducibles están en [`deploy/`](deploy/). La guía distingue evidencias reportadas por el equipo de las pruebas locales; queda validar funcionalmente la carga de Storage y aplicar V4 de manera controlada.

## Ejecución local

Configura primero las variables de base de datos, JWT y CORS siguiendo [`docs/INTEGRACION_FRONTEND.md`](docs/INTEGRACION_FRONTEND.md). No subas archivos `.env` reales ni pegues credenciales en comandos guardados.

### Backend

En una terminal PowerShell, desde la raíz del repositorio:

```powershell
Set-Location backend
java -version
.\mvnw.cmd spring-boot:run
```

El backend usa el puerto `8080` por defecto. Swagger queda disponible en `http://localhost:8080/swagger-ui/index.html` y OpenAPI en `http://localhost:8080/v3/api-docs`.

### Frontend

En una segunda terminal PowerShell:

```powershell
Set-Location frontend
npm ci
$env:VITE_API_BASE_URL = 'http://localhost:8080/api/v1'
npm run dev
```

Vite muestra la dirección local al iniciar. La configuración CORS debe permitir exactamente ese origen.

## Pruebas

Backend, desde `backend/`:

```powershell
.\mvnw.cmd clean test
```

Frontend, desde `frontend/`:

```powershell
npm run test:ejecutar
npm run build
```

La suite backend usa H2 y no modifica Supabase. Las pruebas frontend usan los adaptadores definidos para pruebas y no equivalen a una validación de red.

## Documentación

- [`docs/INTEGRACION_FRONTEND.md`](docs/INTEGRACION_FRONTEND.md): contratos de API, variables, integración y evidencias manuales reportadas.
- [`docs/DEPLIEGUE_AWS.md`](docs/DEPLIEGUE_AWS.md): configuración verificada de EC2, HTTPS, Swagger, Storage, actualización y aplicación pendiente de V4.
- [`docs/ARQUITECTURA.md`](docs/ARQUITECTURA.md): capas, flujo de datos y componentes.
- [`docs/PRIMER_ADMIN.md`](docs/PRIMER_ADMIN.md): provisionamiento inicial seguro.
- [`docs/BITACORA_COMMITS.md`](docs/BITACORA_COMMITS.md): etapas, pruebas y mensajes sugeridos.
- [`docs/CONTRIBUCIONES.md`](docs/CONTRIBUCIONES.md): autoría verificable en los historiales importados.

Flyway y el provisionamiento de primer ADMIN están desactivados por defecto. No se aplican migraciones al iniciar el backend.
