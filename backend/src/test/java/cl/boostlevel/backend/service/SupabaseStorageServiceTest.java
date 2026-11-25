package cl.boostlevel.backend.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import cl.boostlevel.backend.exception.ReglaNegocioException;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

class SupabaseStorageServiceTest {
	private static final byte[] PNG = new byte[] {
			(byte) 0x89, 0x50, 0x4e, 0x47, 0x0d, 0x0a, 0x1a, 0x0a, 0, 0, 0, 0
	};

	@Test
	void subeImagenPngConNombreUnicoYClaveSoloEnCabecerasDelServidor() {
		RestClient.Builder builder = RestClient.builder();
		MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
		server.expect(requestTo(org.hamcrest.Matchers.matchesPattern(
				"https://project.supabase.co/storage/v1/object/boost-level-productos/productos/[a-f0-9-]+\\.png")))
			.andExpect(method(HttpMethod.POST))
			.andExpect(header("apikey", "service-role-test"))
			.andExpect(header("Authorization", "Bearer service-role-test"))
			.andExpect(header("x-upsert", "false"))
			.andExpect(content().bytes(PNG))
			.andRespond(withSuccess());

		SupabaseStorageService service = new SupabaseStorageService(builder,
				"https://project.supabase.co", "boost-level-productos", "service-role-test");
		var response = service.subirProducto(new MockMultipartFile("archivo", "photo.jpg",
				MediaType.IMAGE_JPEG_VALUE, PNG));

		assertThat(response.url()).matches("https://project\\.supabase\\.co/storage/v1/object/public/boost-level-productos/productos/[a-f0-9-]+\\.png");
		server.verify();
	}

	@Test
	void rechazaExtensionMimeFalsoSiLaFirmaNoEsImagenSoportada() {
		var service = new SupabaseStorageService(RestClient.builder(),
				"https://project.supabase.co", "boost-level-productos", "server-only");
		assertThatThrownBy(() -> service.subirProducto(new MockMultipartFile("archivo", "fake.png",
				MediaType.IMAGE_PNG_VALUE, "not an image".getBytes())))
			.isInstanceOf(ReglaNegocioException.class)
			.hasMessageContaining("Formato de imagen inválido");
	}

	@Test
	void rechazaArchivosSobreCincoMegabytesAntesDeLeerlos() {
		var service = new SupabaseStorageService(RestClient.builder(),
				"https://project.supabase.co", "boost-level-productos", "server-only");
		byte[] oversized = new byte[5 * 1024 * 1024 + 1];
		assertThatThrownBy(() -> service.subirProducto(new MockMultipartFile("archivo", "large.png",
				MediaType.IMAGE_PNG_VALUE, oversized)))
			.isInstanceOf(ReglaNegocioException.class)
			.hasMessageContaining("supera el límite de 5 MB");
	}
}
