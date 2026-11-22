package cl.boostlevel.backend.security;

import java.time.Instant;
import java.util.UUID;
import java.util.List;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.InvalidBearerTokenException;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import cl.boostlevel.backend.repository.SesionJwtRepository;
import cl.boostlevel.backend.repository.UsuarioRepository;

public class JwtUserConverter implements Converter<Jwt, AbstractAuthenticationToken> {
	private final SesionJwtRepository sessions;
	private final UsuarioRepository users;
	public JwtUserConverter(SesionJwtRepository sessions, UsuarioRepository users) {
		this.sessions = sessions; this.users = users;
	}
	@Override
	public AbstractAuthenticationToken convert(Jwt jwt) {
		try {
			UUID id = UUID.fromString(jwt.getClaimAsString("sid"));
			var session = sessions.findByIdAndRevocadoEnIsNull(id)
					.filter(s -> s.estaVigente(Instant.now()))
					.orElseThrow(() -> new InvalidBearerTokenException("Sesión revocada o expirada."));
			var user = session.getUsuario();
			if (!user.getCorreo().equals(jwt.getSubject())) throw new InvalidBearerTokenException("Token no válido.");
			var authentication = new JwtAuthenticationToken(jwt,
					List.of(new SimpleGrantedAuthority("ROLE_" + user.getRol().name())), user.getCorreo());
			return authentication;
		} catch (IllegalArgumentException ex) {
			throw new InvalidBearerTokenException("Token no válido.");
		}
	}
}
