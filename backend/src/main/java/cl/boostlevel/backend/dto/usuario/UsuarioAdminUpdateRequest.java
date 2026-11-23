package cl.boostlevel.backend.dto.usuario;

import java.time.LocalDate;
import cl.boostlevel.backend.model.RolUsuario;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UsuarioAdminUpdateRequest(
	@NotBlank @Size(max = 50) String nombre,
	@NotBlank @Size(max = 100) String apellidos,
	@NotBlank @Email @Size(max = 100) String correo,
	@NotNull LocalDate fechaNacimiento,
	@NotBlank @Size(max = 100) String region,
	@NotBlank @Size(max = 100) String comuna,
	@NotBlank @Size(max = 300) String direccion,
	@NotNull RolUsuario rol) { }
