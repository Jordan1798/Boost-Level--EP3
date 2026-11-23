package cl.boostlevel.backend.dto.compra;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

@Schema(description = "Una línea del carrito. El precio se usa solo para detectar cambios desde el resumen y nunca para calcular el cobro.")
public record CompraLineaRequest(
		@NotBlank @Schema(example = "AC001") String productoId,
		@Positive @Schema(example = "2") Integer cantidad,
		@NotNull @PositiveOrZero @Schema(description = "Precio unitario que el comprador vio en su resumen; el servidor lo compara con el precio vigente y calcula el importe desde la base de datos.", example = "47992") Long precioUnitarioConfirmado) { }
