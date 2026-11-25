package cl.boostlevel.backend.dto.usuario;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Solo contiene datos personales editables por el propio usuario. */
public record PerfilPropioRequest(
		@NotBlank @Size(max = 50) String nombre,
		@NotBlank @Size(max = 100) String apellidos,
		@NotBlank @Size(max = 100) String region,
		@NotBlank @Size(max = 100) String comuna,
		@NotBlank @Size(max = 300) String direccion) { }
