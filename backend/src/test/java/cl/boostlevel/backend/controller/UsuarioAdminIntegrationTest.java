package cl.boostlevel.backend.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import cl.boostlevel.backend.model.RolUsuario;
import cl.boostlevel.backend.model.SesionJwt;
import cl.boostlevel.backend.model.TokenRefresco;
import cl.boostlevel.backend.model.Usuario;
import cl.boostlevel.backend.model.SesionJwt;
import cl.boostlevel.backend.model.TokenRefresco;
import cl.boostlevel.backend.dto.usuario.UsuarioAdminCreateRequest;
import cl.boostlevel.backend.repository.SesionJwtRepository;
import cl.boostlevel.backend.repository.TokenRefrescoRepository;
import cl.boostlevel.backend.repository.UsuarioRepository;
import cl.boostlevel.backend.service.UsuarioAdminService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.test.web.servlet.MockMvc;
import com.jayway.jsonpath.JsonPath;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class UsuarioAdminIntegrationTest {
	@Autowired MockMvc mockMvc;
	@Autowired UsuarioRepository usuarios;
	@Autowired SesionJwtRepository sesiones;
	@Autowired TokenRefrescoRepository refreshTokens;
	@Autowired PasswordEncoder passwordEncoder;
	@Autowired UsuarioAdminService usuarioAdminService;

	@Test
	void usuariosSoloSonAccesiblesParaAdmin() throws Exception {
		mockMvc.perform(get("/api/v1/admin/usuarios")).andExpect(status().isUnauthorized());
		mockMvc.perform(get("/api/v1/admin/ventas")).andExpect(status().isUnauthorized());
		mockMvc.perform(post("/api/v1/admin/usuarios").contentType(MediaType.APPLICATION_JSON)
				.content("{}"))
				.andExpect(status().isUnauthorized());
	}

	@Test
	@WithMockUser(roles = "ADMIN")
	void swaggerDocumentaTodosLosEndpointsDeUsuariosYNoExponeHashesEnElModeloRespuesta() throws Exception {
		mockMvc.perform(get("/v3/api-docs"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.paths['/api/v1/admin/usuarios'].get.responses['200']").exists())
				.andExpect(jsonPath("$.paths['/api/v1/admin/usuarios'].get.responses['401']").exists())
				.andExpect(jsonPath("$.paths['/api/v1/admin/usuarios'].get.responses['403']").exists())
				.andExpect(jsonPath("$.paths['/api/v1/admin/usuarios'].post.responses['201']").exists())
				.andExpect(jsonPath("$.paths['/api/v1/admin/usuarios'].post.responses['409']").exists())
				.andExpect(jsonPath("$.paths['/api/v1/admin/usuarios/{id}'].put.responses['404']").exists())
				.andExpect(jsonPath("$.paths['/api/v1/admin/usuarios/{id}'].delete.responses['204']").exists())
				.andExpect(jsonPath("$.paths['/api/v1/admin/ventas'].get.responses['200']").exists())
				.andExpect(jsonPath("$.paths['/api/v1/admin/ventas/{id}'].get.responses['404']").exists())
				.andExpect(jsonPath("$.components.schemas.UsuarioAdminResponse.properties.password").doesNotExist())
				.andExpect(jsonPath("$.components.schemas.UsuarioAdminResponse.properties.passwordHash").doesNotExist());
	}

	@Test
	@WithMockUser(roles = "VENDEDOR")
	void vendedorSoloPuedeLeerProductosYNoPuedeVerUsuariosNiAdministrarCategorias() throws Exception {
		mockMvc.perform(get("/api/v1/admin/productos")).andExpect(status().isOk());
		mockMvc.perform(get("/api/v1/admin/ventas")).andExpect(status().isOk());
		mockMvc.perform(get("/api/v1/admin/ventas/{id}", UUID.randomUUID())).andExpect(status().isNotFound());
		mockMvc.perform(get("/api/v1/admin/usuarios")).andExpect(status().isForbidden())
				.andExpect(jsonPath("$.message").value("No tienes los permisos necesarios para acceder a este recurso."));
		mockMvc.perform(get("/api/v1/admin/categorias")).andExpect(status().isForbidden());
		mockMvc.perform(post("/api/v1/productos").contentType(MediaType.APPLICATION_JSON).content("{}"))
				.andExpect(status().isForbidden());
		mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post("/api/v1/admin/ventas"))
				.andExpect(status().isForbidden());
	}

	@Test
	@WithMockUser(roles = "CLIENTE")
	void clienteNoPuedeAsignarRolesAdministrativos() throws Exception {
		mockMvc.perform(post("/api/v1/admin/usuarios").contentType(MediaType.APPLICATION_JSON).content("{}"))
				.andExpect(status().isForbidden());
	}

	@Test
	void provisionInicialCreaSoloUnAdminYNoGuardaPasswordPlano() {
		String password = "ProvisionInicial-Admin-2026";
		var datos = new UsuarioAdminCreateRequest(runUnico(), "Admin", "Inicial", correoUnico(),
				LocalDate.of(1988, 4, 20), "Valparaíso", "Valparaíso", "Dirección 55",
				RolUsuario.CLIENTE, password);
		var provisionado = usuarioAdminService.provisionarPrimerAdmin(datos);
		assertThat(provisionado.rol()).isEqualTo(RolUsuario.ADMIN);
		assertThat(usuarios.findById(provisionado.id()).orElseThrow().getPasswordHash())
				.startsWith("$2").isNotEqualTo(password);
		var segundoIntento = usuarioAdminService.provisionarPrimerAdmin(new UsuarioAdminCreateRequest(
				runUnico(), "Otro", "Admin", correoUnico(), LocalDate.of(1988, 4, 20),
				"Valparaíso", "Valparaíso", "Dirección 99", RolUsuario.ADMIN, password));
		assertThat(segundoIntento).isNull();
		assertThat(usuarios.countByRolAndActivoTrue(RolUsuario.ADMIN)).isEqualTo(1);
	}

	@Test
	@WithMockUser(roles = "ADMIN")
	void adminCreaUsuarioConHashYRespuestaSinCredenciales() throws Exception {
		String correo = correoUnico();
		String password = "AdminGestion-2026-segura";
		String body = """
				{"run":"%s","nombre":"Nuevo","apellidos":"Vendedor","correo":"%s",
				 "fechaNacimiento":"2000-03-10","region":"Valparaíso","comuna":"Valparaíso",
				 "direccion":"Dirección 123","rol":"VENDEDOR","password":"%s"}
				""".formatted(runUnico(), correo, password);
		var response = mockMvc.perform(post("/api/v1/admin/usuarios")
				.contentType(MediaType.APPLICATION_JSON).content(body))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.rol").value("VENDEDOR"))
				.andExpect(jsonPath("$.activo").value(true))
				.andExpect(jsonPath("$.password").doesNotExist())
				.andExpect(jsonPath("$.passwordHash").doesNotExist())
				.andReturn();
		var saved = usuarios.findByCorreoIgnoreCaseAndActivoTrue(correo).orElseThrow();
		assertThat(saved.getPasswordHash()).startsWith("$2").isNotEqualTo(password);
		assertThat(passwordEncoder.matches(password, saved.getPasswordHash())).isTrue();
		String correoRespuesta = JsonPath.read(response.getResponse().getContentAsString(), "$.correo");
		assertThat(correoRespuesta).isEqualTo(correo);
		mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put(
				"/api/v1/admin/usuarios/{id}", saved.getId())
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"nombre":"Nuevo","apellidos":"Vendedor","correo":"%s",
						 "fechaNacimiento":"2000-03-10","region":"Valparaíso","comuna":"Valparaíso",
						 "direccion":"Dirección 123","rol":"ADMIN"}
						""".formatted(correo)))
				.andExpect(status().isOk()).andExpect(jsonPath("$.rol").value("ADMIN"))
				.andExpect(jsonPath("$.passwordHash").doesNotExist());
	}

	@Test
	@WithMockUser(roles = "ADMIN")
	void adminAceptaRunConSeparadoresYLoAlmacenaNormalizado() throws Exception {
		String correo = correoUnico();
		String canonico = runUnico();
		String conSeparadores = canonico.substring(0, 1) + "." + canonico.substring(1, 4) + "."
				+ canonico.substring(4, 7) + "-" + canonico.substring(7);
		mockMvc.perform(post("/api/v1/admin/usuarios").contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"run":"%s","nombre":"Nuevo","apellidos":"Cliente","correo":"%s",
						 "fechaNacimiento":"2000-03-10","region":"Valparaíso","comuna":"Valparaíso",
						 "direccion":"Dirección 123","rol":"CLIENTE","password":"AdminGestion-2026-segura"}
						""".formatted(conSeparadores.toLowerCase(), correo)))
				.andExpect(status().isCreated()).andExpect(jsonPath("$.run").value(canonico));
	}

	@Test
	@WithMockUser(roles = "ADMIN")
	void noPermiteDesactivarAlUltimoAdminActivo() throws Exception {
		Usuario admin = guardarUsuario(RolUsuario.ADMIN, true);
		mockMvc.perform(delete("/api/v1/admin/usuarios/{id}", admin.getId()))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.message").value("No se puede desactivar ni degradar al último ADMIN activo."));
		assertThat(usuarios.findById(admin.getId()).orElseThrow().isActivo()).isTrue();
	}

	@Test
	@WithMockUser(username = "admin-propio@gmail.com", roles = "ADMIN")
	void noPermiteQueElAdminDesactiveSuPropiaCuenta() throws Exception {
		Usuario admin = usuarios.saveAndFlush(new Usuario(runUnico(), "Admin", "Propio",
				"admin-propio@gmail.com", LocalDate.of(1988, 4, 20), "Valparaíso", "Valparaíso",
				"Dirección 55", passwordEncoder.encode("Clave-segura-2026"), RolUsuario.ADMIN, true));
		mockMvc.perform(patch("/api/v1/admin/usuarios/{id}/estado", admin.getId())
				.contentType(MediaType.APPLICATION_JSON).content("{\"activo\":false}"))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.message").value("No puedes desactivar tu propia cuenta."));
		assertThat(usuarios.findById(admin.getId()).orElseThrow().isActivo()).isTrue();
	}

	@Test
	@WithMockUser(roles = "ADMIN")
	void puedeReactivarUsuarioYLaBajaPrevistaRevocaLasSesiones() throws Exception {
		Usuario admin = guardarUsuario(RolUsuario.ADMIN, true);
		Usuario cliente = guardarUsuario(RolUsuario.CLIENTE, true);
		Instant ahora = Instant.now();
		SesionJwt sesion = sesiones.saveAndFlush(new SesionJwt(cliente, ahora, ahora.plusSeconds(3600)));

		mockMvc.perform(patch("/api/v1/admin/usuarios/{id}/estado", cliente.getId())
				.contentType(MediaType.APPLICATION_JSON).content("{\"activo\":false}"))
				.andExpect(status().isOk()).andExpect(jsonPath("$.activo").value(false))
				.andExpect(jsonPath("$.passwordHash").doesNotExist());
		assertThat(sesiones.findById(sesion.getId()).orElseThrow().getRevocadoEn()).isNotNull();

		mockMvc.perform(patch("/api/v1/admin/usuarios/{id}/estado", cliente.getId())
				.contentType(MediaType.APPLICATION_JSON).content("{\"activo\":true}"))
				.andExpect(status().isOk()).andExpect(jsonPath("$.activo").value(true));
		assertThat(usuarios.findById(admin.getId()).orElseThrow().isActivo()).isTrue();
	}

	@Test
	@WithMockUser(roles = "ADMIN")
	void bajaLogicaRevocaSesionesYRefreshTokens() throws Exception {
		Usuario admin = guardarUsuario(RolUsuario.ADMIN, true);
		Usuario cliente = guardarUsuario(RolUsuario.CLIENTE, true);
		Instant ahora = Instant.now();
		SesionJwt sesion = sesiones.saveAndFlush(new SesionJwt(cliente, ahora, ahora.plusSeconds(3600)));
		TokenRefresco refresh = refreshTokens.saveAndFlush(new TokenRefresco(sesion,
				"a".repeat(64), ahora, ahora.plusSeconds(3600)));

		mockMvc.perform(delete("/api/v1/admin/usuarios/{id}", cliente.getId()))
				.andExpect(status().isNoContent());
		assertThat(usuarios.findById(cliente.getId()).orElseThrow().isActivo()).isFalse();
		assertThat(sesiones.findById(sesion.getId()).orElseThrow().getRevocadoEn()).isNotNull();
		assertThat(refreshTokens.findById(refresh.getId()).orElseThrow().getRevocadoEn()).isNotNull();
		assertThat(usuarios.findById(admin.getId()).orElseThrow().isActivo()).isTrue();
	}

	@Test
	@WithMockUser(roles = "ADMIN")
	void adminRestablecePasswordSinCambiarPerfilNiRolYRevocaSesiones() throws Exception {
		Usuario cliente = guardarUsuario(RolUsuario.CLIENTE, true);
		String passwordAnterior = "Anterior-Segura-2026";
		cliente.cambiarPasswordHash(passwordEncoder.encode(passwordAnterior));
		usuarios.saveAndFlush(cliente);
		Instant ahora = Instant.now();
		SesionJwt sesionA = sesiones.saveAndFlush(new SesionJwt(cliente, ahora, ahora.plusSeconds(3600)));
		SesionJwt sesionB = sesiones.saveAndFlush(new SesionJwt(cliente, ahora, ahora.plusSeconds(3600)));
		TokenRefresco refresh = refreshTokens.saveAndFlush(new TokenRefresco(sesionA,
				"b".repeat(64), ahora, ahora.plusSeconds(3600)));
		String passwordNueva = "Nueva-Clave-Segura-2026";

		mockMvc.perform(patch("/api/v1/admin/usuarios/{id}/password", cliente.getId())
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"nuevaPassword\":\"%s\"}".formatted(passwordNueva)))
				.andExpect(status().isNoContent());

		Usuario actualizado = usuarios.findById(cliente.getId()).orElseThrow();
		assertThat(passwordEncoder.matches(passwordNueva, actualizado.getPasswordHash())).isTrue();
		assertThat(passwordEncoder.matches(passwordAnterior, actualizado.getPasswordHash())).isFalse();
		assertThat(actualizado.getRol()).isEqualTo(RolUsuario.CLIENTE);
		assertThat(actualizado.getCorreo()).isEqualTo(cliente.getCorreo());
		assertThat(sesiones.findById(sesionA.getId()).orElseThrow().getRevocadoEn()).isNotNull();
		assertThat(sesiones.findById(sesionB.getId()).orElseThrow().getRevocadoEn()).isNotNull();
		assertThat(refreshTokens.findById(refresh.getId()).orElseThrow().getRevocadoEn()).isNotNull();
	}

	@Test
	@WithMockUser(roles = "CLIENTE")
	void soloAdminPuedeRestablecerPasswordAdministrativamente() throws Exception {
		Usuario cliente = guardarUsuario(RolUsuario.CLIENTE, true);
		mockMvc.perform(patch("/api/v1/admin/usuarios/{id}/password", cliente.getId())
				.contentType(MediaType.APPLICATION_JSON).content("{\"nuevaPassword\":\"Nueva-Clave-Segura-2026\"}"))
				.andExpect(status().isForbidden());
	}

	@Test
	@WithMockUser(roles = "ADMIN")
	void passwordAdministrativaValidaLongitudYUsuarioActivo() throws Exception {
		Usuario cliente = guardarUsuario(RolUsuario.CLIENTE, false);
		mockMvc.perform(patch("/api/v1/admin/usuarios/{id}/password", cliente.getId())
				.contentType(MediaType.APPLICATION_JSON).content("{\"nuevaPassword\":\"corta\"}"))
				.andExpect(status().isBadRequest());
		mockMvc.perform(patch("/api/v1/admin/usuarios/{id}/password", cliente.getId())
				.contentType(MediaType.APPLICATION_JSON).content("{\"nuevaPassword\":\"Nueva-Clave-Segura-2026\"}"))
				.andExpect(status().isNotFound());
	}

	private Usuario guardarUsuario(RolUsuario rol, boolean activo) {
		return usuarios.saveAndFlush(new Usuario(runUnico(), "Nombre", "Apellido", correoUnico(),
				LocalDate.of(1990, 1, 1), "Valparaíso", "Valparaíso", "Dirección 123",
				passwordEncoder.encode("ClaveDePrueba-Segura-2026"), rol, activo));
	}

	private String correoUnico() { return "usuario-" + UUID.randomUUID().toString().substring(0, 8) + "@gmail.com"; }
	private String runUnico() { return String.format("%07dK", ThreadLocalRandom.current().nextInt(10_000_000)); }
}
