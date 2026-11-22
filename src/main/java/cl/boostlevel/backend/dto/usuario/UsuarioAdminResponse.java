package cl.boostlevel.backend.dto.usuario;

import java.time.LocalDate;
import java.util.UUID;
import cl.boostlevel.backend.model.RolUsuario;
import cl.boostlevel.backend.model.Usuario;

public record UsuarioAdminResponse(UUID id, String run, String nombre, String apellidos, String correo,
		LocalDate fechaNacimiento, String region, String comuna, String direccion, RolUsuario rol, boolean activo) {
	public static UsuarioAdminResponse desde(Usuario usuario) {
		return new UsuarioAdminResponse(usuario.getId(), usuario.getRun(), usuario.getNombre(), usuario.getApellidos(),
				usuario.getCorreo(), usuario.getFechaNacimiento(), usuario.getRegion(), usuario.getComuna(),
				usuario.getDireccion(), usuario.getRol(), usuario.isActivo());
	}
}
