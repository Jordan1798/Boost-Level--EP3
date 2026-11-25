package cl.boostlevel.backend.service;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

import cl.boostlevel.backend.dto.producto.ProductoRequest;
import cl.boostlevel.backend.dto.producto.ProductoResponse;
import cl.boostlevel.backend.exception.ReglaNegocioException;
import cl.boostlevel.backend.model.Categoria;
import cl.boostlevel.backend.model.Producto;
import cl.boostlevel.backend.repository.CategoriaRepository;
import cl.boostlevel.backend.repository.ProductoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class ProductoService {

	private static final Pattern CODIGO_VALIDO = Pattern.compile("^[A-Z0-9_-]{3,30}$");
	private static final long MAXIMO_CLP_SEGURO = 9_007_199_254_740_991L;

	private final ProductoRepository productoRepository;
	private final CategoriaRepository categoriaRepository;

	public ProductoService(ProductoRepository productoRepository, CategoriaRepository categoriaRepository) {
		this.productoRepository = productoRepository;
		this.categoriaRepository = categoriaRepository;
	}

	public List<ProductoResponse> listarActivos(String categoriaId) {
		List<Producto> productos;
		if (categoriaId == null || categoriaId.isBlank()) {
			productos = productoRepository.findAllByActivoTrueOrderByNombreAsc();
		} else {
			buscarCategoriaActiva(categoriaId);
			productos = productoRepository.findAllByCategoria_IdAndActivoTrueOrderByNombreAsc(categoriaId);
		}
		return productos.stream().map(ProductoResponse::desde).toList();
	}

	public List<ProductoResponse> listarTodosParaAdministracion() {
		return productoRepository.findAllByOrderByNombreAsc().stream()
				.map(ProductoResponse::desde)
				.toList();
	}

	public ProductoResponse obtenerActivo(String id) {
		return ProductoResponse.desde(buscarActivo(id));
	}

	@Transactional
	public ProductoResponse crear(ProductoRequest request) {
		String codigo = normalizarCodigo(request.codigo());
		validarCodigo(codigo);
		if (productoRepository.existsByCodigoIgnoreCase(codigo)) {
			throw new ReglaNegocioException(HttpStatus.CONFLICT, "Ya existe un producto con ese código.",
					Map.of("codigo", "El código ya existe."));
		}
		Categoria categoria = buscarCategoriaActiva(request.categoriaId());
		validarOferta(request);
		Producto producto = new Producto(codigo, codigo, request.nombre().trim(), descripcion(request),
				request.imagen().trim(), request.precio(), request.precioOferta(), request.stock(),
				request.umbralCritico(), true, categoria);
		return ProductoResponse.desde(productoRepository.save(producto));
	}

	@Transactional
	public ProductoResponse actualizar(String id, ProductoRequest request) {
		Producto producto = productoRepository.findById(id)
				.orElseThrow(() -> new ReglaNegocioException(HttpStatus.NOT_FOUND, "Producto no encontrado."));
		String codigo = normalizarCodigo(request.codigo());
		validarCodigo(codigo);
		if (!producto.getCodigo().equals(codigo)) {
			throw new ReglaNegocioException(HttpStatus.BAD_REQUEST,
					"El código de producto no se puede cambiar.",
					Map.of("codigo", "El código es inmutable."));
		}
		Categoria categoria = buscarCategoriaActiva(request.categoriaId());
		validarOferta(request);
		producto.actualizarDatos(request.nombre().trim(), descripcion(request), request.imagen().trim(),
				request.precio(), request.precioOferta(), request.stock(), request.umbralCritico(), categoria);
		return ProductoResponse.desde(productoRepository.save(producto));
	}

	@Transactional
	public void desactivar(String id) {
		Producto producto = productoRepository.findById(id).orElseThrow(
				() -> new ReglaNegocioException(HttpStatus.NOT_FOUND, "Producto no encontrado."));
		producto.desactivar();
		productoRepository.save(producto);
	}

	@Transactional
	public ProductoResponse cambiarEstado(String id, boolean activo) {
		Producto producto = productoRepository.findById(id).orElseThrow(
				() -> new ReglaNegocioException(HttpStatus.NOT_FOUND, "Producto no encontrado."));
		if (activo && !producto.getCategoria().isActivo()) {
			throw new ReglaNegocioException(HttpStatus.CONFLICT,
					"No se puede activar el producto porque su categoría está inactiva.");
		}
		if (activo) producto.activar(); else producto.desactivar();
		return ProductoResponse.desde(productoRepository.save(producto));
	}

	private Producto buscarActivo(String id) {
		return productoRepository.findByIdAndActivoTrue(id)
				.orElseThrow(() -> new ReglaNegocioException(HttpStatus.NOT_FOUND, "Producto no encontrado."));
	}

	private Categoria buscarCategoriaActiva(String id) {
		return categoriaRepository.findByIdAndActivoTrue(id)
				.orElseThrow(() -> new ReglaNegocioException(HttpStatus.BAD_REQUEST,
						"Selecciona una categoría activa.", Map.of("categoriaId", "La categoría no está activa.")));
	}

	private String normalizarCodigo(String codigo) {
		return codigo.trim().toUpperCase(Locale.ROOT);
	}

	private void validarCodigo(String codigo) {
		if (!CODIGO_VALIDO.matcher(codigo).matches()) {
			throw new ReglaNegocioException(HttpStatus.BAD_REQUEST,
					"El código debe tener entre 3 y 30 letras, números, guiones o guiones bajos.",
					Map.of("codigo", "Formato de código inválido."));
		}
	}

	private void validarOferta(ProductoRequest request) {
		if (request.precio() > MAXIMO_CLP_SEGURO
				|| (request.precioOferta() != null && request.precioOferta() > MAXIMO_CLP_SEGURO)) {
			throw new ReglaNegocioException(HttpStatus.BAD_REQUEST,
					"El precio supera el máximo entero seguro admitido.", Map.of("precio", "Precio fuera de rango."));
		}
		if (request.precioOferta() != null && request.precioOferta() >= request.precio()) {
			throw new ReglaNegocioException(HttpStatus.BAD_REQUEST,
					"El precio de oferta debe ser menor al precio base.",
					Map.of("precioOferta", "La oferta debe ser menor al precio base."));
		}
	}

	private String descripcion(ProductoRequest request) {
		return request.descripcion() == null ? "" : request.descripcion().trim();
	}
}
