package cl.boostlevel.backend.dto.compra;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record EntregaCompraRequest(
		@NotNull @Schema(description = "DOMICILIO o RETIRO; acepta mayúsculas o minúsculas", example = "DOMICILIO") String modalidad,
		@Size(max = 100) @Schema(example = "Valparaíso") String regionId,
		@Size(max = 100) @Schema(example = "Valparaíso") String comunaId,
		@Size(max = 300) @Schema(example = "Av. Ejemplo 123") String direccion) {
	public String modalidadNormalizada() { return modalidad == null ? "" : modalidad.trim().toUpperCase(java.util.Locale.ROOT); }
}
