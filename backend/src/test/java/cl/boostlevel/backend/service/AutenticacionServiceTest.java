package cl.boostlevel.backend.service;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import cl.boostlevel.backend.dto.auth.LoginRequest;
import cl.boostlevel.backend.dto.auth.RegistroRequest;
import cl.boostlevel.backend.exception.ReglaNegocioException;
import cl.boostlevel.backend.repository.SesionJwtRepository;
import cl.boostlevel.backend.repository.TokenRefrescoRepository;
import cl.boostlevel.backend.repository.UsuarioRepository;

class AutenticacionServiceTest {
	private UsuarioRepository users;
	private SesionJwtRepository sessions;
	private TokenRefrescoRepository refreshTokens;
	private AutenticacionService service;

	@BeforeEach
	void setUp() {
		users = mock(UsuarioRepository.class);
		sessions = mock(SesionJwtRepository.class);
		refreshTokens = mock(TokenRefrescoRepository.class);
		service = new AutenticacionService(users, sessions, refreshTokens,
				new BCryptPasswordEncoder(4), mock(JwtEncoder.class), new RevocadorSesiones(sessions, refreshTokens));
	}

	@Test
	void rechazaLoginSinRevelarSiExisteElCorreo() {
		when(users.findByCorreoIgnoreCaseAndActivoTrue("ausente@gmail.com")).thenReturn(Optional.empty());
		assertThatThrownBy(() -> service.iniciar(new LoginRequest("ausente@gmail.com", "clave")))
				.isInstanceOf(ReglaNegocioException.class)
				.extracting(ex -> ((ReglaNegocioException) ex).getStatus()).isEqualTo(HttpStatus.UNAUTHORIZED);
	}

	@Test
	void noRegistraSiLasContrasenasNoCoincidenNiHaceEscrituras() {
		var request = new RegistroRequest("12345678K", "Nombre", "Apellido", "alguien@gmail.com",
				java.time.LocalDate.now().minusYears(20), "Region", "Comuna", "Dirección",
				"ClaveSegura-2026", "OtraClave-2026");
		assertThatThrownBy(() -> service.registrar(request))
				.isInstanceOf(ReglaNegocioException.class)
				.extracting(ex -> ((ReglaNegocioException) ex).getStatus()).isEqualTo(HttpStatus.BAD_REQUEST);
		verifyNoInteractions(users, sessions, refreshTokens);
	}
}
