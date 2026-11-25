package cl.boostlevel.backend.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import cl.boostlevel.backend.model.RolUsuario;
import cl.boostlevel.backend.model.Usuario;

public interface UsuarioRepository extends JpaRepository<Usuario, UUID> {

	Optional<Usuario> findByCorreoIgnoreCaseAndActivoTrue(String correo);

	Optional<Usuario> findByIdAndActivoTrue(UUID id);

	Optional<Usuario> findByIdAndCorreoIgnoreCase(UUID id, String correo);

	boolean existsByCorreoIgnoreCase(String correo);

	boolean existsByCorreoIgnoreCaseAndIdNot(String correo, UUID id);

	boolean existsByRunIgnoreCase(String run);

	long countByRolAndActivoTrue(RolUsuario rol);

	List<Usuario> findAllByOrderByApellidosAscNombreAsc();

	List<Usuario> findAllByRolAndActivoTrueOrderByApellidosAsc(RolUsuario rol);
}
