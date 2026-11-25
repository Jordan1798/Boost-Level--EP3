package cl.boostlevel.backend.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Pattern;
import cl.boostlevel.backend.dto.usuario.UsuarioAdminCreateRequest;
import cl.boostlevel.backend.dto.usuario.UsuarioAdminResponse;
import cl.boostlevel.backend.dto.usuario.UsuarioAdminUpdateRequest;
import cl.boostlevel.backend.dto.usuario.RestablecerPasswordRequest;
import cl.boostlevel.backend.exception.ReglaNegocioException;
import cl.boostlevel.backend.model.RolUsuario;
import cl.boostlevel.backend.model.Usuario;
import cl.boostlevel.backend.repository.UsuarioRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class UsuarioAdminService {
	private static final Pattern CORREO_VALIDO = Pattern.compile("^[^\\s@]+@(duoc\\.cl|profesor\\.duoc\\.cl|gmail\\.com)$");
	private final UsuarioRepository usuarios;
	private final RevocadorSesiones revocadorSesiones;
	private final PasswordEncoder passwordEncoder;

	public UsuarioAdminService(UsuarioRepository usuarios, RevocadorSesiones revocadorSesiones,
			PasswordEncoder passwordEncoder) {
		this.usuarios = usuarios;
		this.revocadorSesiones = revocadorSesiones;
		this.passwordEncoder = passwordEncoder;
	}

	public List<UsuarioAdminResponse> listar() {
		return usuarios.findAllByOrderByApellidosAscNombreAsc().stream().map(UsuarioAdminResponse::desde).toList();
	}

	public UsuarioAdminResponse obtener(UUID id) {
		return UsuarioAdminResponse.desde(buscar(id));
	}

	@Transactional
	public UsuarioAdminResponse crear(UsuarioAdminCreateRequest request) {
		String run = RunValidador.normalizar(request.run());
		String correo = normalizarCorreo(request.correo());
		validarPerfil(run, correo, request.fechaNacimiento(), request.password());
		if (usuarios.existsByRunIgnoreCase(run) || usuarios.existsByCorreoIgnoreCase(correo)) {
			throw conflictoIdentidad();
		}
		return persistirNuevo(request, run, correo);
	}

	@Transactional(isolation = Isolation.SERIALIZABLE)
	public UsuarioAdminResponse actualizar(UUID id, UsuarioAdminUpdateRequest request) {
		Usuario usuario = buscar(id);
		String correo = normalizarCorreo(request.correo());
		validarPerfil(usuario.getRun(), correo, request.fechaNacimiento(), null);
		if (usuarios.existsByCorreoIgnoreCaseAndIdNot(correo, id)) throw conflictoIdentidad();
		if (usuario.isActivo() && usuario.getRol() == RolUsuario.ADMIN && request.rol() != RolUsuario.ADMIN
				&& usuarios.countByRolAndActivoTrue(RolUsuario.ADMIN) <= 1) {
			throw ultimoAdministrador();
		}
		usuario.actualizarAdministrativamente(request.nombre().trim(), request.apellidos().trim(), correo,
				request.fechaNacimiento(), request.region().trim(), request.comuna().trim(),
				request.direccion().trim(), request.rol());
		try { return UsuarioAdminResponse.desde(usuarios.saveAndFlush(usuario)); }
		catch (DataIntegrityViolationException ex) { throw conflictoIdentidad(); }
	}

	@Transactional(isolation = Isolation.SERIALIZABLE)
	public void desactivar(UUID id, String correoActor) {
		Usuario usuario = buscar(id);
		validarNoAutoDesactivacion(usuario, correoActor);
		if (!usuario.isActivo()) return;
		if (usuario.getRol() == RolUsuario.ADMIN
				&& usuarios.countByRolAndActivoTrue(RolUsuario.ADMIN) <= 1) throw ultimoAdministrador();
		revocadorSesiones.revocarTodas(id);
		usuario.desactivar();
		usuarios.save(usuario);
	}

	@Transactional(isolation = Isolation.SERIALIZABLE)
	public UsuarioAdminResponse cambiarEstado(UUID id, boolean activo, String correoActor) {
		Usuario usuario = buscar(id);
		if (!activo) {
			validarNoAutoDesactivacion(usuario, correoActor);
			if (usuario.isActivo() && usuario.getRol() == RolUsuario.ADMIN
					&& usuarios.countByRolAndActivoTrue(RolUsuario.ADMIN) <= 1) throw ultimoAdministrador();
			revocadorSesiones.revocarTodas(id);
			usuario.desactivar();
		} else {
			usuario.activar();
		}
		return UsuarioAdminResponse.desde(usuarios.saveAndFlush(usuario));
	}

	@Transactional
	public void restablecerPassword(UUID id, RestablecerPasswordRequest request) {
		Usuario usuario = usuarios.findByIdAndActivoTrue(id).orElseThrow(
				() -> new ReglaNegocioException(HttpStatus.NOT_FOUND, "Usuario activo no encontrado."));
		PoliticaContrasenas.validar(request.nuevaPassword(), "nuevaPassword");
		usuario.cambiarPasswordHash(passwordEncoder.encode(request.nuevaPassword()));
		revocadorSesiones.revocarTodas(id);
	}

	@Transactional(isolation = Isolation.SERIALIZABLE)
	public UsuarioAdminResponse provisionarPrimerAdmin(UsuarioAdminCreateRequest datos) {
		if (usuarios.countByRolAndActivoTrue(RolUsuario.ADMIN) > 0) return null;
		UsuarioAdminCreateRequest admin = new UsuarioAdminCreateRequest(datos.run(), datos.nombre(), datos.apellidos(),
				datos.correo(), datos.fechaNacimiento(), datos.region(), datos.comuna(), datos.direccion(),
				RolUsuario.ADMIN, datos.password());
		return crear(admin);
	}

	private UsuarioAdminResponse persistirNuevo(UsuarioAdminCreateRequest request, String run, String correo) {
		if (request.rol() == null) throw new ReglaNegocioException(HttpStatus.BAD_REQUEST, "Debes indicar un rol.");
		Usuario usuario = new Usuario(run, request.nombre().trim(), request.apellidos().trim(), correo,
				request.fechaNacimiento(), request.region().trim(), request.comuna().trim(), request.direccion().trim(),
				passwordEncoder.encode(request.password()), request.rol(), true);
		try { return UsuarioAdminResponse.desde(usuarios.saveAndFlush(usuario)); }
		catch (DataIntegrityViolationException ex) { throw conflictoIdentidad(); }
	}

	private void validarPerfil(String run, String correo, LocalDate fechaNacimiento, String password) {
		if (!CORREO_VALIDO.matcher(correo).matches())
			throw new ReglaNegocioException(HttpStatus.BAD_REQUEST, "El correo debe pertenecer a un dominio permitido.",
					Map.of("correo", "Se permiten duoc.cl, profesor.duoc.cl y gmail.com."));
		if (fechaNacimiento == null || fechaNacimiento.isAfter(LocalDate.now().minusYears(18)))
			throw new ReglaNegocioException(HttpStatus.BAD_REQUEST, "El usuario debe tener al menos 18 años.",
					Map.of("fechaNacimiento", "Debe tener 18 años o más."));
		if (password != null) PoliticaContrasenas.validar(password, "password");
	}

	private String normalizarCorreo(String correo) { return correo.trim().toLowerCase(Locale.ROOT); }
	private Usuario buscar(UUID id) {
		return usuarios.findById(id).orElseThrow(() -> new ReglaNegocioException(HttpStatus.NOT_FOUND, "Usuario no encontrado."));
	}
	private ReglaNegocioException conflictoIdentidad() {
		return new ReglaNegocioException(HttpStatus.CONFLICT, "El correo o RUN ya está registrado.");
	}
	private ReglaNegocioException ultimoAdministrador() {
		return new ReglaNegocioException(HttpStatus.CONFLICT, "No se puede desactivar ni degradar al último ADMIN activo.");
	}
	private void validarNoAutoDesactivacion(Usuario objetivo, String correoActor) {
		if (correoActor != null && usuarios.findByIdAndCorreoIgnoreCase(objetivo.getId(), correoActor).isPresent()) {
			throw new ReglaNegocioException(HttpStatus.CONFLICT, "No puedes desactivar tu propia cuenta.");
		}
	}
}
