package cl.boostlevel.backend.controller;

import java.net.URI;
import java.util.List;
import java.util.UUID;
import cl.boostlevel.backend.dto.usuario.UsuarioAdminCreateRequest;
import cl.boostlevel.backend.dto.usuario.UsuarioAdminResponse;
import cl.boostlevel.backend.dto.EstadoActivoRequest;
import cl.boostlevel.backend.dto.usuario.UsuarioAdminUpdateRequest;
import cl.boostlevel.backend.dto.usuario.RestablecerPasswordRequest;
import cl.boostlevel.backend.exception.ApiError;
import cl.boostlevel.backend.service.UsuarioAdminService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin/usuarios")
@Tag(name = "Administración de usuarios", description = "Gestión protegida de perfiles y roles. Solo ADMIN puede acceder.")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('ADMIN')")
public class UsuarioAdminController {
	private final UsuarioAdminService usuarios;
	public UsuarioAdminController(UsuarioAdminService usuarios) { this.usuarios = usuarios; }

	@GetMapping
	@Operation(summary = "Listar usuarios")
	@ApiResponses({
		@ApiResponse(responseCode = "200", description = "Usuarios encontrados; nunca incluye contraseñas ni hashes"),
		@ApiResponse(responseCode = "401", description = "No autenticado o sesión inválida", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = "{\"timestamp\":\"2026-11-22T17:00:00Z\",\"status\":401,\"error\":\"Unauthorized\",\"message\":\"No autenticado o sesión inválida.\",\"path\":\"/api/v1/admin/usuarios\",\"campos\":{}}"))),
		@ApiResponse(responseCode = "403", description = "Requiere rol ADMIN", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = "{\"timestamp\":\"2026-11-22T17:00:00Z\",\"status\":403,\"error\":\"Forbidden\",\"message\":\"No tienes los permisos necesarios para acceder a este recurso.\",\"path\":\"/api/v1/admin/usuarios\",\"campos\":{}}"))) })
	public List<UsuarioAdminResponse> listar() { return usuarios.listar(); }

	@GetMapping("/{id}")
	@Operation(summary = "Obtener usuario por ID")
	@ApiResponses({
		@ApiResponse(responseCode = "200", description = "Usuario encontrado; nunca incluye contraseñas ni hashes"),
		@ApiResponse(responseCode = "401", description = "No autenticado o sesión inválida", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = "{\"timestamp\":\"2026-11-22T17:00:00Z\",\"status\":401,\"error\":\"Unauthorized\",\"message\":\"No autenticado o sesión inválida.\",\"path\":\"/api/v1/admin/usuarios/00000000-0000-0000-0000-000000000000\",\"campos\":{}}"))),
		@ApiResponse(responseCode = "403", description = "Requiere rol ADMIN", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = "{\"timestamp\":\"2026-11-22T17:00:00Z\",\"status\":403,\"error\":\"Forbidden\",\"message\":\"No tienes los permisos necesarios para acceder a este recurso.\",\"path\":\"/api/v1/admin/usuarios/00000000-0000-0000-0000-000000000000\",\"campos\":{}}"))),
		@ApiResponse(responseCode = "404", description = "Usuario no encontrado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = "{\"timestamp\":\"2026-11-22T17:00:00Z\",\"status\":404,\"error\":\"Not Found\",\"message\":\"Usuario no encontrado.\",\"path\":\"/api/v1/admin/usuarios/00000000-0000-0000-0000-000000000000\",\"campos\":{}}"))) })
	public UsuarioAdminResponse obtener(@Parameter(description = "UUID del usuario") @PathVariable UUID id) { return usuarios.obtener(id); }

	@PostMapping
	@Operation(summary = "Crear usuario y asignar rol", description = "Solo ADMIN puede asignar ADMIN, VENDEDOR o CLIENTE. La contraseña recibida se cifra con BCrypt y nunca se devuelve.")
	@ApiResponses({
		@ApiResponse(responseCode = "201", description = "Usuario creado"),
		@ApiResponse(responseCode = "400", description = "Campos, dominio de correo, RUN, edad o contraseña inválidos", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = "{\"timestamp\":\"2026-11-22T17:00:00Z\",\"status\":400,\"error\":\"Bad Request\",\"message\":\"La contraseña debe tener al menos 12 caracteres y no superar 72 bytes.\",\"path\":\"/api/v1/admin/usuarios\",\"campos\":{\"password\":\"Longitud no permitida.\"}}"))),
		@ApiResponse(responseCode = "401", description = "No autenticado o sesión inválida", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = "{\"timestamp\":\"2026-11-22T17:00:00Z\",\"status\":401,\"error\":\"Unauthorized\",\"message\":\"No autenticado o sesión inválida.\",\"path\":\"/api/v1/admin/usuarios\",\"campos\":{}}"))),
		@ApiResponse(responseCode = "403", description = "Requiere rol ADMIN", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = "{\"timestamp\":\"2026-11-22T17:00:00Z\",\"status\":403,\"error\":\"Forbidden\",\"message\":\"No tienes los permisos necesarios para acceder a este recurso.\",\"path\":\"/api/v1/admin/usuarios\",\"campos\":{}}"))),
		@ApiResponse(responseCode = "409", description = "Correo o RUN duplicado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = "{\"timestamp\":\"2026-11-22T17:00:00Z\",\"status\":409,\"error\":\"Conflict\",\"message\":\"El correo o RUN ya está registrado.\",\"path\":\"/api/v1/admin/usuarios\",\"campos\":{}}"))) })
	public ResponseEntity<UsuarioAdminResponse> crear(@Valid @RequestBody UsuarioAdminCreateRequest request) {
		var usuario = usuarios.crear(request);
		return ResponseEntity.created(URI.create("/api/v1/admin/usuarios/" + usuario.id())).body(usuario);
	}

	@PutMapping("/{id}")
	@Operation(summary = "Actualizar perfil y rol", description = "El RUN es inmutable. La reasignación de rol está restringida a esta operación ADMIN. No permite reactivar bajas lógicas.")
	@ApiResponses({
		@ApiResponse(responseCode = "200", description = "Usuario actualizado"),
		@ApiResponse(responseCode = "400", description = "Campos inválidos", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = "{\"timestamp\":\"2026-11-22T17:00:00Z\",\"status\":400,\"error\":\"Bad Request\",\"message\":\"El usuario debe tener al menos 18 años.\",\"path\":\"/api/v1/admin/usuarios/00000000-0000-0000-0000-000000000000\",\"campos\":{\"fechaNacimiento\":\"Debe tener 18 años o más.\"}}"))),
		@ApiResponse(responseCode = "401", description = "No autenticado o sesión inválida", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = "{\"timestamp\":\"2026-11-22T17:00:00Z\",\"status\":401,\"error\":\"Unauthorized\",\"message\":\"No autenticado o sesión inválida.\",\"path\":\"/api/v1/admin/usuarios/00000000-0000-0000-0000-000000000000\",\"campos\":{}}"))),
		@ApiResponse(responseCode = "403", description = "Requiere rol ADMIN", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = "{\"timestamp\":\"2026-11-22T17:00:00Z\",\"status\":403,\"error\":\"Forbidden\",\"message\":\"No tienes los permisos necesarios para acceder a este recurso.\",\"path\":\"/api/v1/admin/usuarios/00000000-0000-0000-0000-000000000000\",\"campos\":{}}"))),
		@ApiResponse(responseCode = "404", description = "Usuario no encontrado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = "{\"timestamp\":\"2026-11-22T17:00:00Z\",\"status\":404,\"error\":\"Not Found\",\"message\":\"Usuario no encontrado.\",\"path\":\"/api/v1/admin/usuarios/00000000-0000-0000-0000-000000000000\",\"campos\":{}}"))),
		@ApiResponse(responseCode = "409", description = "Correo duplicado o se intenta quitar el último ADMIN", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = "{\"timestamp\":\"2026-11-22T17:00:00Z\",\"status\":409,\"error\":\"Conflict\",\"message\":\"No se puede desactivar ni degradar al último ADMIN activo.\",\"path\":\"/api/v1/admin/usuarios/00000000-0000-0000-0000-000000000000\",\"campos\":{}}"))) })
	public UsuarioAdminResponse actualizar(@PathVariable UUID id, @Valid @RequestBody UsuarioAdminUpdateRequest request) {
		return usuarios.actualizar(id, request);
	}

	@PatchMapping("/{id}/password")
	@Operation(summary = "Restablecer contraseña de un usuario activo", description = "Solo ADMIN. No requiere ni revela la contraseña anterior. Aplica las reglas actuales de longitud, persiste únicamente BCrypt y revoca todas las sesiones y refresh tokens del usuario. No modifica perfil ni rol.")
	@ApiResponses({
		@ApiResponse(responseCode = "204", description = "Contraseña restablecida y todas las sesiones revocadas"),
		@ApiResponse(responseCode = "400", description = "La nueva contraseña no cumple la política", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = "{\"timestamp\":\"2026-11-22T17:00:00Z\",\"status\":400,\"error\":\"Bad Request\",\"message\":\"La contraseña debe tener al menos 12 caracteres y no superar 72 bytes.\",\"path\":\"/api/v1/admin/usuarios/00000000-0000-0000-0000-000000000000/password\",\"campos\":{\"nuevaPassword\":\"Longitud no permitida.\"}}"))),
		@ApiResponse(responseCode = "401", description = "No autenticado o sesión inválida", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = "{\"timestamp\":\"2026-11-22T17:00:00Z\",\"status\":401,\"error\":\"Unauthorized\",\"message\":\"No autenticado o sesión inválida.\",\"path\":\"/api/v1/admin/usuarios/00000000-0000-0000-0000-000000000000/password\",\"campos\":{}}"))),
		@ApiResponse(responseCode = "403", description = "Requiere rol ADMIN", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = "{\"timestamp\":\"2026-11-22T17:00:00Z\",\"status\":403,\"error\":\"Forbidden\",\"message\":\"No tienes los permisos necesarios para acceder a este recurso.\",\"path\":\"/api/v1/admin/usuarios/00000000-0000-0000-0000-000000000000/password\",\"campos\":{}}"))),
		@ApiResponse(responseCode = "404", description = "Usuario inexistente o inactivo", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = "{\"timestamp\":\"2026-11-22T17:00:00Z\",\"status\":404,\"error\":\"Not Found\",\"message\":\"Usuario activo no encontrado.\",\"path\":\"/api/v1/admin/usuarios/00000000-0000-0000-0000-000000000000/password\",\"campos\":{}}"))) })
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void restablecerPassword(@Parameter(description = "UUID del usuario") @PathVariable UUID id,
			@Valid @RequestBody RestablecerPasswordRequest request) {
		usuarios.restablecerPassword(id, request);
	}

	@DeleteMapping("/{id}")
	@Operation(summary = "Desactivar usuario y revocar sesiones", description = "Realiza una baja lógica y revoca todas las sesiones y refresh tokens del usuario. No permite desactivar al último ADMIN activo.")
	@ApiResponses({
		@ApiResponse(responseCode = "204", description = "Usuario desactivado; sesiones revocadas"),
		@ApiResponse(responseCode = "401", description = "No autenticado o sesión inválida", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = "{\"timestamp\":\"2026-11-22T17:00:00Z\",\"status\":401,\"error\":\"Unauthorized\",\"message\":\"No autenticado o sesión inválida.\",\"path\":\"/api/v1/admin/usuarios/00000000-0000-0000-0000-000000000000\",\"campos\":{}}"))),
		@ApiResponse(responseCode = "403", description = "Requiere rol ADMIN", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = "{\"timestamp\":\"2026-11-22T17:00:00Z\",\"status\":403,\"error\":\"Forbidden\",\"message\":\"No tienes los permisos necesarios para acceder a este recurso.\",\"path\":\"/api/v1/admin/usuarios/00000000-0000-0000-0000-000000000000\",\"campos\":{}}"))),
		@ApiResponse(responseCode = "404", description = "Usuario no encontrado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = "{\"timestamp\":\"2026-11-22T17:00:00Z\",\"status\":404,\"error\":\"Not Found\",\"message\":\"Usuario no encontrado.\",\"path\":\"/api/v1/admin/usuarios/00000000-0000-0000-0000-000000000000\",\"campos\":{}}"))),
		@ApiResponse(responseCode = "409", description = "No se puede desactivar al último ADMIN activo", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = "{\"timestamp\":\"2026-11-22T17:00:00Z\",\"status\":409,\"error\":\"Conflict\",\"message\":\"No se puede desactivar ni degradar al último ADMIN activo.\",\"path\":\"/api/v1/admin/usuarios/00000000-0000-0000-0000-000000000000\",\"campos\":{}}"))) })
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void desactivar(@Parameter(description = "UUID del usuario") @PathVariable UUID id,
			Authentication authentication) { usuarios.desactivar(id, authentication.getName()); }

	@PatchMapping("/{id}/estado")
	@Operation(summary = "Activar o desactivar usuario", description = "Baja lógica/reactivación. Desactivar revoca las sesiones; no permite auto desactivación ni dejar al sistema sin ADMIN activo.")
	@ApiResponses({
		@ApiResponse(responseCode = "200", description = "Estado actualizado; nunca incluye contraseña ni hash"),
		@ApiResponse(responseCode = "400", description = "Solicitud inválida", content = @Content(schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = "{\"status\":400,\"message\":\"La solicitud contiene datos inválidos.\",\"campos\":{}}"))),
		@ApiResponse(responseCode = "401", description = "No autenticado o sesión inválida", content = @Content(schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = "{\"status\":401,\"message\":\"No autenticado o sesión inválida.\",\"campos\":{}}"))),
		@ApiResponse(responseCode = "403", description = "Requiere rol ADMIN", content = @Content(schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = "{\"status\":403,\"message\":\"No tienes los permisos necesarios para acceder a este recurso.\",\"campos\":{}}"))),
		@ApiResponse(responseCode = "404", description = "Usuario no encontrado", content = @Content(schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = "{\"status\":404,\"message\":\"Usuario no encontrado.\",\"campos\":{}}"))),
		@ApiResponse(responseCode = "409", description = "Auto desactivación o último ADMIN activo", content = @Content(schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = "{\"status\":409,\"message\":\"No se puede desactivar ni degradar al último ADMIN activo.\",\"campos\":{}}")))
	})
	public UsuarioAdminResponse cambiarEstado(@PathVariable UUID id, @Valid @RequestBody EstadoActivoRequest request,
			Authentication authentication) {
		return usuarios.cambiarEstado(id, request.activo(), authentication.getName());
	}
}
