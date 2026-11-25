package cl.boostlevel.backend.service;

import java.util.List;
import java.util.UUID;

import cl.boostlevel.backend.dto.categoria.CategoriaRequest;
import cl.boostlevel.backend.dto.categoria.CategoriaResponse;
import cl.boostlevel.backend.exception.ReglaNegocioException;
import cl.boostlevel.backend.model.Categoria;
import cl.boostlevel.backend.repository.CategoriaRepository;
import cl.boostlevel.backend.repository.ProductoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class CategoriaService {

	private final CategoriaRepository categoriaRepository;
	private final ProductoRepository productoRepository;

	public CategoriaService(CategoriaRepository categoriaRepository, ProductoRepository productoRepository) {
		this.categoriaRepository = categoriaRepository;
		this.productoRepository = productoRepository;
	}

	public List<CategoriaResponse> listarActivas() {
		return categoriaRepository.findAllByActivoTrueOrderByNombreAsc().stream()
				.map(CategoriaResponse::desde)
				.toList();
	}

	public List<CategoriaResponse> listarTodasParaAdministracion() {
		return categoriaRepository.findAllByOrderByNombreAsc().stream()
				.map(CategoriaResponse::desde)
				.toList();
	}

	public CategoriaResponse obtenerActiva(String id) {
		return CategoriaResponse.desde(buscarActiva(id));
	}

	@Transactional
	public CategoriaResponse crear(CategoriaRequest request) {
		String nombre = normalizarNombre(request.nombre());
		if (categoriaRepository.existsByNombreIgnoreCase(nombre)) {
			throw conflictoNombre();
		}
		Categoria categoria = new Categoria(UUID.randomUUID().toString(), nombre, true);
		return CategoriaResponse.desde(categoriaRepository.save(categoria));
	}

	@Transactional
	public CategoriaResponse actualizar(String id, CategoriaRequest request) {
		Categoria categoria = categoriaRepository.findById(id)
				.orElseThrow(() -> new ReglaNegocioException(HttpStatus.NOT_FOUND, "Categoría no encontrada."));
		String nombre = normalizarNombre(request.nombre());
		if (categoriaRepository.existsByNombreIgnoreCaseAndIdNot(nombre, id)) {
			throw conflictoNombre();
		}
		categoria.cambiarNombre(nombre);
		return CategoriaResponse.desde(categoriaRepository.save(categoria));
	}

	@Transactional
	public void desactivar(String id) {
		Categoria categoria = categoriaRepository.findById(id)
				.orElseThrow(() -> new ReglaNegocioException(HttpStatus.NOT_FOUND, "Categoría no encontrada."));
		if (!categoria.isActivo()) return;
		if (productoRepository.existsByCategoria_IdAndActivoTrue(id)) {
			throw new ReglaNegocioException(HttpStatus.CONFLICT,
					"La categoría tiene productos activos. Reasígnalos antes de desactivarla.");
		}
		categoria.desactivar();
		categoriaRepository.save(categoria);
	}

	@Transactional
	public CategoriaResponse cambiarEstado(String id, boolean activo) {
		Categoria categoria = categoriaRepository.findById(id)
				.orElseThrow(() -> new ReglaNegocioException(HttpStatus.NOT_FOUND, "Categoría no encontrada."));
		if (activo) categoria.activar();
		else {
			if (productoRepository.existsByCategoria_IdAndActivoTrue(id)) {
				throw new ReglaNegocioException(HttpStatus.CONFLICT,
						"La categoría tiene productos activos. Reasígnalos o desactívalos antes de desactivarla.");
			}
			categoria.desactivar();
		}
		return CategoriaResponse.desde(categoriaRepository.save(categoria));
	}

	private Categoria buscarActiva(String id) {
		return categoriaRepository.findByIdAndActivoTrue(id)
				.orElseThrow(() -> new ReglaNegocioException(HttpStatus.NOT_FOUND, "Categoría no encontrada."));
	}

	private String normalizarNombre(String nombre) {
		return nombre.trim();
	}

	private ReglaNegocioException conflictoNombre() {
		return new ReglaNegocioException(HttpStatus.CONFLICT,
				"Ya existe una categoría con ese nombre.",
				java.util.Map.of("nombre", "La categoría ya existe."));
	}
}
