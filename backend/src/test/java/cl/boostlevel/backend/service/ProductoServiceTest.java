package cl.boostlevel.backend.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import cl.boostlevel.backend.dto.producto.ProductoRequest;
import cl.boostlevel.backend.exception.ReglaNegocioException;
import cl.boostlevel.backend.model.Categoria;
import cl.boostlevel.backend.model.Producto;
import cl.boostlevel.backend.repository.CategoriaRepository;
import cl.boostlevel.backend.repository.ProductoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ProductoServiceTest {

	@Mock
	private ProductoRepository productoRepository;

	@Mock
	private CategoriaRepository categoriaRepository;

	@InjectMocks
	private ProductoService productoService;

	@Test
	void creaConCodigoNormalizadoYRelacionaCategoriaActiva() {
		Categoria categoria = new Categoria("cat-3", "Accesorios", true);
		when(productoRepository.existsByCodigoIgnoreCase("AB_1")).thenReturn(false);
		when(categoriaRepository.findByIdAndActivoTrue("cat-3")).thenReturn(Optional.of(categoria));
		when(productoRepository.save(any(Producto.class))).thenAnswer(invocacion -> invocacion.getArgument(0));

		var creado = productoService.crear(new ProductoRequest(" ab_1 ", " Control ", null,
				"img/controlxbox.jpeg", 10_000L, 8_000L, 3, null, "cat-3"));

		assertThat(creado.id()).isEqualTo("AB_1");
		assertThat(creado.codigo()).isEqualTo("AB_1");
		assertThat(creado.nombre()).isEqualTo("Control");
		assertThat(creado.descripcion()).isEmpty();
		assertThat(creado.categoriaNombre()).isEqualTo("Accesorios");
		verify(productoRepository).save(any(Producto.class));
	}

	@Test
	void rechazaOfertaIgualAlPrecioBase() {
		Categoria categoria = new Categoria("cat-3", "Accesorios", true);
		when(productoRepository.existsByCodigoIgnoreCase("AB_2")).thenReturn(false);
		when(categoriaRepository.findByIdAndActivoTrue("cat-3")).thenReturn(Optional.of(categoria));

		assertThatThrownBy(() -> productoService.crear(new ProductoRequest("AB_2", "Control", "",
				"img/controlxbox.jpeg", 10_000L, 10_000L, 3, null, "cat-3")))
				.isInstanceOf(ReglaNegocioException.class)
				.hasMessageContaining("menor al precio base");
 	}
}
