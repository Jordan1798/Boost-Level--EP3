package cl.boostlevel.backend.dto.producto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "URL pública de una imagen cargada al almacenamiento de productos.")
public record ImagenProductoResponse(
		@Schema(example = "https://proyecto.supabase.co/storage/v1/object/public/boost-level-productos/productos/uuid.webp")
		String url) {
}
