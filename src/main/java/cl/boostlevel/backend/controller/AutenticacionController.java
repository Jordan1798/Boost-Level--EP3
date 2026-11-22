package cl.boostlevel.backend.controller;

import java.util.Map;
import java.util.UUID;
import cl.boostlevel.backend.dto.auth.AuthResponse;
import cl.boostlevel.backend.dto.auth.LoginRequest;
import cl.boostlevel.backend.dto.auth.RefreshRequest;
import cl.boostlevel.backend.dto.auth.RegistroRequest;
import cl.boostlevel.backend.dto.auth.CambioPasswordRequest;
import cl.boostlevel.backend.security.JwtUserConverter;
import cl.boostlevel.backend.service.AutenticacionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import cl.boostlevel.backend.exception.ApiError;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Autenticación")
public class AutenticacionController {
	private final AutenticacionService auth;
	public AutenticacionController(AutenticacionService auth) { this.auth = auth; }

	@PostMapping("/registro")
	@ResponseStatus(HttpStatus.CREATED)
	@Operation(summary = "Registrar cliente y comenzar sesión", description = "Crea siempre un usuario CLIENTE. La respuesta incluye un JWT de acceso de 15 minutos y un refresh token opaco de un solo uso, válido hasta 7 días.")
	@ApiResponses({ @ApiResponse(responseCode = "201", description = "Cliente registrado y sesión iniciada"),
			@ApiResponse(responseCode = "400", description = "Solicitud inválida o no cumple las reglas de registro", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = "{\"timestamp\":\"2026-11-22T17:00:00Z\",\"status\":400,\"error\":\"Bad Request\",\"message\":\"Revisa los campos enviados.\",\"path\":\"/api/v1/auth/registro\",\"campos\":{\"correo\":\"El correo debe pertenecer a un dominio permitido.\"}}"))),
			@ApiResponse(responseCode = "409", description = "Correo o RUN ya registrado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = "{\"timestamp\":\"2026-11-22T17:00:00Z\",\"status\":409,\"error\":\"Conflict\",\"message\":\"El correo o RUN ya está registrado.\",\"path\":\"/api/v1/auth/registro\",\"campos\":{}}"))) })
	public AuthResponse registrar(@Valid @RequestBody RegistroRequest request) { return auth.registrar(request); }

	@PostMapping("/login")
	@Operation(summary = "Iniciar sesión", description = "Valida las credenciales y emite un JWT de acceso por 15 minutos junto con un refresh token de un solo uso por hasta 7 días.")
	@ApiResponses({ @ApiResponse(responseCode = "200", description = "Sesión iniciada"),
			@ApiResponse(responseCode = "400", description = "Formato de solicitud inválido", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = "{\"timestamp\":\"2026-11-22T17:00:00Z\",\"status\":400,\"error\":\"Bad Request\",\"message\":\"Revisa los campos enviados.\",\"path\":\"/api/v1/auth/login\",\"campos\":{\"correo\":\"debe ser una dirección de correo válida\"}}"))),
			@ApiResponse(responseCode = "401", description = "Credenciales incorrectas", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = "{\"timestamp\":\"2026-11-22T17:00:00Z\",\"status\":401,\"error\":\"Unauthorized\",\"message\":\"Correo o contraseña incorrectos.\",\"path\":\"/api/v1/auth/login\",\"campos\":{}}"))) })
	public AuthResponse login(@Valid @RequestBody LoginRequest request) { return auth.iniciar(request); }

	@PostMapping("/refresh")
	@Operation(summary = "Rotar refresh token y emitir nuevo JWT", description = "Consume el refresh token actual, lo revoca y emite uno nuevo junto con otro JWT de acceso. El refresh token se almacena en el servidor únicamente como hash SHA-256.")
	@ApiResponses({ @ApiResponse(responseCode = "200", description = "Tokens renovados; el refresh token anterior queda revocado"),
			@ApiResponse(responseCode = "400", description = "Solicitud inválida", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = "{\"timestamp\":\"2026-11-22T17:00:00Z\",\"status\":400,\"error\":\"Bad Request\",\"message\":\"Revisa los campos enviados.\",\"path\":\"/api/v1/auth/refresh\",\"campos\":{\"refreshToken\":\"no debe estar vacío\"}}"))),
			@ApiResponse(responseCode = "401", description = "Refresh token inválido, usado, expirado o revocado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = "{\"timestamp\":\"2026-11-22T17:00:00Z\",\"status\":401,\"error\":\"Unauthorized\",\"message\":\"Refresh token inválido o expirado.\",\"path\":\"/api/v1/auth/refresh\",\"campos\":{}}"))) })
	public AuthResponse refresh(@Valid @RequestBody RefreshRequest request) { return auth.refrescar(request.refreshToken()); }

	@PostMapping("/logout")
	@SecurityRequirement(name = "bearerAuth")
	@Operation(summary = "Revocar la sesión y sus tokens", description = "Revoca la sesión actual. Desde ese momento dejan de aceptarse todos sus access tokens y refresh tokens, incluso si el JWT de acceso aún no expiró.")
	@ApiResponses({ @ApiResponse(responseCode = "200", description = "Sesión revocada"),
			@ApiResponse(responseCode = "401", description = "JWT ausente, inválido, expirado o sesión revocada", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = "{\"timestamp\":\"2026-11-22T17:00:00Z\",\"status\":401,\"error\":\"Unauthorized\",\"message\":\"No autenticado o sesión inválida.\",\"path\":\"/api/v1/auth/logout\",\"campos\":{}}"))) })
	public Map<String, String> logout(@org.springframework.security.core.annotation.AuthenticationPrincipal Jwt jwt) {
		auth.cerrar(UUID.fromString(jwt.getClaimAsString("sid")), jwt.getSubject());
		return Map.of("mensaje", "Sesión cerrada correctamente.");
	}

	@PatchMapping("/password")
	@SecurityRequirement(name = "bearerAuth")
	@Operation(summary = "Cambiar la contraseña propia", description = "Disponible para cualquier usuario autenticado. Verifica la contraseña actual con BCrypt, aplica las reglas comunes de contraseña y revoca todas las sesiones, incluida la utilizada aquí. Inicia sesión nuevamente después del cambio.")
	@ApiResponses({
		@ApiResponse(responseCode = "204", description = "Contraseña cambiada; todas las sesiones quedaron revocadas"),
		@ApiResponse(responseCode = "400", description = "Contraseña actual incorrecta, nueva contraseña inválida o confirmación distinta", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = "{\"timestamp\":\"2026-11-22T17:00:00Z\",\"status\":400,\"error\":\"Bad Request\",\"message\":\"La contraseña actual es incorrecta.\",\"path\":\"/api/v1/auth/password\",\"campos\":{\"passwordActual\":\"No coincide con la contraseña vigente.\"}}"))),
		@ApiResponse(responseCode = "401", description = "No autenticado o sesión inválida", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = "{\"timestamp\":\"2026-11-22T17:00:00Z\",\"status\":401,\"error\":\"Unauthorized\",\"message\":\"No autenticado o sesión inválida.\",\"path\":\"/api/v1/auth/password\",\"campos\":{}}"))) })
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void cambiarPassword(@org.springframework.security.core.annotation.AuthenticationPrincipal Jwt jwt,
			@Valid @RequestBody CambioPasswordRequest request) {
		auth.cambiarPassword(jwt.getSubject(), request);
	}
}
