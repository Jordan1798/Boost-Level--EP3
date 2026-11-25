package cl.boostlevel.backend.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import cl.boostlevel.backend.model.Producto;
import cl.boostlevel.backend.repository.ProductoRepository;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class CatalogoCrudIntegrationTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ProductoRepository productoRepository;

	@Test
	void permiteLecturaPublicaYProtegeEscrituras() throws Exception {
		mockMvc.perform(get("/api/v1/categorias")).andExpect(status().isOk());
		mockMvc.perform(post("/api/v1/categorias")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"nombre\":\"Bloqueada\"}"))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.message").value("No autenticado o sesión inválida."))
				.andExpect(jsonPath("$.status").value(401));
		mockMvc.perform(get("/api/v1/admin/productos")).andExpect(status().isUnauthorized());
	}

	@Test
	@WithMockUser
	void swaggerOpenApiEstaDisponible() throws Exception {
		MvcResult resultado = mockMvc.perform(get("/v3/api-docs"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.info.title").value("Boost Level API"))
				.andExpect(jsonPath("$.paths['/api/v1/productos']").exists())
			.andExpect(jsonPath("$.paths['/api/v1/productos/imagenes'].post.responses['200']").exists())
			.andExpect(jsonPath("$.paths['/api/v1/productos/{id}/estado'].patch.responses['409']").exists())
				.andExpect(jsonPath("$.paths['/api/v1/auth/registro'].post.responses['400'].content['application/json'].schema.$ref")
						.value("#/components/schemas/ApiError"))
				.andExpect(jsonPath("$.paths['/api/v1/auth/refresh'].post.description").exists())
				.andExpect(jsonPath("$.components.securitySchemes.bearerAuth.scheme").value("bearer"))
				.andExpect(jsonPath("$.components.securitySchemes.bearerAuth.bearerFormat").value("JWT"))
				.andExpect(jsonPath("$.components.securitySchemes.basicAuth").doesNotExist())
				.andReturn();
		assertThat(resultado.getResponse().getContentAsString()).contains("\"status\":400");
	}

	@Test
	@WithMockUser(roles = "VENDEDOR")
	void vendedorPuedeLeerCatalogoAdministrativoPeroNoModificarlo() throws Exception {
		mockMvc.perform(get("/api/v1/admin/productos")).andExpect(status().isOk());
		mockMvc.perform(post("/api/v1/categorias").contentType(MediaType.APPLICATION_JSON)
				.content("{\"nombre\":\"Sin permiso\"}"))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.message").value(
						"No tienes los permisos necesarios para acceder a este recurso."));
		mockMvc.perform(patch("/api/v1/productos/SIN1/estado").contentType(MediaType.APPLICATION_JSON)
				.content("{\"activo\":true}"))
				.andExpect(status().isForbidden());
	}

	@Test
	@WithMockUser(roles = "ADMIN")
	void ejecutaCrudYBajaLogicaSinEliminarHistorialDelCatalogo() throws Exception {
		MvcResult categoriaCreada = mockMvc.perform(post("/api/v1/categorias")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"nombre\":\"  Temporal EP3  \"}"))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.nombre").value("Temporal EP3"))
				.andReturn();
		String categoriaId = JsonPath.read(categoriaCreada.getResponse().getContentAsString(), "$.id");

		mockMvc.perform(put("/api/v1/categorias/{id}", categoriaId)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"nombre\":\"Temporal Editada\"}"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.nombre").value("Temporal Editada"));

		String productoJson = """
				{"codigo":" t01 ","nombre":"Producto de prueba","descripcion":"Prueba",
				 "imagen":"img/logo.svg","precio":10000,"precioOferta":8000,
				 "stock":3,"umbralCritico":1,"categoriaId":"%s"}
				""".formatted(categoriaId);
		mockMvc.perform(post("/api/v1/productos").contentType(MediaType.APPLICATION_JSON).content(productoJson))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id").value("T01"))
				.andExpect(jsonPath("$.categoriaNombre").value("Temporal Editada"));

		mockMvc.perform(put("/api/v1/productos/T01").contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"codigo":"T01","nombre":"Producto actualizado","descripcion":"Editado",
						 "imagen":"img/logo.svg","precio":12000,"precioOferta":null,
						 "stock":5,"umbralCritico":2,"categoriaId":"%s"}
						""".formatted(categoriaId)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.nombre").value("Producto actualizado"));

		mockMvc.perform(put("/api/v1/productos/T01").contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"codigo":"T02","nombre":"Producto actualizado","descripcion":"Editado",
						 "imagen":"img/logo.svg","precio":12000,"precioOferta":null,
						 "stock":5,"umbralCritico":2,"categoriaId":"%s"}
						""".formatted(categoriaId)))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.campos.codigo").value("El código es inmutable."));

		String imagenStorage = "https://project.supabase.co/storage/v1/object/public/boost-level-productos/productos/123e4567-e89b-12d3-a456-426614174000.webp";
		mockMvc.perform(put("/api/v1/productos/T01").contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"codigo":"T01","nombre":"Producto actualizado","descripcion":"Editado",
						 "imagen":"%s","precio":12000,"precioOferta":null,
						 "stock":5,"umbralCritico":2,"categoriaId":"%s"}
						""".formatted(imagenStorage, categoriaId)))
				.andExpect(status().isOk()).andExpect(jsonPath("$.imagen").value(imagenStorage));

		mockMvc.perform(delete("/api/v1/categorias/{id}", categoriaId))
				.andExpect(status().isConflict());

		mockMvc.perform(delete("/api/v1/productos/T01")).andExpect(status().isNoContent());
		Producto inactivo = productoRepository.findById("T01").orElseThrow();
		assertThat(inactivo.isActivo()).isFalse();

		String catalogoPublico = mockMvc.perform(get("/api/v1/productos"))
				.andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
		List<String> codigosPublicos = JsonPath.read(catalogoPublico, "$[*].codigo");
		assertThat(codigosPublicos).doesNotContain("T01");
		String catalogoAdmin = mockMvc.perform(get("/api/v1/admin/productos"))
				.andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
		List<String> codigosAdmin = JsonPath.read(catalogoAdmin, "$[*].codigo");
		assertThat(codigosAdmin).contains("T01");

		mockMvc.perform(patch("/api/v1/productos/T01/estado").contentType(MediaType.APPLICATION_JSON)
				.content("{\"activo\":true}"))
				.andExpect(status().isOk()).andExpect(jsonPath("$.activo").value(true));
		String reactivados = mockMvc.perform(get("/api/v1/productos")).andExpect(status().isOk())
				.andReturn().getResponse().getContentAsString();
		assertThat((List<String>) JsonPath.read(reactivados, "$[*].codigo")).contains("T01");
		mockMvc.perform(patch("/api/v1/productos/T01/estado").contentType(MediaType.APPLICATION_JSON)
				.content("{\"activo\":false}"))
				.andExpect(status().isOk()).andExpect(jsonPath("$.activo").value(false));
		mockMvc.perform(patch("/api/v1/categorias/{id}/estado", categoriaId).contentType(MediaType.APPLICATION_JSON)
				.content("{\"activo\":false}"))
				.andExpect(status().isOk()).andExpect(jsonPath("$.activo").value(false));
		mockMvc.perform(patch("/api/v1/productos/T01/estado").contentType(MediaType.APPLICATION_JSON)
				.content("{\"activo\":true}"))
				.andExpect(status().isConflict());
		mockMvc.perform(patch("/api/v1/categorias/{id}/estado", categoriaId).contentType(MediaType.APPLICATION_JSON)
				.content("{\"activo\":true}"))
				.andExpect(status().isOk()).andExpect(jsonPath("$.activo").value(true));
		mockMvc.perform(patch("/api/v1/productos/T01/estado").contentType(MediaType.APPLICATION_JSON)
				.content("{\"activo\":true}"))
				.andExpect(status().isOk()).andExpect(jsonPath("$.activo").value(true));
		mockMvc.perform(get("/api/v1/productos/T01")).andExpect(status().isOk());

		mockMvc.perform(delete("/api/v1/productos/T01")).andExpect(status().isNoContent());
		mockMvc.perform(delete("/api/v1/categorias/{id}", categoriaId)).andExpect(status().isNoContent());
		mockMvc.perform(get("/api/v1/productos/T01")).andExpect(status().isNotFound());
		mockMvc.perform(get("/api/v1/categorias/{id}", categoriaId)).andExpect(status().isNotFound());
	}

	@Test
	@WithMockUser(roles = "ADMIN")
	void respondeErroresDeValidacionCon400() throws Exception {
		mockMvc.perform(post("/api/v1/categorias").contentType(MediaType.APPLICATION_JSON)
				.content("{\"nombre\":\"   \"}"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.campos.nombre").exists());
	}
}
