package cl.boostlevel.backend.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(info = @Info(
		title = "Boost Level API",
		version = "v1",
		description = "API REST de Boost Level. El access token JWT dura 15 minutos. El refresh token opaco dura hasta 7 días, es de un solo uso y se rota al renovar: el anterior queda revocado. El cierre de sesión revoca la sesión completa y bloquea inmediatamente sus access y refresh tokens. Los roles vigentes se consultan en el servidor."))
@SecurityScheme(name = "bearerAuth", type = SecuritySchemeType.HTTP, scheme = "bearer", bearerFormat = "JWT")
public class OpenApiConfig {
}
