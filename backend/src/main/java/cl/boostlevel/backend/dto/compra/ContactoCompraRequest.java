package cl.boostlevel.backend.dto.compra;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ContactoCompraRequest(
		@NotBlank @Size(max = 50) @Schema(example = "Alex") String nombre,
		@NotBlank @Size(max = 100) @Schema(example = "Comprador") String apellidos,
		@NotBlank @Email @Size(max = 100) @Schema(example = "alex@gmail.com") String correo) { }
