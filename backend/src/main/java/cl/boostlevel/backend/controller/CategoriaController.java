package cl.boostlevel.backend.controller;

import java.net.URI;
import java.util.List;

import cl.boostlevel.backend.dto.categoria.CategoriaRequest;
import cl.boostlevel.backend.dto.categoria.CategoriaResponse;
import cl.boostlevel.backend.dto.EstadoActivoRequest;
import cl.boostlevel.backend.service.CategoriaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.access.prepost.PreAuthorize;
import cl.boostlevel.backend.exception.ApiError;

@RestController
@RequestMapping("/api/v1/categorias")
@Tag(name = "Categorías", description = "Consulta y administración de categorías del catálogo.")
public class CategoriaController {

	private final CategoriaService categoriaService;

	public CategoriaController(CategoriaService categoriaService) {
		this.categoriaService = categoriaService;
	}

	@GetMapping
	@Operation(summary = "Listar categorías activas")
	@ApiResponse(responseCode = "200", description = "Categorías activas")
	public List<CategoriaResponse> listar() {
		return categoriaService.listarActivas();
	}

	@GetMapping("/{id}")
	@Operation(summary = "Obtener una categoría activa")
	@ApiResponses({ @ApiResponse(responseCode = "200", description = "Categoría encontrada"),
			@ApiResponse(responseCode = "404", description = "Categoría no encontrada", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = "{\"timestamp\":\"2026-11-22T17:00:00Z\",\"status\":404,\"error\":\"Not Found\",\"message\":\"Categoría no encontrada.\",\"path\":\"/api/v1/categorias/cat-3\",\"campos\":{}}"))) })
	public CategoriaResponse obtener(@Parameter(description = "Identificador de categoría") @PathVariable String id) {
		return categoriaService.obtenerActiva(id);
	}

	@PostMapping
	@PreAuthorize("hasRole('ADMIN')")
	@SecurityRequirement(name = "bearerAuth")
	@Operation(summary = "Crear categoría")
	@ApiResponses({ @ApiResponse(responseCode = "201", description = "Categoría creada"),
			@ApiResponse(responseCode = "400", description = "Datos inválidos", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = "{\"timestamp\":\"2026-11-22T17:00:00Z\",\"status\":400,\"error\":\"Bad Request\",\"message\":\"Revisa los campos enviados.\",\"path\":\"/api/v1/categorias\",\"campos\":{\"nombre\":\"no debe estar vacío\"}}"))),
			@ApiResponse(responseCode = "401", description = "No autenticado o sesión inválida", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = "{\"timestamp\":\"2026-11-22T17:00:00Z\",\"status\":401,\"error\":\"Unauthorized\",\"message\":\"No autenticado o sesión inválida.\",\"path\":\"/api/v1/categorias\",\"campos\":{}}"))),
			@ApiResponse(responseCode = "403", description = "Permisos insuficientes", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = "{\"timestamp\":\"2026-11-22T17:00:00Z\",\"status\":403,\"error\":\"Forbidden\",\"message\":\"No tienes los permisos necesarios para acceder a este recurso.\",\"path\":\"/api/v1/categorias\",\"campos\":{}}"))),
			@ApiResponse(responseCode = "409", description = "Nombre duplicado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = "{\"timestamp\":\"2026-11-22T17:00:00Z\",\"status\":409,\"error\":\"Conflict\",\"message\":\"Ya existe una categoría con ese nombre.\",\"path\":\"/api/v1/categorias\",\"campos\":{\"nombre\":\"La categoría ya existe.\"}}"))) })
	public ResponseEntity<CategoriaResponse> crear(@Valid @RequestBody CategoriaRequest request) {
		CategoriaResponse categoria = categoriaService.crear(request);
		return ResponseEntity.created(URI.create("/api/v1/categorias/" + categoria.id())).body(categoria);
	}

	@PutMapping("/{id}")
	@PreAuthorize("hasRole('ADMIN')")
	@SecurityRequirement(name = "bearerAuth")
	@Operation(summary = "Actualizar nombre de categoría")
	@ApiResponses({ @ApiResponse(responseCode = "200", description = "Categoría actualizada"),
			@ApiResponse(responseCode = "400", description = "Datos inválidos", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = "{\"timestamp\":\"2026-11-22T17:00:00Z\",\"status\":400,\"error\":\"Bad Request\",\"message\":\"Revisa los campos enviados.\",\"path\":\"/api/v1/categorias/cat-3\",\"campos\":{\"nombre\":\"no debe estar vacío\"}}"))),
			@ApiResponse(responseCode = "401", description = "No autenticado o sesión inválida", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = "{\"timestamp\":\"2026-11-22T17:00:00Z\",\"status\":401,\"error\":\"Unauthorized\",\"message\":\"No autenticado o sesión inválida.\",\"path\":\"/api/v1/categorias/cat-3\",\"campos\":{}}"))),
			@ApiResponse(responseCode = "403", description = "Permisos insuficientes", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = "{\"timestamp\":\"2026-11-22T17:00:00Z\",\"status\":403,\"error\":\"Forbidden\",\"message\":\"No tienes los permisos necesarios para acceder a este recurso.\",\"path\":\"/api/v1/categorias/cat-3\",\"campos\":{}}"))),
			@ApiResponse(responseCode = "404", description = "Categoría no encontrada", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = "{\"timestamp\":\"2026-11-22T17:00:00Z\",\"status\":404,\"error\":\"Not Found\",\"message\":\"Categoría no encontrada.\",\"path\":\"/api/v1/categorias/cat-3\",\"campos\":{}}"))),
			@ApiResponse(responseCode = "409", description = "Nombre duplicado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = "{\"timestamp\":\"2026-11-22T17:00:00Z\",\"status\":409,\"error\":\"Conflict\",\"message\":\"Ya existe una categoría con ese nombre.\",\"path\":\"/api/v1/categorias/cat-3\",\"campos\":{\"nombre\":\"La categoría ya existe.\"}}"))) })
	public CategoriaResponse actualizar(@PathVariable String id, @Valid @RequestBody CategoriaRequest request) {
		return categoriaService.actualizar(id, request);
	}

	@DeleteMapping("/{id}")
	@PreAuthorize("hasRole('ADMIN')")
	@SecurityRequirement(name = "bearerAuth")
	@Operation(summary = "Desactivar categoría (baja lógica)")
	@ApiResponses({ @ApiResponse(responseCode = "204", description = "Categoría desactivada"),
			@ApiResponse(responseCode = "401", description = "No autenticado o sesión inválida", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = "{\"timestamp\":\"2026-11-22T17:00:00Z\",\"status\":401,\"error\":\"Unauthorized\",\"message\":\"No autenticado o sesión inválida.\",\"path\":\"/api/v1/categorias/cat-3\",\"campos\":{}}"))),
			@ApiResponse(responseCode = "403", description = "Permisos insuficientes", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = "{\"timestamp\":\"2026-11-22T17:00:00Z\",\"status\":403,\"error\":\"Forbidden\",\"message\":\"No tienes los permisos necesarios para acceder a este recurso.\",\"path\":\"/api/v1/categorias/cat-3\",\"campos\":{}}"))),
			@ApiResponse(responseCode = "404", description = "Categoría no encontrada", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = "{\"timestamp\":\"2026-11-22T17:00:00Z\",\"status\":404,\"error\":\"Not Found\",\"message\":\"Categoría no encontrada.\",\"path\":\"/api/v1/categorias/cat-3\",\"campos\":{}}"))),
			@ApiResponse(responseCode = "409", description = "La categoría mantiene productos activos", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = "{\"timestamp\":\"2026-11-22T17:00:00Z\",\"status\":409,\"error\":\"Conflict\",\"message\":\"La categoría tiene productos activos. Reasígnalos antes de desactivarla.\",\"path\":\"/api/v1/categorias/cat-3\",\"campos\":{}}"))) })
	public ResponseEntity<Void> desactivar(@PathVariable String id) {
		categoriaService.desactivar(id);
		return ResponseEntity.noContent().build();
	}

	@PatchMapping("/{id}/estado")
	@PreAuthorize("hasRole('ADMIN')")
	@SecurityRequirement(name = "bearerAuth")
	@Operation(summary = "Activar o desactivar categoría", description = "Mantiene la categoría y sus relaciones. Solo ADMIN puede cambiar el estado; no se desactiva si conserva productos activos.")
	@ApiResponses({
		@ApiResponse(responseCode = "200", description = "Estado actualizado"),
		@ApiResponse(responseCode = "400", description = "Solicitud inválida", content = @Content(schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = "{\"status\":400,\"message\":\"La solicitud contiene datos inválidos.\",\"campos\":{}}"))),
		@ApiResponse(responseCode = "401", description = "No autenticado o sesión inválida", content = @Content(schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = "{\"status\":401,\"message\":\"No autenticado o sesión inválida.\",\"campos\":{}}"))),
		@ApiResponse(responseCode = "403", description = "Requiere rol ADMIN", content = @Content(schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = "{\"status\":403,\"message\":\"No tienes los permisos necesarios para acceder a este recurso.\",\"campos\":{}}"))),
		@ApiResponse(responseCode = "404", description = "Categoría no encontrada", content = @Content(schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = "{\"status\":404,\"message\":\"Categoría no encontrada.\",\"campos\":{}}"))),
		@ApiResponse(responseCode = "409", description = "La categoría conserva productos activos", content = @Content(schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = "{\"status\":409,\"message\":\"La categoría tiene productos activos. Reasígnalos o desactívalos antes de desactivarla.\",\"campos\":{}}")))
	})
	public CategoriaResponse cambiarEstado(@PathVariable String id, @Valid @RequestBody EstadoActivoRequest request) {
		return categoriaService.cambiarEstado(id, request.activo());
	}
}
