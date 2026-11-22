package cl.boostlevel.backend.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import cl.boostlevel.backend.model.Categoria;

public interface CategoriaRepository extends JpaRepository<Categoria, String> {

	List<Categoria> findAllByActivoTrueOrderByNombreAsc();

	List<Categoria> findAllByOrderByNombreAsc();

	Optional<Categoria> findByIdAndActivoTrue(String id);

	boolean existsByNombreIgnoreCase(String nombre);

	boolean existsByNombreIgnoreCaseAndIdNot(String nombre, String id);
}
