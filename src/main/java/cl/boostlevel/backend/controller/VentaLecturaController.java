package cl.boostlevel.backend.controller;

import java.util.List;
import java.util.UUID;
import cl.boostlevel.backend.dto.venta.VentaResponse;
import cl.boostlevel.backend.exception.ApiError;
import cl.boostlevel.backend.service.VentaLecturaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin/ventas")
@Tag(name = "Ventas", description = "Consulta de ventas confirmadas; solo lectura para ADMIN y VENDEDOR.")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasAnyRole('ADMIN', 'VENDEDOR')")
public class VentaLecturaController {
	private final VentaLecturaService ventas;
	public VentaLecturaController(VentaLecturaService ventas) { this.ventas = ventas; }

	@GetMapping
	@Operation(summary = "Listar ventas confirmadas")
	@ApiResponses({
		@ApiResponse(responseCode = "200", description = "Ventas confirmadas con sus detalles"),
		@ApiResponse(responseCode = "401", description = "No autenticado o sesión inválida", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = "{\"timestamp\":\"2026-11-22T17:00:00Z\",\"status\":401,\"error\":\"Unauthorized\",\"message\":\"No autenticado o sesión inválida.\",\"path\":\"/api/v1/admin/ventas\",\"campos\":{}}"))),
		@ApiResponse(responseCode = "403", description = "Requiere rol ADMIN o VENDEDOR", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = "{\"timestamp\":\"2026-11-22T17:00:00Z\",\"status\":403,\"error\":\"Forbidden\",\"message\":\"No tienes los permisos necesarios para acceder a este recurso.\",\"path\":\"/api/v1/admin/ventas\",\"campos\":{}}"))) })
	public List<VentaResponse> listar() { return ventas.listar(); }

	@GetMapping("/{id}")
	@Operation(summary = "Obtener detalle de una venta confirmada")
	@ApiResponses({
		@ApiResponse(responseCode = "200", description = "Venta y líneas de detalle encontradas"),
		@ApiResponse(responseCode = "401", description = "No autenticado o sesión inválida", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = "{\"timestamp\":\"2026-11-22T17:00:00Z\",\"status\":401,\"error\":\"Unauthorized\",\"message\":\"No autenticado o sesión inválida.\",\"path\":\"/api/v1/admin/ventas/00000000-0000-0000-0000-000000000000\",\"campos\":{}}"))),
		@ApiResponse(responseCode = "403", description = "Requiere rol ADMIN o VENDEDOR", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = "{\"timestamp\":\"2026-11-22T17:00:00Z\",\"status\":403,\"error\":\"Forbidden\",\"message\":\"No tienes los permisos necesarios para acceder a este recurso.\",\"path\":\"/api/v1/admin/ventas/00000000-0000-0000-0000-000000000000\",\"campos\":{}}"))),
		@ApiResponse(responseCode = "404", description = "Venta no encontrada", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = "{\"timestamp\":\"2026-11-22T17:00:00Z\",\"status\":404,\"error\":\"Not Found\",\"message\":\"Venta no encontrada.\",\"path\":\"/api/v1/admin/ventas/00000000-0000-0000-0000-000000000000\",\"campos\":{}}"))) })
	public VentaResponse obtener(@Parameter(description = "UUID de la venta") @PathVariable UUID id) {
		return ventas.obtener(id);
	}
}
