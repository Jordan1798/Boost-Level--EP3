package cl.boostlevel.backend.repository;

import java.util.List;
import java.util.Optional;
import java.util.Collection;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Query;

import cl.boostlevel.backend.model.Producto;

public interface ProductoRepository extends JpaRepository<Producto, String> {

	List<Producto> findAllByActivoTrueOrderByNombreAsc();

	List<Producto> findAllByOrderByNombreAsc();

	Optional<Producto> findByIdAndActivoTrue(String id);

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("select p from Producto p where p.id in :ids and p.activo = true order by p.id")
	List<Producto> findAllActivosPorIdsConBloqueo(@Param("ids") Collection<String> ids);

	Optional<Producto> findByCodigoIgnoreCase(String codigo);

	boolean existsByCodigoIgnoreCase(String codigo);

	List<Producto> findAllByCategoria_IdAndActivoTrueOrderByNombreAsc(String categoriaId);

	boolean existsByCategoria_IdAndActivoTrue(String categoriaId);

	@Query("select p from Producto p where p.activo = true and p.umbralCritico is not null "
			+ "and p.stock <= p.umbralCritico order by p.stock asc")
	List<Producto> findAllCriticosActivos();
}
