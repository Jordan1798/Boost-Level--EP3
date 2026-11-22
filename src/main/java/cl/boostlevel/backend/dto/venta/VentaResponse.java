package cl.boostlevel.backend.dto.venta;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import cl.boostlevel.backend.model.Boleta;
import cl.boostlevel.backend.model.DetalleBoleta;

public record VentaResponse(UUID id, String intentoId, Instant creadoEn, String estado, String clienteCorreo,
		String contactoNombre, String contactoApellidos, String contactoCorreo, String modalidadEntrega,
		String regionEntrega, String comunaEntrega, String direccionEntrega, long subtotal, long descuento,
		long costoEntrega, long total, List<VentaDetalleResponse> detalles) {
	public static VentaResponse desde(Boleta boleta, List<DetalleBoleta> detalles) {
		return new VentaResponse(boleta.getId(), boleta.getIntentoId(), boleta.getCreadoEn(), boleta.getEstado().name(),
				boleta.getCliente() == null ? null : boleta.getCliente().getCorreo(), boleta.getContactoNombre(),
				boleta.getContactoApellidos(), boleta.getContactoCorreo(), boleta.getModalidadEntrega().name(),
				boleta.getRegionEntrega(), boleta.getComunaEntrega(), boleta.getDireccionEntrega(),
				boleta.getSubtotal(), boleta.getDescuento(), boleta.getCostoEntrega(), boleta.getTotal(),
				detalles.stream().map(VentaDetalleResponse::desde).toList());
	}
}
