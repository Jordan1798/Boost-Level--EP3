package cl.boostlevel.backend.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import cl.boostlevel.backend.model.Boleta;
import cl.boostlevel.backend.model.Categoria;
import cl.boostlevel.backend.model.DetalleBoleta;
import cl.boostlevel.backend.model.EstadoBoleta;
import cl.boostlevel.backend.model.ModalidadEntrega;
import cl.boostlevel.backend.model.Producto;
import cl.boostlevel.backend.model.RolUsuario;
import cl.boostlevel.backend.model.Usuario;

@DataJpaTest
@ActiveProfiles("test")
class PersistenciaRepositoryTest {

	@Autowired
	private CategoriaRepository categoriaRepository;

	@Autowired
	private ProductoRepository productoRepository;

	@Autowired
	private UsuarioRepository usuarioRepository;

	@Autowired
	private BoletaRepository boletaRepository;

	@Autowired
	private DetalleBoletaRepository detalleBoletaRepository;

	@Test
	void listaSoloProductosActivosYDetectaStockCritico() {
		Categoria categoria = categoriaRepository.save(new Categoria("cat-3", "Accesorios", true));
		Producto critico = producto("AC001", "Control Xbox", categoria, 2, 2, true);
		Producto agotado = producto("AC002", "Audífonos", categoria, 0, null, true);
		Producto desactivado = producto("AC003", "Producto retirado", categoria, 0, 0, false);
		productoRepository.saveAll(List.of(critico, agotado, desactivado));

		assertThat(productoRepository.findAllByActivoTrueOrderByNombreAsc())
				.extracting(Producto::getCodigo)
				.containsExactly("AC002", "AC001");
		assertThat(productoRepository.findAllByCategoria_IdAndActivoTrueOrderByNombreAsc("cat-3"))
				.hasSize(2);
		assertThat(productoRepository.findAllCriticosActivos())
				.extracting(Producto::getCodigo)
				.containsExactly("AC001");
	}

	@Test
	void buscaUsuariosNormalizadosSinIncluirInactivosEnLogin() {
		Usuario usuario = usuarioRepository.save(new Usuario("12345678K", "Ana", "Pérez",
				"ana@duoc.cl", LocalDate.of(2000, 1, 1), "Metropolitana", "Santiago",
				"Dirección de prueba", "hash-no-real-de-prueba", RolUsuario.CLIENTE, true));
		usuarioRepository.save(new Usuario("123456780", "Cuenta", "Inactiva",
				"inactiva@gmail.com", LocalDate.of(2000, 1, 1), "Metropolitana", "Santiago",
				"Dirección de prueba", "hash-no-real-de-prueba", RolUsuario.CLIENTE, false));

		assertThat(usuarioRepository.findByCorreoIgnoreCaseAndActivoTrue("ANA@DUOC.CL"))
				.contains(usuario);
		assertThat(usuarioRepository.findByCorreoIgnoreCaseAndActivoTrue("inactiva@gmail.com"))
				.isEmpty();
		assertThat(usuarioRepository.existsByRunIgnoreCase("12345678k")).isTrue();
	}

	@Test
	void conservaLaBoletaYLosDatosHistoricosDelProducto() {
		Categoria categoria = categoriaRepository.save(new Categoria("cat-4", "Consolas", true));
		Producto producto = productoRepository.save(producto("CO001", "PlayStation 5", categoria, 6, null, true));
		Usuario cliente = usuarioRepository.save(new Usuario("12345678K", "Ana", "Pérez",
				"ana@duoc.cl", LocalDate.of(2000, 1, 1), "Metropolitana", "Santiago",
				"Dirección de prueba", "hash-no-real-de-prueba", RolUsuario.CLIENTE, true));

		Boleta boleta = new Boleta("intento-ep3-001", Instant.parse("2026-11-22T12:00:00Z"),
				EstadoBoleta.CONFIRMADO, cliente, "Ana", "Pérez", "ana@duoc.cl",
				ModalidadEntrega.RETIRO, "", "", "", 549990, 0, 0, 549990);
		boleta.agregarDetalle(new DetalleBoleta(producto, 0, "CO001", "PlayStation 5",
				549990, 549990, 1, 549990));
		Boleta guardada = boletaRepository.saveAndFlush(boleta);

		producto.actualizarDatos("PlayStation 5 edición nueva", "Descripción actualizada", "img/ps5.webp",
				599990, null, 5, null, categoria);
		producto.desactivar();
		productoRepository.saveAndFlush(producto);

		Boleta recuperada = boletaRepository.findByIntentoId("intento-ep3-001").orElseThrow();
		assertThat(boletaRepository.findAllByCliente_IdOrderByCreadoEnDesc(cliente.getId()))
				.extracting(Boleta::getId)
				.containsExactly(guardada.getId());
		assertThat(detalleBoletaRepository.findAllByBoleta_IdOrderByPosicionAsc(guardada.getId()))
				.singleElement()
				.satisfies(detalle -> {
					assertThat(detalle.getNombreProducto()).isEqualTo("PlayStation 5");
					assertThat(detalle.getPrecioUnitario()).isEqualTo(549990);
					assertThat(detalle.getProducto().isActivo()).isFalse();
				});
		assertThat(recuperada.getTotal()).isEqualTo(549990);
	}

	private Producto producto(String codigo, String nombre, Categoria categoria,
			int stock, Integer umbralCritico, boolean activo) {
		return new Producto(codigo, codigo, nombre, "Descripción", "img/producto.webp",
				1000, null, stock, umbralCritico, activo, categoria);
	}
}
