package cl.boostlevel.backend.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import cl.boostlevel.backend.model.Boleta;
import cl.boostlevel.backend.model.EstadoBoleta;

public interface BoletaRepository extends JpaRepository<Boleta, UUID> {

	Optional<Boleta> findByIntentoId(String intentoId);

	List<Boleta> findAllByEstadoOrderByCreadoEnDesc(EstadoBoleta estado);

	List<Boleta> findAllByCliente_IdOrderByCreadoEnDesc(UUID clienteId);

	Optional<Boleta> findByIdAndCliente_Id(UUID id, UUID clienteId);

	List<Boleta> findAllByCliente_IdAndEstadoOrderByCreadoEnDesc(UUID clienteId, EstadoBoleta estado);

	Optional<Boleta> findByIdAndCliente_IdAndEstado(UUID id, UUID clienteId, EstadoBoleta estado);
}
