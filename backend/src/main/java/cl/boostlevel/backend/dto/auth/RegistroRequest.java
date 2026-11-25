package cl.boostlevel.backend.dto.auth;

import java.time.LocalDate;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import io.swagger.v3.oas.annotations.media.Schema;

public record RegistroRequest(
	@NotBlank(message = "Ingresa tu RUN.")
	@Schema(description = "RUN con 7 u 8 dígitos y dígito verificador; puntos y guion son opcionales. Se normaliza antes de almacenarlo y no acredita identidad.", example = "12.345.678-K")
	String run,
	@NotBlank @Size(max = 50) String nombre,
	@NotBlank @Size(max = 100) String apellidos,
	@NotBlank @Email @Size(max = 100) String correo,
	@NotNull LocalDate fechaNacimiento,
	@NotBlank @Size(max = 100) String region,
	@NotBlank @Size(max = 100) String comuna,
	@NotBlank @Size(max = 300) String direccion,
	@NotBlank @Size(min = 12, max = 72) String password,
	@NotBlank String confirmarPassword) { }
