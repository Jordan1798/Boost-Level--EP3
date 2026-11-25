package cl.boostlevel.backend.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.util.UUID;
import cl.boostlevel.backend.model.RolUsuario;
import cl.boostlevel.backend.model.Usuario;
import cl.boostlevel.backend.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.test.web.servlet.MockMvc;
import com.jayway.jsonpath.JsonPath;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class PerfilPropioIntegrationTest {
	@Autowired MockMvc mockMvc;
	@Autowired UsuarioRepository usuarios;
	@Autowired PasswordEncoder encoder;

	@Test
	void clientePuedeEditarDatosPermitidosSinExponerCredencialesNiCambiarRol() throws Exception {
		Usuario usuario = crearUsuario(RolUsuario.CLIENTE);
		String token = token(usuario.getCorreo());
		mockMvc.perform(get("/api/v1/auth/perfil").header("Authorization", "Bearer " + token))
				.andExpect(status().isOk()).andExpect(jsonPath("$.correo").value(usuario.getCorreo()))
				.andExpect(jsonPath("$.rol").value("CLIENTE"))
				.andExpect(jsonPath("$.passwordHash").doesNotExist())
				.andExpect(jsonPath("$.password").doesNotExist());

		mockMvc.perform(put("/api/v1/auth/perfil").header("Authorization", "Bearer " + token)
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
					{"nombre":"Nombre actualizado","apellidos":"Apellidos nuevos","region":"Valparaíso",
					 "comuna":"Viña del Mar","direccion":"Dirección nueva 123"}
					"""))
				.andExpect(status().isOk()).andExpect(jsonPath("$.nombre").value("Nombre actualizado"))
				.andExpect(jsonPath("$.rol").value("CLIENTE"));
		Usuario guardado = usuarios.findById(usuario.getId()).orElseThrow();
		assertThat(guardado.getCorreo()).isEqualTo(usuario.getCorreo());
		assertThat(guardado.getRol()).isEqualTo(RolUsuario.CLIENTE);
		assertThat(guardado.getPasswordHash()).isEqualTo(usuario.getPasswordHash());
	}

	@Test
	void vendedorPuedeConsultarYEditarSoloSuPerfil() throws Exception {
		Usuario vendedor = crearUsuario(RolUsuario.VENDEDOR);
		String token = token(vendedor.getCorreo());
		mockMvc.perform(get("/api/v1/auth/perfil").header("Authorization", "Bearer " + token))
				.andExpect(status().isOk()).andExpect(jsonPath("$.rol").value("VENDEDOR"));
		mockMvc.perform(put("/api/v1/auth/perfil").header("Authorization", "Bearer " + token)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"nombre\":\"Vendedor\",\"apellidos\":\"Actualizado\",\"region\":\"RM\",\"comuna\":\"Santiago\",\"direccion\":\"Calle 123\"}"))
				.andExpect(status().isOk()).andExpect(jsonPath("$.rol").value("VENDEDOR"));
	}

	@Test
	@Transactional
	void administradorRecuperaSuPerfilPersistidoDespuesDeActualizarlo() throws Exception {
		Usuario admin = crearUsuario(RolUsuario.ADMIN);
		String token = token(admin.getCorreo());
		mockMvc.perform(put("/api/v1/auth/perfil").header("Authorization", "Bearer " + token)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"nombre\":\"Admin\",\"apellidos\":\"Persistido\",\"region\":\"Valparaíso\",\"comuna\":\"Viña del Mar\",\"direccion\":\"Dirección guardada 456\"}"))
				.andExpect(status().isOk()).andExpect(jsonPath("$.rol").value("ADMIN"));
		mockMvc.perform(get("/api/v1/auth/perfil").header("Authorization", "Bearer " + token))
				.andExpect(status().isOk()).andExpect(jsonPath("$.apellidos").value("Persistido"))
				.andExpect(jsonPath("$.region").value("Valparaíso"))
				.andExpect(jsonPath("$.comuna").value("Viña del Mar"))
				.andExpect(jsonPath("$.direccion").value("Dirección guardada 456"));
	}

	@Test
	void perfilPropioExigeAutenticacionYValidaDatos() throws Exception {
		mockMvc.perform(get("/api/v1/auth/perfil")).andExpect(status().isUnauthorized());
		Usuario usuario = crearUsuario(RolUsuario.CLIENTE);
		String token = token(usuario.getCorreo());
		mockMvc.perform(put("/api/v1/auth/perfil").header("Authorization", "Bearer " + token)
				.contentType(MediaType.APPLICATION_JSON).content("{}"))
				.andExpect(status().isBadRequest()).andExpect(jsonPath("$.campos.nombre").exists());
		mockMvc.perform(get("/v3/api-docs")).andExpect(status().isOk())
				.andExpect(jsonPath("$.paths['/api/v1/auth/perfil'].get.responses['200']").exists())
				.andExpect(jsonPath("$.paths['/api/v1/auth/perfil'].put.responses['400']").exists());
	}

	private Usuario crearUsuario(RolUsuario rol) {
		String suffix = UUID.randomUUID().toString().replace("-", "").substring(0, 10);
		String run = String.format("%08dK", java.util.concurrent.ThreadLocalRandom.current().nextInt(10_000_000, 100_000_000));
		return usuarios.saveAndFlush(new Usuario(run, "Usuario", "Prueba",
				"perfil-" + suffix + "@gmail.com", LocalDate.of(1990, 1, 1), "Valparaíso", "Viña del Mar",
				"Dirección inicial 1", encoder.encode("ClavePerfil-Segura-2026"), rol, true));
	}

	private String token(String correo) throws Exception {
		var result = mockMvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
				.content("{\"correo\":\"" + correo + "\",\"password\":\"ClavePerfil-Segura-2026\"}"))
				.andExpect(status().isOk()).andReturn();
		return JsonPath.read(result.getResponse().getContentAsString(), "$.accessToken");
	}
}
