package cl.boostlevel.backend.service;

import java.util.Map;
import java.util.UUID;

import cl.boostlevel.backend.dto.producto.ImagenProductoResponse;
import cl.boostlevel.backend.exception.ReglaNegocioException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.multipart.MultipartFile;

/** Upload privado del lado servidor. La service role key nunca sale de este proceso. */
@Service
public class SupabaseStorageService {
	private static final long MAX_BYTES = 5L * 1024 * 1024;
	private final RestClient http;
	private final String supabaseUrl;
	private final String bucket;
	private final String storageApiKey;

	public SupabaseStorageService(
			RestClient.Builder builder,
			@Value("${boostlevel.storage.supabase-url:}") String supabaseUrl,
			@Value("${boostlevel.storage.bucket:}") String bucket,
			@Value("${boostlevel.storage.api-key:}") String storageApiKey) {
		this.http = builder.build();
		this.supabaseUrl = quitarSlashFinal(supabaseUrl);
		this.bucket = bucket.trim();
		this.storageApiKey = storageApiKey.trim();
	}

	public ImagenProductoResponse subirProducto(MultipartFile archivo) {
		if (supabaseUrl.isBlank() || bucket.isBlank() || storageApiKey.isBlank()) {
			throw new ReglaNegocioException(HttpStatus.SERVICE_UNAVAILABLE,
					"La carga de imágenes no está configurada en el servidor.");
		}
		boolean claveSecretaNueva = esClaveSecretaNueva(storageApiKey);
		boolean jwtLegacy = esJwtCompacto(storageApiKey);
		if (!claveSecretaNueva && !jwtLegacy) {
			throw new ReglaNegocioException(HttpStatus.SERVICE_UNAVAILABLE,
					"La clave de Storage tiene un formato no compatible.");
		}
		if (!bucket.matches("^[A-Za-z0-9_-]{1,100}$") || !supabaseUrl.matches("^https://[A-Za-z0-9.-]+$")) {
			throw new ReglaNegocioException(HttpStatus.SERVICE_UNAVAILABLE,
					"La configuración del almacenamiento no es válida.");
		}
		if (archivo == null || archivo.isEmpty()) {
			throw invalid("Selecciona una imagen.", "archivo", "El archivo está vacío.");
		}
		if (archivo.getSize() > MAX_BYTES) {
			throw invalid("La imagen supera el límite de 5 MB.", "archivo", "El máximo permitido es 5 MB.");
		}
		byte[] contenido;
		try {
			contenido = archivo.getBytes();
		} catch (Exception ex) {
			throw invalid("No fue posible leer la imagen.", "archivo", "Vuelve a seleccionar el archivo.");
		}
		TipoImagen tipo = detectarTipoReal(contenido);
		if (tipo == null) {
			throw invalid("Formato de imagen inválido.", "archivo", "Usa JPG, JPEG, PNG o WEBP.");
		}
		String nombre = UUID.randomUUID() + "." + tipo.extension();
		String ruta = "productos/" + nombre;
		String objeto = supabaseUrl + "/storage/v1/object/" + bucket + "/" + ruta;
		try {
			var solicitud = http.post().uri(objeto)
					.contentType(MediaType.parseMediaType(tipo.contentType()))
					.header("apikey", storageApiKey)
					.header("x-upsert", "false");
			// sb_secret_* es una API key opaca, no un JWT: solo va en apikey.
			// La service_role legacy sí es un JWT compacto y Storage la admite como Bearer.
			if (jwtLegacy) solicitud.header("Authorization", "Bearer " + storageApiKey);
			solicitud.body(contenido).retrieve().toBodilessEntity();
		} catch (RestClientResponseException ex) {
			// No copiar cuerpos o cabeceras de Storage a logs ni a respuestas públicas.
			throw new ReglaNegocioException(HttpStatus.BAD_GATEWAY,
					"Supabase Storage rechazó la carga. Revisa la configuración del bucket.");
		} catch (Exception ex) {
			throw new ReglaNegocioException(HttpStatus.BAD_GATEWAY,
					"No fue posible completar la carga en Supabase Storage.");
		}
		return new ImagenProductoResponse(supabaseUrl + "/storage/v1/object/public/" + bucket + "/" + ruta);
	}

	private TipoImagen detectarTipoReal(byte[] b) {
		if (b.length >= 3 && u(b[0]) == 0xff && u(b[1]) == 0xd8 && u(b[2]) == 0xff)
			return new TipoImagen("jpg", "image/jpeg");
		if (b.length >= 8 && u(b[0]) == 0x89 && b[1] == 0x50 && b[2] == 0x4e && b[3] == 0x47
				&& b[4] == 0x0d && b[5] == 0x0a && b[6] == 0x1a && b[7] == 0x0a)
			return new TipoImagen("png", "image/png");
		if (b.length >= 12 && b[0] == 'R' && b[1] == 'I' && b[2] == 'F' && b[3] == 'F'
				&& b[8] == 'W' && b[9] == 'E' && b[10] == 'B' && b[11] == 'P')
			return new TipoImagen("webp", "image/webp");
		return null;
	}

	private boolean esClaveSecretaNueva(String key) {
		return key.matches("^sb_secret_[A-Za-z0-9_-]+_[A-Za-z0-9_-]+$");
	}

	private boolean esJwtCompacto(String key) {
		return key.matches("^eyJ[A-Za-z0-9_-]+\\.[A-Za-z0-9_-]+\\.[A-Za-z0-9_-]+$");
	}

	private int u(byte b) { return b & 0xff; }
	private ReglaNegocioException invalid(String message, String field, String detail) {
		return new ReglaNegocioException(HttpStatus.BAD_REQUEST, message, Map.of(field, detail));
	}
	private String quitarSlashFinal(String url) {
		String value = url.trim();
		while (value.endsWith("/")) value = value.substring(0, value.length() - 1);
		return value;
	}
	private record TipoImagen(String extension, String contentType) { }
}
