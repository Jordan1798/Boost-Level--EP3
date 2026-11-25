package cl.boostlevel.backend.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import cl.boostlevel.backend.dto.usuario.PerfilPropioRequest;
import cl.boostlevel.backend.dto.usuario.PerfilPropioResponse;
import cl.boostlevel.backend.exception.ReglaNegocioException;
import cl.boostlevel.backend.repository.UsuarioRepository;

@Service
public class PerfilPropioService {
	private final UsuarioRepository usuarios;
	public PerfilPropioService(UsuarioRepository usuarios) { this.usuarios = usuarios; }

	@Transactional(readOnly = true)
	public PerfilPropioResponse obtener(String correo) {
		return PerfilPropioResponse.desde(usuarios.findByCorreoIgnoreCaseAndActivoTrue(correo)
				.orElseThrow(() -> new ReglaNegocioException(HttpStatus.UNAUTHORIZED, "No autenticado o sesión inválida.")));
	}

	@Transactional
	public PerfilPropioResponse actualizar(String correo, PerfilPropioRequest request) {
		var usuario = usuarios.findByCorreoIgnoreCaseAndActivoTrue(correo)
				.orElseThrow(() -> new ReglaNegocioException(HttpStatus.UNAUTHORIZED, "No autenticado o sesión inválida."));
		usuario.cambiarDatos(request.nombre().trim(), request.apellidos().trim(), request.region().trim(),
				request.comuna().trim(), request.direccion().trim());
		return PerfilPropioResponse.desde(usuario);
	}
}
