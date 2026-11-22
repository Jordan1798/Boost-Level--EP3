package cl.boostlevel.backend.controller;

import java.util.List;

import cl.boostlevel.backend.dto.categoria.CategoriaResponse;
import cl.boostlevel.backend.dto.producto.ProductoResponse;
import cl.boostlevel.backend.service.CategoriaService;
import cl.boostlevel.backend.service.ProductoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import cl.boostlevel.backend.exception.ApiError;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.access.prepost.PreAuthorize;

@RestController
@RequestMapping("/api/v1/admin")
@Tag(name = "Administración del catálogo", description = "Incluye productos y categorías dados de baja.")
@SecurityRequirement(name = "bearerAuth")
public class CatalogoAdministracionController {

	private final CategoriaService categoriaService;
	private final ProductoService productoService;

	public CatalogoAdministracionController(CategoriaService categoriaService, ProductoService productoService) {
		this.categoriaService = categoriaService;
		this.productoService = productoService;
	}

	@GetMapping("/categorias")
	@PreAuthorize("hasRole('ADMIN')")
	@Operation(summary = "Listar todas las categorías para administración")
	@ApiResponses({ @ApiResponse(responseCode = "200", description = "Categorías activas e inactivas"),
			@ApiResponse(responseCode = "401", description = "No autenticado o sesión inválida", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = "{\"timestamp\":\"2026-11-22T17:00:00Z\",\"status\":401,\"error\":\"Unauthorized\",\"message\":\"No autenticado o sesión inválida.\",\"path\":\"/api/v1/admin/categorias\",\"campos\":{}}"))),
			@ApiResponse(responseCode = "403", description = "Requiere rol ADMIN o VENDEDOR", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = "{\"timestamp\":\"2026-11-22T17:00:00Z\",\"status\":403,\"error\":\"Forbidden\",\"message\":\"No tienes los permisos necesarios para acceder a este recurso.\",\"path\":\"/api/v1/admin/categorias\",\"campos\":{}}"))) })
	public List<CategoriaResponse> listarCategorias() {
		return categoriaService.listarTodasParaAdministracion();
	}

	@GetMapping("/productos")
	@Operation(summary = "Listar todos los productos para administración")
	@ApiResponses({ @ApiResponse(responseCode = "200", description = "Productos activos e inactivos"),
			@ApiResponse(responseCode = "401", description = "No autenticado o sesión inválida", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = "{\"timestamp\":\"2026-11-22T17:00:00Z\",\"status\":401,\"error\":\"Unauthorized\",\"message\":\"No autenticado o sesión inválida.\",\"path\":\"/api/v1/admin/productos\",\"campos\":{}}"))),
			@ApiResponse(responseCode = "403", description = "Requiere rol ADMIN o VENDEDOR", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = "{\"timestamp\":\"2026-11-22T17:00:00Z\",\"status\":403,\"error\":\"Forbidden\",\"message\":\"No tienes los permisos necesarios para acceder a este recurso.\",\"path\":\"/api/v1/admin/productos\",\"campos\":{}}"))) })
	public List<ProductoResponse> listarProductos() {
		return productoService.listarTodosParaAdministracion();
	}
}
