package cl.boostlevel.backend.dto.compra;

import java.util.List;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Schema(description = "No envíes tarjetas ni totales. Los importes se calculan desde el catálogo vigente del servidor.")
public record CompraRequest(
		@NotBlank @Size(max = 100) @Schema(description = "Identificador estable para reintentos idempotentes", example = "checkout-8d3409c4") String intentoId,
		@NotEmpty @Size(max = 50) @Valid List<CompraLineaRequest> items,
		@NotNull @Valid ContactoCompraRequest contacto,
		@NotNull @Valid EntregaCompraRequest entrega,
		@NotBlank @Schema(description = "Resultado del pago ficticio de EP2: aceptado o rechazado", allowableValues = { "aceptado", "rechazado" }, example = "aceptado") String resultadoSimulado) { }
