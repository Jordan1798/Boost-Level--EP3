package cl.boostlevel.backend.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.beans.factory.annotation.Value;
import tools.jackson.databind.ObjectMapper;
import cl.boostlevel.backend.exception.ApiError;
import java.time.Instant;
import java.util.Map;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;

@Configuration
@EnableMethodSecurity
public class SeguridadConfig {

	@Bean
	PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder(12);
	}

	@Bean
	JwtDecoder jwtDecoder(@Value("${jwt.secret}") String secret) {
		byte[] key = clave(secret);
		SecretKey secretKey = new SecretKeySpec(key, "HmacSHA256");
		return NimbusJwtDecoder.withSecretKey(secretKey).macAlgorithm(MacAlgorithm.HS256).build();
	}

	@Bean
	JwtEncoder jwtEncoder(@Value("${jwt.secret}") String secret) {
		return new NimbusJwtEncoder(new ImmutableSecret<>(new SecretKeySpec(clave(secret), "HmacSHA256")));
	}

	private byte[] clave(String secret) {
		byte[] key = Base64.getDecoder().decode(secret);
		if (key.length < 32) {
			throw new IllegalStateException("JWT_SECRET debe ser Base64 y contener al menos 32 bytes.");
		}
		return key;
	}

	@Bean
	SecurityFilterChain filtrosApi(HttpSecurity http,
			cl.boostlevel.backend.security.JwtUserConverter userConverter,
			CorsConfigurationSource corsConfigurationSource,
			ObjectMapper objectMapper) throws Exception {
		AuthenticationEntryPoint unauthorized = (request, response, exception) -> escribirError(
				objectMapper, response, HttpStatus.UNAUTHORIZED, "No autenticado o sesión inválida.", request.getRequestURI());
		AccessDeniedHandler forbidden = (request, response, exception) -> escribirError(
				objectMapper, response, HttpStatus.FORBIDDEN,
				"No tienes los permisos necesarios para acceder a este recurso.", request.getRequestURI());
		return http
				.cors(cors -> cors.configurationSource(corsConfigurationSource))
				.csrf(csrf -> csrf.ignoringRequestMatchers("/api/v1/**"))
				.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
				.exceptionHandling(errors -> errors.authenticationEntryPoint(unauthorized).accessDeniedHandler(forbidden))
				.authorizeHttpRequests(autorizacion -> autorizacion
						.requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**").permitAll()
						.requestMatchers("/api/v1/auth/registro", "/api/v1/auth/login", "/api/v1/auth/refresh").permitAll()
						.requestMatchers(HttpMethod.POST, "/api/v1/compras").permitAll()
						.requestMatchers(HttpMethod.GET, "/api/v1/compras/mias", "/api/v1/compras/mias/**").hasRole("CLIENTE")
						.requestMatchers(HttpMethod.PATCH, "/api/v1/auth/password").authenticated()
						.requestMatchers(HttpMethod.POST, "/api/v1/productos/imagenes").hasRole("ADMIN")
						.requestMatchers("/api/v1/auth/perfil", "/api/v1/auth/perfil/**").authenticated()
						.requestMatchers(HttpMethod.GET, "/api/v1/categorias", "/api/v1/categorias/**",
								"/api/v1/productos", "/api/v1/productos/**").permitAll()
						.requestMatchers(HttpMethod.GET, "/api/v1/admin/**").hasAnyRole("ADMIN", "VENDEDOR")
						.requestMatchers("/api/v1/auth/logout").authenticated()
						.requestMatchers("/api/v1/**").hasRole("ADMIN")
						.anyRequest().authenticated())
				.oauth2ResourceServer(oauth2 -> oauth2
						.authenticationEntryPoint(unauthorized)
						.accessDeniedHandler(forbidden)
						.jwt(jwt -> jwt.jwtAuthenticationConverter(userConverter)))
				.build();
	}

	private void escribirError(ObjectMapper objectMapper, jakarta.servlet.http.HttpServletResponse response,
			HttpStatus status, String mensaje, String path) throws java.io.IOException {
		response.setStatus(status.value());
		response.setContentType(MediaType.APPLICATION_JSON_VALUE);
		response.setCharacterEncoding(java.nio.charset.StandardCharsets.UTF_8.name());
		objectMapper.writeValue(response.getOutputStream(),
				new ApiError(Instant.now(), status.value(), status.getReasonPhrase(), mensaje, path, Map.of()));
	}

	@Bean
	cl.boostlevel.backend.security.JwtUserConverter jwtUserConverter(
			cl.boostlevel.backend.repository.SesionJwtRepository sessions,
			cl.boostlevel.backend.repository.UsuarioRepository users) {
		return new cl.boostlevel.backend.security.JwtUserConverter(sessions, users);
	}
}
