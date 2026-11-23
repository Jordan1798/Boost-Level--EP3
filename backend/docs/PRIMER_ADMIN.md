# Provisionar el primer administrador

El registro público siempre asigna el rol `CLIENTE`. Para la instalación inicial existe un provisionador de una sola ejecución, desactivado por defecto. Solo crea un `ADMIN` si la base todavía no contiene uno activo. La contraseña se cifra con BCrypt y no se imprime en logs.

Actívalo de forma temporal en el entorno del proceso con `BOOSTLEVEL_BOOTSTRAP_ADMIN_ENABLED=true`. `application.properties` asigna esa variable a `boostlevel.bootstrap-admin.enabled`, que es la propiedad que evalúa `@ConditionalOnProperty`. Define además estas variables de entorno antes de iniciar la aplicación:

- `BOOTSTRAP_ADMIN_RUN`
- `BOOTSTRAP_ADMIN_NOMBRE`
- `BOOTSTRAP_ADMIN_APELLIDOS`
- `BOOTSTRAP_ADMIN_CORREO`
- `BOOTSTRAP_ADMIN_FECHA_NACIMIENTO` (formato `AAAA-MM-DD`)
- `BOOTSTRAP_ADMIN_REGION`
- `BOOTSTRAP_ADMIN_COMUNA`
- `BOOTSTRAP_ADMIN_DIRECCION`
- `BOOTSTRAP_ADMIN_PASSWORD` (al menos 12 caracteres; máximo 72 bytes UTF-8)

El correo debe usar uno de los dominios admitidos por el modelo (`duoc.cl`, `profesor.duoc.cl` o `gmail.com`), el RUN debe cumplir el formato del ERS y la persona debe tener al menos 18 años. La clave de sesión JWT (`JWT_SECRET`) y la contraseña de base de datos (`DB_PASSWORD`) también deben estar disponibles por variables de entorno.

Tras confirmar en el log que el primer administrador se provisionó, desactiva `BOOSTLEVEL_BOOTSTRAP_ADMIN_ENABLED` y elimina las variables `BOOTSTRAP_ADMIN_*` del entorno del proceso. Si ya hay un administrador activo, el provisionador no crea ni modifica cuentas.

No se agrega ninguna contraseña predeterminada ni credencial al repositorio. No se ejecuta ninguna migración de base de datos mediante este mecanismo.
