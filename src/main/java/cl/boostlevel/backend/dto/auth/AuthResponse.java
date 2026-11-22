package cl.boostlevel.backend.dto.auth;
import java.time.Instant;
import java.util.UUID;
import cl.boostlevel.backend.model.RolUsuario;
import io.swagger.v3.oas.annotations.media.Schema;

public record AuthResponse(
		@Schema(description = "JWT firmado HS256 para usar como Bearer. Vigencia: 15 minutos.") String accessToken,
		@Schema(example = "Bearer") String tokenType,
		@Schema(description = "Token opaco de un solo uso. Vigencia máxima: 7 días; se entrega uno nuevo al rotarlo.") String refreshToken,
		@Schema(description = "Fecha y hora de expiración del access token") Instant accessTokenExpiresAt,
		UUID id, String correo, String nombre, RolUsuario rol) { }
