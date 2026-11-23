package cl.boostlevel.backend.service;

import java.util.List;
import java.util.UUID;
import cl.boostlevel.backend.dto.venta.VentaResponse;
import cl.boostlevel.backend.exception.ReglaNegocioException;
import cl.boostlevel.backend.model.EstadoBoleta;
import cl.boostlevel.backend.repository.BoletaRepository;
import cl.boostlevel.backend.repository.DetalleBoletaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class VentaLecturaService {
	private final BoletaRepository boletas;
	private final DetalleBoletaRepository detalles;
	public VentaLecturaService(BoletaRepository boletas, DetalleBoletaRepository detalles) {
		this.boletas = boletas;
		this.detalles = detalles;
	}

	public List<VentaResponse> listar() {
		return boletas.findAllByEstadoOrderByCreadoEnDesc(EstadoBoleta.CONFIRMADO).stream()
				.map(boleta -> VentaResponse.desde(boleta, detalles.findAllByBoleta_IdOrderByPosicionAsc(boleta.getId())))
				.toList();
	}

	public VentaResponse obtener(UUID id) {
		var boleta = boletas.findById(id)
				.orElseThrow(() -> new ReglaNegocioException(HttpStatus.NOT_FOUND, "Venta no encontrada."));
		return VentaResponse.desde(boleta, detalles.findAllByBoleta_IdOrderByPosicionAsc(boleta.getId()));
	}
}
