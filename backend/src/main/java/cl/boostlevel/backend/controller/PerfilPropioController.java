package cl.boostlevel.backend.controller;

import cl.boostlevel.backend.dto.usuario.PerfilPropioRequest;
import cl.boostlevel.backend.dto.usuario.PerfilPropioResponse;
import cl.boostlevel.backend.exception.ApiError;
import cl.boostlevel.backend.service.PerfilPropioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth/perfil")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Perfil propio", description = "Consulta y actualiza únicamente datos personales del usuario autenticado.")
public class PerfilPropioController {
	private final PerfilPropioService perfiles;
	public PerfilPropioController(PerfilPropioService perfiles) { this.perfiles = perfiles; }

	@GetMapping
	@Operation(summary = "Consultar mi perfil", description = "La identidad se obtiene del JWT; no acepta identificadores de usuario.")
	@ApiResponses({
		@ApiResponse(responseCode = "200", description = "Perfil propio"),
		@ApiResponse(responseCode = "401", description = "No autenticado o sesión inválida", content = @Content(schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = "{\"status\":401,\"message\":\"No autenticado o sesión inválida.\",\"campos\":{}}")))
	})
	public PerfilPropioResponse obtener(@AuthenticationPrincipal Jwt jwt) { return perfiles.obtener(jwt.getSubject()); }

	@PutMapping
	@Operation(summary = "Actualizar mis datos personales", description = "Permite editar nombre, apellidos y dirección. Correo, RUN, rol y estado no son modificables por esta operación.")
	@ApiResponses({
		@ApiResponse(responseCode = "200", description = "Perfil actualizado"),
		@ApiResponse(responseCode = "400", description = "Datos inválidos", content = @Content(schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = "{\"status\":400,\"message\":\"Revisa los campos enviados.\",\"campos\":{\"nombre\":\"no debe estar vacío\"}}"))),
		@ApiResponse(responseCode = "401", description = "No autenticado o sesión inválida", content = @Content(schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = "{\"status\":401,\"message\":\"No autenticado o sesión inválida.\",\"campos\":{}}")))
	})
	public PerfilPropioResponse actualizar(@AuthenticationPrincipal Jwt jwt,
			@Valid @RequestBody PerfilPropioRequest request) {
		return perfiles.actualizar(jwt.getSubject(), request);
	}
}
