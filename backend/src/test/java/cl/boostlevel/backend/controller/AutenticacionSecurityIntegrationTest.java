package cl.boostlevel.backend.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import com.jayway.jsonpath.JsonPath;
import cl.boostlevel.backend.repository.UsuarioRepository;
import cl.boostlevel.backend.model.RolUsuario;
import cl.boostlevel.backend.model.Usuario;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AutenticacionSecurityIntegrationTest {
	@Autowired MockMvc mockMvc;
	@Autowired UsuarioRepository users;
	@Autowired PasswordEncoder passwordEncoder;

	@Test
	void registroLoginRotacionLogoutYSeparacion401403() throws Exception {
		String email = "ep3-" + UUID.randomUUID().toString().substring(0, 8) + "@gmail.com";
		String password = "ClaveSegura-EP3-2026";
		String run = String.format("%07dK", Math.abs(UUID.randomUUID().hashCode()) % 10_000_000);
		String registerJson = """
				{"run":"%s","nombre":"Cliente","apellidos":"Prueba","correo":"%s",
				 "fechaNacimiento":"%s","region":"Valparaíso","comuna":"Valparaíso",
				 "direccion":"Calle de prueba 123","password":"%s","confirmarPassword":"%s"}
				""".formatted(run, email, LocalDate.now().minusYears(25), password, password);

		mockMvc.perform(post("/api/v1/productos/T01")).andExpect(status().isUnauthorized());
		MvcResult registered = mockMvc.perform(post("/api/v1/auth/registro")
				.contentType(MediaType.APPLICATION_JSON).content(registerJson))
				.andExpect(status().isCreated()).andExpect(jsonPath("$.rol").value("CLIENTE")).andReturn();
		String access = JsonPath.read(registered.getResponse().getContentAsString(), "$.accessToken");
		String refresh = JsonPath.read(registered.getResponse().getContentAsString(), "$.refreshToken");
		assertThat(users.findByCorreoIgnoreCaseAndActivoTrue(email).orElseThrow().getPasswordHash())
				.startsWith("$2").isNotEqualTo(password);
		mockMvc.perform(get("/api/v1/admin/productos").header("Authorization", "Bearer " + access))
				.andExpect(status().isForbidden());

		MvcResult rotated = mockMvc.perform(post("/api/v1/auth/refresh").contentType(MediaType.APPLICATION_JSON)
				.content("{\"refreshToken\":\"%s\"}".formatted(refresh)))
				.andExpect(status().isOk()).andReturn();
		String newAccess = JsonPath.read(rotated.getResponse().getContentAsString(), "$.accessToken");
		String newRefresh = JsonPath.read(rotated.getResponse().getContentAsString(), "$.refreshToken");
		mockMvc.perform(post("/api/v1/auth/refresh").contentType(MediaType.APPLICATION_JSON)
				.content("{\"refreshToken\":\"%s\"}".formatted(refresh)))
				.andExpect(status().isUnauthorized());

		mockMvc.perform(post("/api/v1/auth/logout").header("Authorization", "Bearer " + newAccess))
				.andExpect(status().isOk());
		mockMvc.perform(get("/api/v1/admin/productos").header("Authorization", "Bearer " + newAccess))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.message").value("No autenticado o sesión inválida."));
		mockMvc.perform(post("/api/v1/auth/refresh").contentType(MediaType.APPLICATION_JSON)
				.content("{\"refreshToken\":\"%s\"}".formatted(newRefresh)))
				.andExpect(status().isUnauthorized());

		mockMvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
				.content("{\"correo\":\"%s\",\"password\":\"incorrecta\"}".formatted(email)))
				.andExpect(status().isUnauthorized());
		mockMvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
				.content("{\"correo\":\"%s\",\"password\":\"%s\"}".formatted(email, password)))
				.andExpect(status().isOk()).andExpect(jsonPath("$.rol").value("CLIENTE"));
	}

	@Test
	void normalizaRunConPuntosYGuionYRechazaSuDuplicadoCanonico() throws Exception {
		String email = "run-" + UUID.randomUUID().toString().substring(0, 8) + "@gmail.com";
		String password = "ClaveSegura-EP3-2026";
		String canonico = String.format("%08dK", Math.abs(UUID.randomUUID().hashCode()) % 100_000_000);
		String conSeparadores = canonico.substring(0, 2) + "." + canonico.substring(2, 5) + "."
				+ canonico.substring(5, 8) + "-" + canonico.substring(8);
		String primerJson = registroJson(conSeparadores.toLowerCase(), email, password);
		mockMvc.perform(post("/api/v1/auth/registro").contentType(MediaType.APPLICATION_JSON).content(primerJson))
				.andExpect(status().isCreated());
		assertThat(users.findByCorreoIgnoreCaseAndActivoTrue(email).orElseThrow().getRun()).isEqualTo(canonico);

		String emailDistinto = "run-" + UUID.randomUUID().toString().substring(0, 8) + "@gmail.com";
		mockMvc.perform(post("/api/v1/auth/registro").contentType(MediaType.APPLICATION_JSON)
				.content(registroJson(canonico, emailDistinto, password)))
				.andExpect(status().isConflict());
	}

	@Test
	void runInvalidoDevuelveMensajeClaroEnEspanol() throws Exception {
		String email = "run-" + UUID.randomUUID().toString().substring(0, 8) + "@gmail.com";
		mockMvc.perform(post("/api/v1/auth/registro").contentType(MediaType.APPLICATION_JSON)
				.content(registroJson("12.34-5678-K", email, "ClaveSegura-EP3-2026")))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.campos.run").value("Ingresa 7 u 8 dígitos y el dígito verificador, con puntos o guion opcionales."));
	}

	private String registroJson(String run, String email, String password) {
		return """
				{"run":"%s","nombre":"Cliente","apellidos":"Prueba","correo":"%s",
				 "fechaNacimiento":"%s","region":"Valparaíso","comuna":"Valparaíso",
				 "direccion":"Calle de prueba 123","password":"%s","confirmarPassword":"%s"}
				""".formatted(run, email, LocalDate.now().minusYears(25), password, password);
	}

	@Test
	void cambioDePasswordVerificaActualConfirmaYRevocaTodasLasSesiones() throws Exception {
		String email = "pwd-" + UUID.randomUUID().toString().substring(0, 8) + "@gmail.com";
		String actual = "ClaveActual-Segura-2026";
		String nueva = "ClaveNueva-Segura-2026";
		String run = String.format("%07dK", Math.abs(UUID.randomUUID().hashCode()) % 10_000_000);
		Usuario user = users.saveAndFlush(new Usuario(run, "Cambio", "Password", email,
				LocalDate.now().minusYears(25), "Valparaíso", "Valparaíso", "Calle de prueba 123",
				passwordEncoder.encode(actual), RolUsuario.CLIENTE, true));

		MvcResult primerLogin = mockMvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
				.content("{\"correo\":\"%s\",\"password\":\"%s\"}".formatted(email, actual)))
				.andExpect(status().isOk()).andReturn();
		String accessA = JsonPath.read(primerLogin.getResponse().getContentAsString(), "$.accessToken");
		String refreshA = JsonPath.read(primerLogin.getResponse().getContentAsString(), "$.refreshToken");
		MvcResult segundoLogin = mockMvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
				.content("{\"correo\":\"%s\",\"password\":\"%s\"}".formatted(email, actual)))
				.andExpect(status().isOk()).andReturn();
		String accessB = JsonPath.read(segundoLogin.getResponse().getContentAsString(), "$.accessToken");
		String refreshB = JsonPath.read(segundoLogin.getResponse().getContentAsString(), "$.refreshToken");

		mockMvc.perform(patch("/api/v1/auth/password").header("Authorization", "Bearer " + accessA)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"passwordActual\":\"incorrecta\",\"nuevaPassword\":\"%s\",\"confirmarPassword\":\"%s\"}".formatted(nueva, nueva)))
				.andExpect(status().isBadRequest()).andExpect(jsonPath("$.campos.passwordActual").exists());
		mockMvc.perform(patch("/api/v1/auth/password").header("Authorization", "Bearer " + accessA)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"passwordActual\":\"%s\",\"nuevaPassword\":\"%s\",\"confirmarPassword\":\"otra-nueva-clave\"}".formatted(actual, nueva)))
				.andExpect(status().isBadRequest()).andExpect(jsonPath("$.campos.confirmarPassword").exists());

		mockMvc.perform(patch("/api/v1/auth/password").header("Authorization", "Bearer " + accessA)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"passwordActual\":\"%s\",\"nuevaPassword\":\"%s\",\"confirmarPassword\":\"%s\"}".formatted(actual, nueva, nueva)))
				.andExpect(status().isNoContent());

		assertThat(passwordEncoder.matches(nueva, users.findById(user.getId()).orElseThrow().getPasswordHash())).isTrue();
		mockMvc.perform(post("/api/v1/auth/logout").header("Authorization", "Bearer " + accessA))
				.andExpect(status().isUnauthorized());
		mockMvc.perform(post("/api/v1/auth/logout").header("Authorization", "Bearer " + accessB))
				.andExpect(status().isUnauthorized());
		mockMvc.perform(post("/api/v1/auth/refresh").contentType(MediaType.APPLICATION_JSON)
				.content("{\"refreshToken\":\"%s\"}".formatted(refreshA))).andExpect(status().isUnauthorized());
		mockMvc.perform(post("/api/v1/auth/refresh").contentType(MediaType.APPLICATION_JSON)
				.content("{\"refreshToken\":\"%s\"}".formatted(refreshB))).andExpect(status().isUnauthorized());
		mockMvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
				.content("{\"correo\":\"%s\",\"password\":\"%s\"}".formatted(email, actual)))
				.andExpect(status().isUnauthorized());
		mockMvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
				.content("{\"correo\":\"%s\",\"password\":\"%s\"}".formatted(email, nueva)))
				.andExpect(status().isOk());
	}

	@Test
	void cambioDePasswordRequiereAutenticacionYSeDocumentaEnOpenApi() throws Exception {
		mockMvc.perform(patch("/api/v1/auth/password").contentType(MediaType.APPLICATION_JSON).content("{}"))
				.andExpect(status().isUnauthorized());
		mockMvc.perform(get("/v3/api-docs"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.paths['/api/v1/auth/password'].patch.responses['204']").exists())
				.andExpect(jsonPath("$.paths['/api/v1/auth/password'].patch.responses['400']").exists())
				.andExpect(jsonPath("$.paths['/api/v1/admin/usuarios/{id}/password'].patch.responses['403']").exists());
	}
}
