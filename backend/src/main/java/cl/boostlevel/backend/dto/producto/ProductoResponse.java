package cl.boostlevel.backend.dto.producto;

import cl.boostlevel.backend.model.Producto;

public record ProductoResponse(
		String id,
		String codigo,
		String nombre,
		String descripcion,
		String imagen,
		long precio,
		Long precioOferta,
		int stock,
		Integer umbralCritico,
		boolean activo,
		String categoriaId,
		String categoriaNombre) {

	public static ProductoResponse desde(Producto producto) {
		return new ProductoResponse(
				producto.getId(),
				producto.getCodigo(),
				producto.getNombre(),
				producto.getDescripcion(),
				producto.getImagen(),
				producto.getPrecio(),
				producto.getPrecioOferta(),
				producto.getStock(),
				producto.getUmbralCritico(),
				producto.isActivo(),
				producto.getCategoria().getId(),
				producto.getCategoria().getNombre());
	}
}
