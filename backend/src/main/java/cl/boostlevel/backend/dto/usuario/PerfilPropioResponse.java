package cl.boostlevel.backend.dto.usuario;

import java.time.LocalDate;
import java.util.UUID;
import cl.boostlevel.backend.model.Usuario;

public record PerfilPropioResponse(UUID id, String run, String nombre, String apellidos, String correo,
		LocalDate fechaNacimiento, String region, String comuna, String direccion, String rol, boolean activo) {
	public static PerfilPropioResponse desde(Usuario usuario) {
		return new PerfilPropioResponse(usuario.getId(), usuario.getRun(), usuario.getNombre(), usuario.getApellidos(),
				usuario.getCorreo(), usuario.getFechaNacimiento(), usuario.getRegion(), usuario.getComuna(),
				usuario.getDireccion(), usuario.getRol().name(), usuario.isActivo());
	}
}
