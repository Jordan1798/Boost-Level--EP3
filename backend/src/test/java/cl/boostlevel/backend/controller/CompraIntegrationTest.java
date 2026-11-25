package cl.boostlevel.backend.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadLocalRandom;
import cl.boostlevel.backend.model.Categoria;
import cl.boostlevel.backend.model.Producto;
import cl.boostlevel.backend.model.RolUsuario;
import cl.boostlevel.backend.model.Usuario;
import cl.boostlevel.backend.repository.BoletaRepository;
import cl.boostlevel.backend.repository.CategoriaRepository;
import cl.boostlevel.backend.repository.ProductoRepository;
import cl.boostlevel.backend.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import com.jayway.jsonpath.JsonPath;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class CompraIntegrationTest {
	@Autowired MockMvc mockMvc;
	@Autowired CategoriaRepository categorias;
	@Autowired ProductoRepository productos;
	@Autowired BoletaRepository boletas;
	@Autowired UsuarioRepository usuarios;
	@Autowired PasswordEncoder passwordEncoder;

	@Test
	void invitadoCompraConPrecioOfertaGeneraBoletaHistoricaYDescuentaStockUnaVez() throws Exception {
		Producto producto = crearProducto(6, 30_000, 25_000L);
		String intento = "intento-" + UUID.randomUUID();
		String body = solicitud(intento, producto, 2, 25_000, "aceptado", "RETIRO", "invitado@gmail.com");

		MvcResult primera = mockMvc.perform(post("/api/v1/compras").contentType(MediaType.APPLICATION_JSON).content(body))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.estado").value("CONFIRMADO"))
				.andExpect(jsonPath("$.clienteCorreo").doesNotExist())
				.andExpect(jsonPath("$.subtotal").value(50_000))
				.andExpect(jsonPath("$.descuento").value(0))
				.andExpect(jsonPath("$.costoEntrega").value(0))
				.andExpect(jsonPath("$.total").value(50_000))
				.andExpect(jsonPath("$.detalles[0].precioLista").value(30_000))
				.andExpect(jsonPath("$.detalles[0].precioUnitario").value(25_000))
				.andReturn();
		String boletaId = JsonPath.read(primera.getResponse().getContentAsString(), "$.id");
		mockMvc.perform(post("/api/v1/compras").contentType(MediaType.APPLICATION_JSON).content(body))
				.andExpect(status().isOk()).andExpect(jsonPath("$.id").value(boletaId));

		assertThat(productos.findById(producto.getId()).orElseThrow().getStock()).isEqualTo(4);
		assertThat(boletas.findByIntentoId(intento)).isPresent();
	}

	@Test
	void rechazoPagoYFaltaDeStockNoCreanBoletaNiDescuentanInventario() throws Exception {
		Producto producto = crearProducto(3, 10_000, null);
		String rechazado = "rechazado-" + UUID.randomUUID();
		mockMvc.perform(post("/api/v1/compras").contentType(MediaType.APPLICATION_JSON)
				.content(solicitud(rechazado, producto, 2, 10_000, "rechazado", "DOMICILIO", "invitado@gmail.com")))
				.andExpect(status().isPaymentRequired()).andExpect(jsonPath("$.status").value(402));
		assertThat(boletas.findByIntentoId(rechazado)).isEmpty();
		assertThat(productos.findById(producto.getId()).orElseThrow().getStock()).isEqualTo(3);

		String agotado = "agotado-" + UUID.randomUUID();
		mockMvc.perform(post("/api/v1/compras").contentType(MediaType.APPLICATION_JSON)
				.content(solicitud(agotado, producto, 4, 10_000, "aceptado", "RETIRO", "invitado@gmail.com")))
				.andExpect(status().isConflict()).andExpect(jsonPath("$.campos").exists());
		assertThat(boletas.findByIntentoId(agotado)).isEmpty();
		assertThat(productos.findById(producto.getId()).orElseThrow().getStock()).isEqualTo(3);
	}

	@Test
	void clienteDuocRecibeVeintePorCientoSobreOfertaActualYPuedeConsultarSoloSusBoletas() throws Exception {
		Producto producto = crearProducto(5, 30_000, 25_000L);
		Usuario clienteDuoc = crearCliente("cliente-duoc-" + UUID.randomUUID().toString().substring(0, 8) + "@duoc.cl");
		Usuario otroCliente = crearCliente("cliente-otro-" + UUID.randomUUID().toString().substring(0, 8) + "@gmail.com");
		String tokenDuoc = login(clienteDuoc.getCorreo());
		String tokenOtro = login(otroCliente.getCorreo());
		String intento = "duoc-" + UUID.randomUUID();
		String body = solicitud(intento, producto, 2, 25_000, "aceptado", "RETIRO", clienteDuoc.getCorreo());

		MvcResult creada = mockMvc.perform(post("/api/v1/compras").header("Authorization", "Bearer " + tokenDuoc)
				.contentType(MediaType.APPLICATION_JSON).content(body))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.clienteCorreo").value(clienteDuoc.getCorreo()))
				.andExpect(jsonPath("$.subtotal").value(50_000))
				.andExpect(jsonPath("$.descuento").value(10_000))
				.andExpect(jsonPath("$.total").value(40_000)).andReturn();
		String boletaId = JsonPath.read(creada.getResponse().getContentAsString(), "$.id");

		mockMvc.perform(get("/api/v1/compras/mias").header("Authorization", "Bearer " + tokenDuoc))
				.andExpect(status().isOk()).andExpect(jsonPath("$[0].id").value(boletaId));
		mockMvc.perform(get("/api/v1/compras/mias/{id}", boletaId).header("Authorization", "Bearer " + tokenDuoc))
				.andExpect(status().isOk());
		mockMvc.perform(get("/api/v1/compras/mias/{id}", boletaId).header("Authorization", "Bearer " + tokenOtro))
				.andExpect(status().isNotFound());
		mockMvc.perform(get("/api/v1/admin/ventas").header("Authorization", "Bearer " + tokenDuoc))
				.andExpect(status().isForbidden());
	}

	@Test
	void servidorIgnoraDescuentoEnviadoYProfesorDuocNoRecibeDescuentoDeClienteDuoc() throws Exception {
		Producto producto = crearProducto(4, 30_000, 25_000L);
		Usuario duoc = crearCliente("cliente-seguro-" + UUID.randomUUID().toString().substring(0, 8) + "@duoc.cl");
		String token = login(duoc.getCorreo());
		String intento = "descuento-no-confiable-" + UUID.randomUUID();
		String solicitudManipulada = solicitud(intento, producto, 1, 25_000, "aceptado", "RETIRO", duoc.getCorreo())
				.replace("\"resultadoSimulado\":\"aceptado\"", "\"descuento\":999999,\"total\":1,\"resultadoSimulado\":\"aceptado\"");
		mockMvc.perform(post("/api/v1/compras").header("Authorization", "Bearer " + token)
				.contentType(MediaType.APPLICATION_JSON).content(solicitudManipulada))
				.andExpect(status().isCreated()).andExpect(jsonPath("$.subtotal").value(25_000))
				.andExpect(jsonPath("$.descuento").value(5_000)).andExpect(jsonPath("$.total").value(20_000));

		Usuario docente = crearCliente("docente-" + UUID.randomUUID().toString().substring(0, 8) + "@profesor.duoc.cl");
		String tokenDocente = login(docente.getCorreo());
		mockMvc.perform(post("/api/v1/compras").header("Authorization", "Bearer " + tokenDocente)
				.contentType(MediaType.APPLICATION_JSON)
				.content(solicitud("sin-descuento-" + UUID.randomUUID(), producto, 1, 25_000,
						"aceptado", "RETIRO", docente.getCorreo())))
				.andExpect(status().isCreated()).andExpect(jsonPath("$.descuento").value(0))
				.andExpect(jsonPath("$.total").value(25_000));
	}

	@Test
	void precioModificadoDesdeElResumenRequiereConfirmacionActualizada() throws Exception {
		Producto producto = crearProducto(4, 18_000, null);
		mockMvc.perform(post("/api/v1/compras").contentType(MediaType.APPLICATION_JSON)
				.content(solicitud("cambio-" + UUID.randomUUID(), producto, 1, 17_000,
						"aceptado", "RETIRO", "invitado@gmail.com")))
				.andExpect(status().isConflict()).andExpect(jsonPath("$.message").value(
						"El precio de uno o más productos cambió. Revisa el resumen antes de confirmar."));
		assertThat(productos.findById(producto.getId()).orElseThrow().getStock()).isEqualTo(4);
	}

	@Test
	void comprasSimultaneasConUnaUnidadDeStockSoloConfirmanUna() throws Exception {
		Producto producto = crearProducto(1, 12_000, null);
		String intentoA = "concurrente-a-" + UUID.randomUUID();
		String intentoB = "concurrente-b-" + UUID.randomUUID();
		var inicio = new CountDownLatch(1);
		try (var executor = Executors.newFixedThreadPool(2)) {
			var compraA = executor.submit(() -> {
				inicio.await();
				return mockMvc.perform(post("/api/v1/compras").contentType(MediaType.APPLICATION_JSON)
						.content(solicitud(intentoA, producto, 1, 12_000, "aceptado", "RETIRO", "invitado@gmail.com")))
						.andReturn().getResponse().getStatus();
			});
			var compraB = executor.submit(() -> {
				inicio.await();
				return mockMvc.perform(post("/api/v1/compras").contentType(MediaType.APPLICATION_JSON)
						.content(solicitud(intentoB, producto, 1, 12_000, "aceptado", "RETIRO", "invitado@gmail.com")))
						.andReturn().getResponse().getStatus();
			});
			inicio.countDown();
			int statusA = compraA.get();
			int statusB = compraB.get();
			assertThat(List.of(statusA, statusB)).containsExactlyInAnyOrder(201, 409);
		}
		assertThat(productos.findById(producto.getId()).orElseThrow().getStock()).isZero();
		assertThat(boletas.findByIntentoId(intentoA).isPresent() ^ boletas.findByIntentoId(intentoB).isPresent()).isTrue();
	}

	@Test
	void rutasDeCompraYEsquemaDeErrorAparecenEnOpenApi() throws Exception {
		mockMvc.perform(get("/v3/api-docs"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.paths['/api/v1/compras'].post.responses['201']").exists())
				.andExpect(jsonPath("$.paths['/api/v1/compras'].post.responses['402']").exists())
				.andExpect(jsonPath("$.paths['/api/v1/compras/mias'].get.responses['403']").exists())
				.andExpect(jsonPath("$.components.schemas.CompraRequest").exists())
				.andExpect(jsonPath("$.components.schemas.ApiError").exists());
	}

	@Test
	void vendedorNoPuedeRealizarCompraComoCliente() throws Exception {
		Producto producto = crearProducto(2, 15_000, null);
		Usuario vendedor = crearUsuario("vendedor-compra-" + UUID.randomUUID().toString().substring(0, 8) + "@gmail.com",
				RolUsuario.VENDEDOR);
		String token = login(vendedor.getCorreo());
		mockMvc.perform(post("/api/v1/compras").header("Authorization", "Bearer " + token)
				.contentType(MediaType.APPLICATION_JSON)
				.content(solicitud("vendedor-" + UUID.randomUUID(), producto, 1, 15_000,
						"aceptado", "RETIRO", vendedor.getCorreo())))
				.andExpect(status().isForbidden()).andExpect(jsonPath("$.message")
						.value("Solo un usuario CLIENTE puede realizar compras."));
		assertThat(productos.findById(producto.getId()).orElseThrow().getStock()).isEqualTo(2);
	}

	@Test
	void corsAdmiteElOrigenDeDesarrolloYRechazaOrigenNoConfigurado() throws Exception {
		mockMvc.perform(options("/api/v1/compras")
				.header("Origin", "http://localhost:5173")
				.header("Access-Control-Request-Method", "POST")
				.header("Access-Control-Request-Headers", "authorization,content-type"))
				.andExpect(status().isOk())
				.andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.header()
						.string("Access-Control-Allow-Origin", "http://localhost:5173"));
		mockMvc.perform(options("/api/v1/productos")
				.header("Origin", "http://127.0.0.1:5173")
				.header("Access-Control-Request-Method", "GET"))
				.andExpect(status().isOk())
				.andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.header()
						.string("Access-Control-Allow-Origin", "http://127.0.0.1:5173"));
		mockMvc.perform(options("/api/v1/compras")
				.header("Origin", "https://evil.example")
				.header("Access-Control-Request-Method", "POST"))
				.andExpect(status().isForbidden())
				.andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.header()
						.doesNotExist("Access-Control-Allow-Origin"));
	}

	private Producto crearProducto(int stock, long precio, Long oferta) {
		String sufijo = UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
		Categoria categoria = categorias.saveAndFlush(new Categoria("CAT" + sufijo, "Categoría prueba " + sufijo, true));
		return productos.saveAndFlush(new Producto("P" + sufijo, "P" + sufijo, "Producto de prueba",
				"Descripción de prueba", "img/prueba.png", precio, oferta, stock, null, true, categoria));
	}

	private Usuario crearCliente(String correo) {
		return crearUsuario(correo, RolUsuario.CLIENTE);
	}

	private Usuario crearUsuario(String correo, RolUsuario rol) {
		String run = String.format("%07dK", ThreadLocalRandom.current().nextInt(10_000_000));
		return usuarios.saveAndFlush(new Usuario(run, "Cliente", "Compra", correo, LocalDate.of(1990, 1, 1),
				"Valparaíso", "Valparaíso", "Dirección de prueba",
				passwordEncoder.encode("ClaveCompra-Segura-2026"), rol, true));
	}

	private String login(String correo) throws Exception {
		MvcResult result = mockMvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
				.content("{\"correo\":\"%s\",\"password\":\"ClaveCompra-Segura-2026\"}".formatted(correo)))
				.andExpect(status().isOk()).andReturn();
		return JsonPath.read(result.getResponse().getContentAsString(), "$.accessToken");
	}

	private String solicitud(String intento, Producto producto, int cantidad, long precioConfirmado,
			String resultado, String modalidad, String correo) {
		String datosEntrega = modalidad.equalsIgnoreCase("DOMICILIO")
				? ",\"regionId\":\"Valparaíso\",\"comunaId\":\"Valparaíso\",\"direccion\":\"Dirección de prueba 123\""
				: "";
		return """
				{"intentoId":"%s","items":[{"productoId":"%s","cantidad":%d,"precioUnitarioConfirmado":%d}],
				 "contacto":{"nombre":"Comprador","apellidos":"Prueba","correo":"%s"},
				 "entrega":{"modalidad":"%s"%s},"resultadoSimulado":"%s"}
				""".formatted(intento, producto.getId(), cantidad, precioConfirmado, correo, modalidad, datosEntrega, resultado);
	}
}
