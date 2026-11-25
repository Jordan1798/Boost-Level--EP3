package cl.boostlevel.backend.controller;

import java.net.URI;
import java.util.List;

import cl.boostlevel.backend.dto.producto.ProductoRequest;
import cl.boostlevel.backend.dto.producto.ProductoResponse;
import cl.boostlevel.backend.dto.EstadoActivoRequest;
import cl.boostlevel.backend.service.ProductoService;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.access.prepost.PreAuthorize;
import cl.boostlevel.backend.exception.ApiError;

@RestController
@RequestMapping("/api/v1/productos")
@Tag(name = "Productos", description = "Consulta y administración de productos del catálogo.")
public class ProductoController {

	private final ProductoService productoService;

	public ProductoController(ProductoService productoService) {
		this.productoService = productoService;
	}

	@GetMapping
	@Operation(summary = "Listar productos activos")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Productos activos"),
			@ApiResponse(responseCode = "400", description = "El filtro categoríaId no corresponde a una categoría activa", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = "{\"timestamp\":\"2026-11-22T17:00:00Z\",\"status\":400,\"error\":\"Bad Request\",\"message\":\"Selecciona una categoría activa.\",\"path\":\"/api/v1/productos?categoriaId=cat-x\",\"campos\":{\"categoriaId\":\"La categoría no está activa.\"}}"))) })
	public List<ProductoResponse> listar(
			@Parameter(description = "Filtrar por identificador de categoría activa")
			@RequestParam(required = false) String categoriaId) {
		return productoService.listarActivos(categoriaId);
	}

	@GetMapping("/{id}")
	@Operation(summary = "Obtener un producto activo")
	@ApiResponses({ @ApiResponse(responseCode = "200", description = "Producto encontrado"),
			@ApiResponse(responseCode = "404", description = "Producto no encontrado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = "{\"timestamp\":\"2026-11-22T17:00:00Z\",\"status\":404,\"error\":\"Not Found\",\"message\":\"Producto no encontrado.\",\"path\":\"/api/v1/productos/AC002\",\"campos\":{}}"))) })
	public ProductoResponse obtener(@Parameter(description = "Código/identificador del producto") @PathVariable String id) {
		return productoService.obtenerActivo(id);
	}

	@PostMapping
	@PreAuthorize("hasRole('ADMIN')")
	@SecurityRequirement(name = "bearerAuth")
	@Operation(summary = "Crear producto")
	@ApiResponses({ @ApiResponse(responseCode = "201", description = "Producto creado"),
			@ApiResponse(responseCode = "400", description = "Datos inválidos", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = "{\"timestamp\":\"2026-11-22T17:00:00Z\",\"status\":400,\"error\":\"Bad Request\",\"message\":\"Revisa los campos enviados.\",\"path\":\"/api/v1/productos\",\"campos\":{\"precioOferta\":\"La oferta debe ser menor al precio base.\"}}"))),
			@ApiResponse(responseCode = "401", description = "No autenticado o sesión inválida", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = "{\"timestamp\":\"2026-11-22T17:00:00Z\",\"status\":401,\"error\":\"Unauthorized\",\"message\":\"No autenticado o sesión inválida.\",\"path\":\"/api/v1/productos\",\"campos\":{}}"))),
			@ApiResponse(responseCode = "403", description = "Permisos insuficientes", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = "{\"timestamp\":\"2026-11-22T17:00:00Z\",\"status\":403,\"error\":\"Forbidden\",\"message\":\"No tienes los permisos necesarios para acceder a este recurso.\",\"path\":\"/api/v1/productos\",\"campos\":{}}"))),
			@ApiResponse(responseCode = "409", description = "Código duplicado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = "{\"timestamp\":\"2026-11-22T17:00:00Z\",\"status\":409,\"error\":\"Conflict\",\"message\":\"Ya existe un producto con ese código.\",\"path\":\"/api/v1/productos\",\"campos\":{\"codigo\":\"El código ya existe.\"}}"))) })
	public ResponseEntity<ProductoResponse> crear(@Valid @RequestBody ProductoRequest request) {
		ProductoResponse producto = productoService.crear(request);
		return ResponseEntity.created(URI.create("/api/v1/productos/" + producto.id())).body(producto);
	}

	@PutMapping("/{id}")
	@PreAuthorize("hasRole('ADMIN')")
	@SecurityRequirement(name = "bearerAuth")
	@Operation(summary = "Actualizar producto")
	@ApiResponses({ @ApiResponse(responseCode = "200", description = "Producto actualizado"),
			@ApiResponse(responseCode = "400", description = "Datos inválidos o código inmutable distinto", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = "{\"timestamp\":\"2026-11-22T17:00:00Z\",\"status\":400,\"error\":\"Bad Request\",\"message\":\"El código de producto no se puede cambiar.\",\"path\":\"/api/v1/productos/AC002\",\"campos\":{\"codigo\":\"El código es inmutable.\"}}"))),
			@ApiResponse(responseCode = "401", description = "No autenticado o sesión inválida", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = "{\"timestamp\":\"2026-11-22T17:00:00Z\",\"status\":401,\"error\":\"Unauthorized\",\"message\":\"No autenticado o sesión inválida.\",\"path\":\"/api/v1/productos/AC002\",\"campos\":{}}"))),
			@ApiResponse(responseCode = "403", description = "Permisos insuficientes", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = "{\"timestamp\":\"2026-11-22T17:00:00Z\",\"status\":403,\"error\":\"Forbidden\",\"message\":\"No tienes los permisos necesarios para acceder a este recurso.\",\"path\":\"/api/v1/productos/AC002\",\"campos\":{}}"))),
			@ApiResponse(responseCode = "404", description = "Producto no encontrado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = "{\"timestamp\":\"2026-11-22T17:00:00Z\",\"status\":404,\"error\":\"Not Found\",\"message\":\"Producto no encontrado.\",\"path\":\"/api/v1/productos/AC002\",\"campos\":{}}"))) })
	public ProductoResponse actualizar(@PathVariable String id, @Valid @RequestBody ProductoRequest request) {
		return productoService.actualizar(id, request);
	}

	@DeleteMapping("/{id}")
	@PreAuthorize("hasRole('ADMIN')")
	@SecurityRequirement(name = "bearerAuth")
	@Operation(summary = "Desactivar producto (baja lógica)")
	@ApiResponses({ @ApiResponse(responseCode = "204", description = "Producto desactivado"),
			@ApiResponse(responseCode = "401", description = "No autenticado o sesión inválida", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = "{\"timestamp\":\"2026-11-22T17:00:00Z\",\"status\":401,\"error\":\"Unauthorized\",\"message\":\"No autenticado o sesión inválida.\",\"path\":\"/api/v1/productos/AC002\",\"campos\":{}}"))),
			@ApiResponse(responseCode = "403", description = "Permisos insuficientes", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = "{\"timestamp\":\"2026-11-22T17:00:00Z\",\"status\":403,\"error\":\"Forbidden\",\"message\":\"No tienes los permisos necesarios para acceder a este recurso.\",\"path\":\"/api/v1/productos/AC002\",\"campos\":{}}"))),
			@ApiResponse(responseCode = "404", description = "Producto no encontrado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = "{\"timestamp\":\"2026-11-22T17:00:00Z\",\"status\":404,\"error\":\"Not Found\",\"message\":\"Producto no encontrado.\",\"path\":\"/api/v1/productos/AC002\",\"campos\":{}}"))) })
	public ResponseEntity<Void> desactivar(@PathVariable String id) {
		productoService.desactivar(id);
		return ResponseEntity.noContent().build();
	}

	@PatchMapping("/{id}/estado")
	@PreAuthorize("hasRole('ADMIN')")
	@SecurityRequirement(name = "bearerAuth")
	@Operation(summary = "Activar o desactivar producto", description = "Cambia activo sin eliminar el registro ni su historial. Solo puede hacerlo ADMIN; para activar, la categoría también debe estar activa.")
	@ApiResponses({
		@ApiResponse(responseCode = "200", description = "Estado actualizado"),
		@ApiResponse(responseCode = "400", description = "Solicitud inválida", content = @Content(schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = "{\"status\":400,\"message\":\"La solicitud contiene datos inválidos.\",\"campos\":{}}"))),
		@ApiResponse(responseCode = "401", description = "No autenticado o sesión inválida", content = @Content(schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = "{\"status\":401,\"message\":\"No autenticado o sesión inválida.\",\"campos\":{}}"))),
		@ApiResponse(responseCode = "403", description = "Requiere rol ADMIN", content = @Content(schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = "{\"status\":403,\"message\":\"No tienes los permisos necesarios para acceder a este recurso.\",\"campos\":{}}"))),
		@ApiResponse(responseCode = "404", description = "Producto no encontrado", content = @Content(schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = "{\"status\":404,\"message\":\"Producto no encontrado.\",\"campos\":{}}"))),
		@ApiResponse(responseCode = "409", description = "La categoría del producto está inactiva", content = @Content(schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = "{\"status\":409,\"message\":\"No se puede activar el producto porque su categoría está inactiva.\",\"campos\":{}}")))
	})
	public ProductoResponse cambiarEstado(@PathVariable String id, @jakarta.validation.Valid @RequestBody EstadoActivoRequest request) {
		return productoService.cambiarEstado(id, request.activo());
	}
}
