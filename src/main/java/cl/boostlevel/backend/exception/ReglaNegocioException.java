package cl.boostlevel.backend.exception;

import java.util.Map;

import org.springframework.http.HttpStatus;

public class ReglaNegocioException extends RuntimeException {

	private final HttpStatus status;
	private final Map<String, String> campos;

	public ReglaNegocioException(HttpStatus status, String mensaje) {
		this(status, mensaje, Map.of());
	}

	public ReglaNegocioException(HttpStatus status, String mensaje, Map<String, String> campos) {
		super(mensaje);
		this.status = status;
		this.campos = Map.copyOf(campos);
	}

	public HttpStatus getStatus() {
		return status;
	}

	public Map<String, String> getCampos() {
		return campos;
	}
}
