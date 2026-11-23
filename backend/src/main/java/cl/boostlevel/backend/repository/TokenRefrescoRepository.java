package cl.boostlevel.backend.repository;

import java.util.Optional;
import java.util.UUID;
import java.util.List;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import cl.boostlevel.backend.model.TokenRefresco;

public interface TokenRefrescoRepository extends JpaRepository<TokenRefresco, UUID> {
	List<TokenRefresco> findAllBySesion_Usuario_IdAndRevocadoEnIsNull(UUID usuarioId);

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("select t from TokenRefresco t join fetch t.sesion s join fetch s.usuario where t.tokenHash = :hash")
	Optional<TokenRefresco> buscarParaRotacion(@Param("hash") String hash);
}
