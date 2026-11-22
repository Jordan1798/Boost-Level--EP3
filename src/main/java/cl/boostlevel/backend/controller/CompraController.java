package cl.boostlevel.backend.controller;

import java.util.List;
import java.util.UUID;
import cl.boostlevel.backend.dto.compra.CompraRequest;
import cl.boostlevel.backend.dto.venta.VentaResponse;
import cl.boostlevel.backend.exception.ApiError;
import cl.boostlevel.backend.service.CompraService;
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
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/compras")
@Tag(name = "Compras y boletas", description = "Checkout simulado para invitados y clientes autenticados. No recibe datos de tarjeta.")
public class CompraController {
	private final CompraService compras;
	public CompraController(CompraService compras) { this.compras = compras; }

	@PostMapping
	@Operation(summary = "Confirmar una compra simulada", description = "El servidor vuelve a validar productos, stock y precios vigentes, calcula subtotal, descuento institucional (si corresponde), costo de entrega (cero en EP2) y total. El precioUnitarioConfirmado solo detecta cambios desde el resumen: nunca se usa para calcular el cobro. Con resultado rechazado responde 402 sin crear boleta ni descontar inventario. Repetir intentoId y payload devuelve la boleta existente sin volver a descontar stock.", requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true, content = @Content(schema = @Schema(implementation = CompraRequest.class), examples = @ExampleObject(value = "{\"intentoId\":\"checkout-8d3409c4\",\"items\":[{\"productoId\":\"AC001\",\"cantidad\":2,\"precioUnitarioConfirmado\":29990}],\"contacto\":{\"nombre\":\"Alex\",\"apellidos\":\"Comprador\",\"correo\":\"alex@gmail.com\"},\"entrega\":{\"modalidad\":\"RETIRO\"},\"resultadoSimulado\":\"aceptado\"}"))))
	@ApiResponses({
		@ApiResponse(responseCode = "201", description = "Compra aprobada; se creó boleta y se descontó el stock"),
		@ApiResponse(responseCode = "200", description = "Reintento idempotente; devuelve la misma boleta"),
		@ApiResponse(responseCode = "400", description = "Datos, cantidades, correo de contacto, modalidad o líneas duplicadas inválidas", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = "{\"timestamp\":\"2026-11-22T17:00:00Z\",\"status\":400,\"error\":\"Bad Request\",\"message\":\"Revisa los campos enviados.\",\"path\":\"/api/v1/compras\",\"campos\":{\"items[0].cantidad\":\"debe ser mayor que 0\"}}"))),
		@ApiResponse(responseCode = "401", description = "JWT inválido o sesión revocada", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = "{\"timestamp\":\"2026-11-22T17:00:00Z\",\"status\":401,\"error\":\"Unauthorized\",\"message\":\"No autenticado o sesión inválida.\",\"path\":\"/api/v1/compras\",\"campos\":{}}"))),
		@ApiResponse(responseCode = "402", description = "Pago de demostración rechazado; no se generó boleta ni se descontó stock", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = "{\"timestamp\":\"2026-11-22T17:00:00Z\",\"status\":402,\"error\":\"Payment Required\",\"message\":\"El pago de demostración fue rechazado. No se generó la boleta ni se descontó stock.\",\"path\":\"/api/v1/compras\",\"campos\":{}}"))),
		@ApiResponse(responseCode = "403", description = "Solo se permite comprar como invitado o CLIENTE; ADMIN y VENDEDOR no compran con esta operación", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = "{\"timestamp\":\"2026-11-22T17:00:00Z\",\"status\":403,\"error\":\"Forbidden\",\"message\":\"Solo un usuario CLIENTE puede realizar compras.\",\"path\":\"/api/v1/compras\",\"campos\":{}}"))),
		@ApiResponse(responseCode = "409", description = "Stock insuficiente, precio cambió o el intento ya pertenece a otra solicitud", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = "{\"timestamp\":\"2026-11-22T17:00:00Z\",\"status\":409,\"error\":\"Conflict\",\"message\":\"No hay stock suficiente para uno o más productos.\",\"path\":\"/api/v1/compras\",\"campos\":{\"AC001\":\"Stock disponible: 1.\"}}"))) })
	public ResponseEntity<VentaResponse> comprar(@Valid @RequestBody CompraRequest request,
			@AuthenticationPrincipal Jwt jwt) {
		var resultado = compras.procesar(request, jwt == null ? null : jwt.getSubject());
		return ResponseEntity.status(resultado.repetida() ? HttpStatus.OK : HttpStatus.CREATED).body(resultado.boleta());
	}

	@GetMapping("/mias")
	@PreAuthorize("hasRole('CLIENTE')")
	@SecurityRequirement(name = "bearerAuth")
	@Operation(summary = "Listar las boletas propias", description = "Solo CLIENTE autenticado. El cliente se identifica desde el JWT; no se aceptan IDs de otro usuario.")
	@ApiResponses({
		@ApiResponse(responseCode = "200", description = "Boletas confirmadas del cliente autenticado"),
		@ApiResponse(responseCode = "401", description = "No autenticado o sesión inválida", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = "{\"timestamp\":\"2026-11-22T17:00:00Z\",\"status\":401,\"error\":\"Unauthorized\",\"message\":\"No autenticado o sesión inválida.\",\"path\":\"/api/v1/compras/mias\",\"campos\":{}}"))),
		@ApiResponse(responseCode = "403", description = "Requiere rol CLIENTE", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = "{\"timestamp\":\"2026-11-22T17:00:00Z\",\"status\":403,\"error\":\"Forbidden\",\"message\":\"No tienes los permisos necesarios para acceder a este recurso.\",\"path\":\"/api/v1/compras/mias\",\"campos\":{}}"))) })
	public List<VentaResponse> listarMias(@AuthenticationPrincipal Jwt jwt) {
		return compras.listarMias(jwt.getSubject());
	}

	@GetMapping("/mias/{id}")
	@PreAuthorize("hasRole('CLIENTE')")
	@SecurityRequirement(name = "bearerAuth")
	@Operation(summary = "Consultar una boleta propia", description = "Solo devuelve una boleta confirmada que pertenece al usuario autenticado.")
	@ApiResponses({
		@ApiResponse(responseCode = "200", description = "Boleta propia encontrada"),
		@ApiResponse(responseCode = "401", description = "No autenticado o sesión inválida", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = "{\"timestamp\":\"2026-11-22T17:00:00Z\",\"status\":401,\"error\":\"Unauthorized\",\"message\":\"No autenticado o sesión inválida.\",\"path\":\"/api/v1/compras/mias/00000000-0000-0000-0000-000000000000\",\"campos\":{}}"))),
		@ApiResponse(responseCode = "403", description = "Requiere rol CLIENTE", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = "{\"timestamp\":\"2026-11-22T17:00:00Z\",\"status\":403,\"error\":\"Forbidden\",\"message\":\"No tienes los permisos necesarios para acceder a este recurso.\",\"path\":\"/api/v1/compras/mias/00000000-0000-0000-0000-000000000000\",\"campos\":{}}"))),
		@ApiResponse(responseCode = "404", description = "Boleta inexistente o perteneciente a otro usuario", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = "{\"timestamp\":\"2026-11-22T17:00:00Z\",\"status\":404,\"error\":\"Not Found\",\"message\":\"Boleta no encontrada.\",\"path\":\"/api/v1/compras/mias/00000000-0000-0000-0000-000000000000\",\"campos\":{}}"))) })
	public VentaResponse obtenerMia(@Parameter(description = "UUID de la boleta") @PathVariable UUID id,
			@AuthenticationPrincipal Jwt jwt) {
		return compras.obtenerMia(id, jwt.getSubject());
	}
}
