package cl.boostlevel.backend.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import cl.boostlevel.backend.model.DetalleBoleta;


public interface DetalleBoletaRepository extends JpaRepository<DetalleBoleta, UUID> {

	List<DetalleBoleta> findAllByBoleta_IdOrderByPosicionAsc(UUID boletaId);
}
