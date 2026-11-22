package cl.boostlevel.backend.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Locale;
import java.util.UUID;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import cl.boostlevel.backend.dto.auth.AuthResponse;
import cl.boostlevel.backend.dto.auth.LoginRequest;
import cl.boostlevel.backend.dto.auth.RegistroRequest;
import cl.boostlevel.backend.dto.auth.CambioPasswordRequest;
import cl.boostlevel.backend.exception.ReglaNegocioException;
import cl.boostlevel.backend.model.RolUsuario;
import cl.boostlevel.backend.model.SesionJwt;
import cl.boostlevel.backend.model.TokenRefresco;
import cl.boostlevel.backend.model.Usuario;
import cl.boostlevel.backend.repository.SesionJwtRepository;
import cl.boostlevel.backend.repository.TokenRefrescoRepository;
import cl.boostlevel.backend.repository.UsuarioRepository;

@Service
public class AutenticacionService {
	private static final long ACCESS_SECONDS = 900;
	private static final long REFRESH_SECONDS = 604800;
	private static final long SESSION_SECONDS = 2592000;
	private static final SecureRandom RANDOM = new SecureRandom();
	private final UsuarioRepository users;
	private final SesionJwtRepository sessions;
	private final TokenRefrescoRepository refreshTokens;
	private final PasswordEncoder passwords;
	private final JwtEncoder jwtEncoder;
	private final RevocadorSesiones revocadorSesiones;

	public AutenticacionService(UsuarioRepository users, SesionJwtRepository sessions,
			TokenRefrescoRepository refreshTokens, PasswordEncoder passwords, JwtEncoder jwtEncoder,
			RevocadorSesiones revocadorSesiones) {
		this.users = users; this.sessions = sessions; this.refreshTokens = refreshTokens;
		this.passwords = passwords; this.jwtEncoder = jwtEncoder;
		this.revocadorSesiones = revocadorSesiones;
	}

	@Transactional
	public AuthResponse registrar(RegistroRequest request) {
		String correo = request.correo().trim().toLowerCase(Locale.ROOT);
		String run = request.run().replaceAll("[.\\s-]", "").toUpperCase(Locale.ROOT);
		if (!correo.matches("^[^\\s@]+@(duoc\\.cl|profesor\\.duoc\\.cl|gmail\\.com)$"))
			throw new ReglaNegocioException(HttpStatus.BAD_REQUEST, "El correo debe pertenecer a un dominio permitido.");
		if (!request.password().equals(request.confirmarPassword()))
			throw new ReglaNegocioException(HttpStatus.BAD_REQUEST, "Las contraseñas no coinciden.");
		PoliticaContrasenas.validar(request.password(), "password");
		if (request.fechaNacimiento().isAfter(LocalDate.now().minusYears(18)))
			throw new ReglaNegocioException(HttpStatus.BAD_REQUEST, "Debes tener al menos 18 años.");
		if (users.existsByCorreoIgnoreCase(correo) || users.existsByRunIgnoreCase(run))
			throw new ReglaNegocioException(HttpStatus.CONFLICT, "El correo o RUN ya está registrado.");
		Usuario user = new Usuario(run, request.nombre().trim(), request.apellidos().trim(), correo,
				request.fechaNacimiento(), request.region().trim(), request.comuna().trim(), request.direccion().trim(),
				passwords.encode(request.password()), RolUsuario.CLIENTE, true);
		try { users.saveAndFlush(user); }
		catch (DataIntegrityViolationException ex) {
			throw new ReglaNegocioException(HttpStatus.CONFLICT, "El correo o RUN ya está registrado.");
		}
		return crearSesion(user);
	}

	@Transactional
	public void cambiarPassword(String correoAutenticado, CambioPasswordRequest request) {
		Usuario usuario = users.findByCorreoIgnoreCaseAndActivoTrue(correoAutenticado)
				.orElseThrow(() -> new ReglaNegocioException(HttpStatus.UNAUTHORIZED, "No autenticado o sesión inválida."));
		if (!passwords.matches(request.passwordActual(), usuario.getPasswordHash()))
			throw new ReglaNegocioException(HttpStatus.BAD_REQUEST, "La contraseña actual es incorrecta.",
					java.util.Map.of("passwordActual", "No coincide con la contraseña vigente."));
		PoliticaContrasenas.validar(request.nuevaPassword(), "nuevaPassword");
		if (!request.nuevaPassword().equals(request.confirmarPassword()))
			throw new ReglaNegocioException(HttpStatus.BAD_REQUEST, "Las contraseñas nuevas no coinciden.",
					java.util.Map.of("confirmarPassword", "Debe coincidir con nuevaPassword."));
		usuario.cambiarPasswordHash(passwords.encode(request.nuevaPassword()));
		revocadorSesiones.revocarTodas(usuario.getId());
	}

	@Transactional
	public AuthResponse iniciar(LoginRequest request) {
		String correo = request.correo().trim().toLowerCase(Locale.ROOT);
		Usuario user = users.findByCorreoIgnoreCaseAndActivoTrue(correo)
				.filter(u -> passwords.matches(request.password(), u.getPasswordHash()))
				.orElseThrow(() -> new ReglaNegocioException(HttpStatus.UNAUTHORIZED, "Correo o contraseña incorrectos."));
		return crearSesion(user);
	}

	@Transactional
	public AuthResponse refrescar(String rawToken) {
		Instant now = Instant.now();
		TokenRefresco old = refreshTokens.buscarParaRotacion(hash(rawToken))
				.filter(t -> t.estaVigente(now))
				.orElseThrow(() -> new ReglaNegocioException(HttpStatus.UNAUTHORIZED, "Refresh token inválido o expirado."));
		old.revocar(now);
		return emitir(old.getSesion().getUsuario(), old.getSesion());
	}

	@Transactional
	public void cerrar(UUID sessionId, String correo) {
		SesionJwt session = sessions.findByIdAndRevocadoEnIsNull(sessionId)
				.orElseThrow(() -> new ReglaNegocioException(HttpStatus.UNAUTHORIZED, "Sesión inválida."));
		if (!session.getUsuario().getCorreo().equals(correo))
			throw new ReglaNegocioException(HttpStatus.FORBIDDEN, "La sesión no pertenece al usuario autenticado.");
		session.revocar(Instant.now());
	}

	private AuthResponse crearSesion(Usuario user) {
		Instant now = Instant.now();
		SesionJwt session = sessions.save(new SesionJwt(user, now, now.plusSeconds(SESSION_SECONDS)));
		return emitir(user, session);
	}

	private AuthResponse emitir(Usuario user, SesionJwt session) {
		Instant now = Instant.now();
		Instant expires = now.plusSeconds(ACCESS_SECONDS);
		String access = jwtEncoder.encode(JwtEncoderParameters.from(
				JwsHeader.with(MacAlgorithm.HS256).build(),
				JwtClaimsSet.builder().issuer("boost-level-api").subject(user.getCorreo())
						.issuedAt(now).expiresAt(expires).claim("sid", session.getId().toString()).build())).getTokenValue();
		byte[] bytes = new byte[48]; RANDOM.nextBytes(bytes);
		String refresh = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
		refreshTokens.save(new TokenRefresco(session, hash(refresh), now, now.plusSeconds(REFRESH_SECONDS)));
		return new AuthResponse(access, "Bearer", refresh, expires, user.getId(), user.getCorreo(), user.getNombre(), user.getRol());
	}

	private String hash(String value) {
		try { return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8))); }
		catch (java.security.NoSuchAlgorithmException ex) { throw new IllegalStateException(ex); }
	}
}
