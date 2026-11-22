package cl.boostlevel.backend.dto.categoria;

import cl.boostlevel.backend.model.Categoria;

public record CategoriaResponse(String id, String nombre, boolean activo) {

	public static CategoriaResponse desde(Categoria categoria) {
		return new CategoriaResponse(categoria.getId(), categoria.getNombre(), categoria.isActivo());
	}
}
