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
docs/       Contratos, guía de estudio, configuración de ADMIN, bitácora y contribuciones verificables.
```

El backend separa controladores REST, DTO, servicios de negocio, entidades JPA, repositorios y configuración de seguridad. El frontend usa proveedores React para estado, Axios para consumir `/api/v1` y guards de navegación por rol. La guía técnica de `docs/` contiene diagramas y flujos de la aplicación.

## Ejecución local

Configura primero las variables de base de datos, JWT y CORS siguiendo [`docs/INTEGRACION_FRONTEND.md`](docs/INTEGRACION_FRONTEND.md). No subas archivos `.env` reales ni pegues credenciales en comandos guardados.

### Backend

En una terminal PowerShell, desde la raíz del repositorio:

```powershell
Set-Location backend
java -version
./mvnw.cmd spring-boot:run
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
./mvnw.cmd clean test
```

Frontend, desde `frontend/`:

```powershell
npm run test:ejecutar
npm run build
```

La suite backend usa H2 y no modifica Supabase. Las pruebas frontend usan los adaptadores definidos para pruebas y no equivalen a una validación de red.

## Documentación

- [`docs/INTEGRACION_FRONTEND.md`](docs/INTEGRACION_FRONTEND.md): contratos de API, variables, integración y evidencias manuales reportadas.
- [`material de estudio privado excluido de la entrega`](material de estudio privado excluido de la entrega): arquitectura y explicación para la defensa.
- [`docs/PRIMER_ADMIN.md`](docs/PRIMER_ADMIN.md): provisionamiento inicial seguro.
- [`docs/BITACORA_COMMITS.md`](docs/BITACORA_COMMITS.md): etapas, pruebas y mensajes sugeridos.
- [`docs/CONTRIBUCIONES.md`](docs/CONTRIBUCIONES.md): autoría verificable en los historiales importados.

Flyway y el provisionamiento de primer ADMIN están desactivados por defecto. No se aplican migraciones al iniciar el backend.
