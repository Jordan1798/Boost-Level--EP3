# Boost Level EP3

Tienda en línea universitaria de productos gamer. Repositorio monorepo con frontend React, API REST Spring Boot y documentación de entrega.

## Demo para revisión docente

Use estas cuentas de prueba para comprobar los perfiles. Todas comparten la contraseña indicada.

| Perfil | Correo | Contraseña |
|---|---|---|
| Cliente Duoc | `cliente.demo.boostlevel@duoc.cl` | `LosBros@duoc` |
| Cliente de prueba | `cliente.prueba@gmail.com` | `LosBros@duoc` |
| Vendedor Duoc | `vendedor.boostlevel@gmail.com` | `LosBros@duoc` |
| Vendedor de prueba | `vendedor.prueba.boostlevel@gmail.com` | `LosBros@duoc` |
| Administrador | `admin.boostlevel@gmail.com` | `LosBros@duoc` |

Son credenciales de demostración solicitadas para la evaluación. No reutilizar estas claves fuera del sistema de prueba.

## Documentación de la entrega

El ERS y los anexos 2, 3 y 4 se entregan por separado al docente. La [guía técnica de integración](docs/INTEGRACION_FRONTEND.md) permanece disponible en el repositorio como referencia del código.

## Estructura

```text
backend/    API REST Spring Boot, JPA, PostgreSQL, JWT y pruebas Maven/H2
frontend/   React + Vite, Axios y pruebas Vitest
docs/       Arquitectura, despliegue, integración y entregables de evaluación
```

## Requisitos

- Java 21 para el backend.
- Node.js >=22.12 y npm para el frontend.
- PostgreSQL configurado en las variables de entorno del backend.

## Ejecución local

Configure las variables siguiendo [docs/INTEGRACION_FRONTEND.md](docs/INTEGRACION_FRONTEND.md) y el archivo `.env.example`. Mantenga valores reales en el entorno local; no publique secretos.

### Backend (PowerShell)

```powershell
Set-Location backend
.\mvnw.cmd spring-boot:run
```

Swagger: <http://localhost:8080/swagger-ui/index.html>

### Frontend (segunda terminal)

```powershell
Set-Location frontend
npm ci
$env:VITE_API_BASE_URL = 'http://localhost:8080/api/v1'
npm run dev
```

Use la URL local informada por Vite (habitualmente <http://127.0.0.1:5173/>).

## Arquitectura y despliegue

- [Arquitectura](docs/ARQUITECTURA.md)
- [Despliegue AWS](docs/DEPLIEGUE_AWS.md)
- [Primer administrador](docs/PRIMER_ADMIN.md)
- [Bitácora](docs/BITACORA_COMMITS.md)
- [Contribuciones](docs/CONTRIBUCIONES.md)

La integración de compras usa pagos simulados. El backend es quien determina precios, descuentos, total y stock. Las credenciales de base de datos, JWT y almacenamiento se configuran en variables de entorno y no forman parte de este repositorio.
