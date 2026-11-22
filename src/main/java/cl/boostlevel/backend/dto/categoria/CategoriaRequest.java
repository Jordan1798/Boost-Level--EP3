package cl.boostlevel.backend.dto.categoria;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CategoriaRequest(
		@NotBlank(message = "El nombre de categoría es obligatorio.")
		@Size(max = 100, message = "El nombre admite hasta 100 caracteres.")
		String nombre) {
}
