package cl.boostlevel.backend.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ImagenProductoSecurityTest {
	@Autowired MockMvc mockMvc;

	@Test
	@WithMockUser(roles = "CLIENTE")
	void clienteNoPuedeSubirImagen() throws Exception {
		MockMultipartFile archivo = new MockMultipartFile("archivo", "image.png", "image/png",
				new byte[] {(byte) 0x89, 0x50, 0x4e, 0x47, 0x0d, 0x0a, 0x1a, 0x0a});
		mockMvc.perform(multipart("/api/v1/productos/imagenes").file(archivo))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.message").value("No tienes los permisos necesarios para acceder a este recurso."));
	}

	@Test
	@WithMockUser(roles = "VENDEDOR")
	void vendedorNoPuedeSubirImagen() throws Exception {
		MockMultipartFile archivo = new MockMultipartFile("archivo", "image.png", "image/png",
				new byte[] {(byte) 0x89, 0x50, 0x4e, 0x47, 0x0d, 0x0a, 0x1a, 0x0a});
		mockMvc.perform(multipart("/api/v1/productos/imagenes").file(archivo))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.message").value("No tienes los permisos necesarios para acceder a este recurso."));
	}

	@Test
	@WithMockUser(roles = "ADMIN")
	void adminPasaLaAutorizacionYSeValidaLaConfiguracionDeStorage() throws Exception {
		MockMultipartFile archivo = new MockMultipartFile("archivo", "image.png", "image/png",
				new byte[] {(byte) 0x89, 0x50, 0x4e, 0x47, 0x0d, 0x0a, 0x1a, 0x0a});
		mockMvc.perform(multipart("/api/v1/productos/imagenes").file(archivo))
				.andExpect(status().isServiceUnavailable());
	}

	@Test
	void cargaExigeAutenticacion() throws Exception {
		MockMultipartFile archivo = new MockMultipartFile("archivo", "image.png", "image/png",
				new byte[] {(byte) 0x89, 0x50, 0x4e, 0x47, 0x0d, 0x0a, 0x1a, 0x0a});
		mockMvc.perform(multipart("/api/v1/productos/imagenes").file(archivo))
				.andExpect(status().isUnauthorized());
	}
}
