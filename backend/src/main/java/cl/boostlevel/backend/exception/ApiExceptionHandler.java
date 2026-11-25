package cl.boostlevel.backend.exception;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

@RestControllerAdvice
public class ApiExceptionHandler {

	@ExceptionHandler(ReglaNegocioException.class)
	public ResponseEntity<ApiError> manejarReglaNegocio(
			ReglaNegocioException ex, HttpServletRequest request) {
		return respuesta(ex.getStatus(), ex.getMessage(), ex.getCampos(), request);
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ApiError> manejarValidacion(
			MethodArgumentNotValidException ex, HttpServletRequest request) {
		Map<String, String> campos = new LinkedHashMap<>();
		for (FieldError error : ex.getBindingResult().getFieldErrors()) {
			campos.putIfAbsent(error.getField(), error.getDefaultMessage());
		}
		return respuesta(HttpStatus.BAD_REQUEST, "Revisa los campos enviados.", campos, request);
	}

	@ExceptionHandler({ HandlerMethodValidationException.class, ConstraintViolationException.class,
			HttpMessageNotReadableException.class })
	public ResponseEntity<ApiError> manejarSolicitudInvalida(Exception ex, HttpServletRequest request) {
		return respuesta(HttpStatus.BAD_REQUEST, "La solicitud contiene datos inválidos.", Map.of(), request);
	}

	@ExceptionHandler(MaxUploadSizeExceededException.class)
	public ResponseEntity<ApiError> manejarTamanoMaximo(MaxUploadSizeExceededException ex, HttpServletRequest request) {
		return respuesta(HttpStatus.PAYLOAD_TOO_LARGE,
				"La solicitud supera el tamaño máximo permitido para la carga.",
				Map.of("archivo", "El máximo permitido es 5 MB."), request);
	}

	@ExceptionHandler(DataIntegrityViolationException.class)
	public ResponseEntity<ApiError> manejarConflictoPersistencia(
			DataIntegrityViolationException ex, HttpServletRequest request) {
		return respuesta(HttpStatus.CONFLICT,
				"La operación entra en conflicto con datos existentes o relacionados.", Map.of(), request);
	}

	@ExceptionHandler(AccessDeniedException.class)
	public ResponseEntity<ApiError> manejarAccesoDenegado(AccessDeniedException ex, HttpServletRequest request) {
		return respuesta(HttpStatus.FORBIDDEN,
				"No tienes los permisos necesarios para acceder a este recurso.", Map.of(), request);
	}

	@ExceptionHandler(Exception.class)
	public ResponseEntity<ApiError> manejarErrorInterno(Exception ex, HttpServletRequest request) {
		return respuesta(HttpStatus.INTERNAL_SERVER_ERROR,
				"Ocurrió un error interno. Intenta nuevamente.", Map.of(), request);
	}

	private ResponseEntity<ApiError> respuesta(HttpStatus status, String mensaje,
			Map<String, String> campos, HttpServletRequest request) {
		ApiError error = new ApiError(Instant.now(), status.value(), status.getReasonPhrase(),
				mensaje, request.getRequestURI(), campos);
		return ResponseEntity.status(status).body(error);
	}
}
