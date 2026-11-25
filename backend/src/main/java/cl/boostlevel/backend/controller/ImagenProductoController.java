package cl.boostlevel.backend.controller;

import cl.boostlevel.backend.dto.producto.ImagenProductoResponse;
import cl.boostlevel.backend.exception.ApiError;
import cl.boostlevel.backend.service.SupabaseStorageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/productos/imagenes")
@Tag(name = "Imágenes de productos", description = "Carga imágenes de producto en Supabase Storage. La clave de servicio solo se usa en el backend.")
@SecurityRequirement(name = "bearerAuth")
public class ImagenProductoController {
	private final SupabaseStorageService storage;

	public ImagenProductoController(SupabaseStorageService storage) { this.storage = storage; }

	@PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	@PreAuthorize("hasRole('ADMIN')")
	@Operation(summary = "Subir imagen de producto", description = "Solo ADMIN. Acepta JPG/JPEG, PNG y WEBP hasta 5 MB. Verifica la firma binaria, genera una ruta única y devuelve la URL pública. No modifica productos ni elimina imágenes anteriores.")
	@ApiResponses({
		@ApiResponse(responseCode = "200", description = "Imagen cargada", content = @Content(schema = @Schema(implementation = ImagenProductoResponse.class), examples = @ExampleObject(value = "{\"url\":\"https://proyecto.supabase.co/storage/v1/object/public/boost-level-productos/productos/uuid.webp\"}"))),
		@ApiResponse(responseCode = "400", description = "Archivo vacío, formato inválido o supera 5 MB", content = @Content(schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = "{\"timestamp\":\"2026-11-24T12:00:00Z\",\"status\":400,\"error\":\"Bad Request\",\"message\":\"Formato de imagen inválido.\",\"path\":\"/api/v1/productos/imagenes\",\"campos\":{\"archivo\":\"Usa JPG, JPEG, PNG o WEBP.\"}}"))),
		@ApiResponse(responseCode = "413", description = "La solicitud supera el límite multipart de 6 MB", content = @Content(schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = "{\"status\":413,\"message\":\"La solicitud supera el tamaño máximo permitido para la carga.\",\"campos\":{\"archivo\":\"El máximo permitido es 5 MB.\"}}"))),
		@ApiResponse(responseCode = "401", description = "No autenticado o sesión inválida", content = @Content(schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = "{\"status\":401,\"message\":\"No autenticado o sesión inválida.\",\"campos\":{}}"))),
		@ApiResponse(responseCode = "403", description = "Solo ADMIN puede cargar imágenes", content = @Content(schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = "{\"status\":403,\"message\":\"No tienes los permisos necesarios para acceder a este recurso.\",\"campos\":{}}"))),
		@ApiResponse(responseCode = "502", description = "Error del servicio Storage", content = @Content(schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = "{\"status\":502,\"message\":\"No fue posible completar la carga en Supabase Storage.\",\"campos\":{}}"))),
		@ApiResponse(responseCode = "503", description = "Storage no configurado", content = @Content(schema = @Schema(implementation = ApiError.class), examples = @ExampleObject(value = "{\"status\":503,\"message\":\"La carga de imágenes no está configurada en el servidor.\",\"campos\":{}}")))
	})
	public ImagenProductoResponse subir(@RequestPart("archivo") MultipartFile archivo) {
		return storage.subirProducto(archivo);
	}
}
