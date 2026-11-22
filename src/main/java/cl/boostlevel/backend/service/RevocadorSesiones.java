package cl.boostlevel.backend.service;

import java.time.Instant;
import java.util.UUID;
import cl.boostlevel.backend.repository.SesionJwtRepository;
import cl.boostlevel.backend.repository.TokenRefrescoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RevocadorSesiones {
	private final SesionJwtRepository sesiones;
	private final TokenRefrescoRepository refreshTokens;

	public RevocadorSesiones(SesionJwtRepository sesiones, TokenRefrescoRepository refreshTokens) {
		this.sesiones = sesiones;
		this.refreshTokens = refreshTokens;
	}

	@Transactional
	public void revocarTodas(UUID usuarioId) {
		Instant ahora = Instant.now();
		sesiones.findAllByUsuario_IdAndRevocadoEnIsNull(usuarioId)
				.forEach(sesion -> sesion.revocar(ahora));
		refreshTokens.findAllBySesion_Usuario_IdAndRevocadoEnIsNull(usuarioId)
				.forEach(token -> token.revocar(ahora));
	}
}
