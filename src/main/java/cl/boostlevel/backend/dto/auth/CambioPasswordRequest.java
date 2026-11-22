package cl.boostlevel.backend.dto.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CambioPasswordRequest(
		@NotBlank String passwordActual,
		@NotBlank @Size(min = 12, max = 72) String nuevaPassword,
		@NotBlank String confirmarPassword) { }
