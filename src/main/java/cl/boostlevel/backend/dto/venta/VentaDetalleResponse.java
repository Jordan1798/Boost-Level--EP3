package cl.boostlevel.backend.dto.venta;

import java.util.UUID;
import cl.boostlevel.backend.model.DetalleBoleta;

public record VentaDetalleResponse(UUID id, int posicion, String codigoProducto, String nombreProducto,
		long precioLista, long precioUnitario, int cantidad, long subtotal) {
	public static VentaDetalleResponse desde(DetalleBoleta detalle) {
		return new VentaDetalleResponse(detalle.getId(), detalle.getPosicion(), detalle.getCodigoProducto(),
				detalle.getNombreProducto(), detalle.getPrecioLista(), detalle.getPrecioUnitario(),
				detalle.getCantidad(), detalle.getSubtotal());
	}
}
