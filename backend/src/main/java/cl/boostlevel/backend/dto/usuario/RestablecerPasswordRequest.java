package cl.boostlevel.backend.dto.usuario;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RestablecerPasswordRequest(
		@NotBlank @Size(min = 12, max = 72) String nuevaPassword) { }
