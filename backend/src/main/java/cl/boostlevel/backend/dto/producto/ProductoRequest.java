package cl.boostlevel.backend.dto.producto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record ProductoRequest(
		@NotBlank(message = "El código es obligatorio.")
		@Size(max = 30, message = "El código admite hasta 30 caracteres.")
		String codigo,
		@NotBlank(message = "El nombre es obligatorio.")
		@Size(max = 100, message = "El nombre admite hasta 100 caracteres.")
		String nombre,
		@Size(max = 500, message = "La descripción admite hasta 500 caracteres.")
		String descripcion,
		@NotBlank(message = "Indica una ruta de imagen.")
		@Pattern(regexp = "^(img/[a-zA-Z0-9_.-]+|https://[A-Za-z0-9.-]+\\.supabase\\.co/storage/v1/object/public/[A-Za-z0-9_-]+/productos/[A-Fa-f0-9-]+\\.(jpg|png|webp))$", message = "La imagen debe ser una ruta local existente o una URL pública de Supabase Storage.")
		@Size(max = 200, message = "La ruta de imagen admite hasta 200 caracteres.")
		String imagen,
		@NotNull(message = "El precio es obligatorio.")
		@PositiveOrZero(message = "El precio debe ser mayor o igual a cero.")
		@Max(value = 9007199254740991L, message = "El precio supera el máximo admitido.")
		Long precio,
		@PositiveOrZero(message = "El precio de oferta debe ser mayor o igual a cero.")
		@Max(value = 9007199254740991L, message = "El precio de oferta supera el máximo admitido.")
		Long precioOferta,
		@NotNull(message = "El stock es obligatorio.")
		@PositiveOrZero(message = "El stock debe ser mayor o igual a cero.")
		Integer stock,
		@PositiveOrZero(message = "El umbral crítico debe ser mayor o igual a cero.")
		Integer umbralCritico,
		@NotBlank(message = "Selecciona una categoría.")
		@Size(max = 36, message = "El identificador de categoría no es válido.")
		String categoriaId) {
}
