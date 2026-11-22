package cl.boostlevel.backend.repository;

import java.util.Optional;
import java.util.UUID;
import java.util.List;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import cl.boostlevel.backend.model.SesionJwt;

public interface SesionJwtRepository extends JpaRepository<SesionJwt, UUID> {
	@Query("select s from SesionJwt s join fetch s.usuario where s.id = :id and s.revocadoEn is null")
	Optional<SesionJwt> findByIdAndRevocadoEnIsNull(@Param("id") UUID id);
	List<SesionJwt> findAllByUsuario_IdAndRevocadoEnIsNull(UUID usuarioId);
}
