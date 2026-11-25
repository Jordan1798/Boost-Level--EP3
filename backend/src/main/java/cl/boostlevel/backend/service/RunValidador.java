package cl.boostlevel.backend.service;

import java.util.Locale;
import java.util.regex.Pattern;
import cl.boostlevel.backend.exception.ReglaNegocioException;
import org.springframework.http.HttpStatus;

/** Normaliza el formato del RUN; no verifica identidad ni el dígito verificador. */
public final class RunValidador {
	private static final Pattern FORMATO = Pattern.compile(
			"^(?:[0-9]{7,8}|[0-9]{1,2}(?:\\.[0-9]{3}){2})-?[0-9Kk]$");
	private static final Pattern CANONICO = Pattern.compile("^[0-9]{7,8}[0-9K]$");
	private static final String MENSAJE = "Ingresa 7 u 8 dígitos y el dígito verificador, con puntos o guion opcionales.";

	private RunValidador() { }

	public static String normalizar(String valor) {
		String run = valor == null ? "" : valor.trim();
		if (!FORMATO.matcher(run).matches()) {
			throw new ReglaNegocioException(HttpStatus.BAD_REQUEST, "El RUN tiene un formato inválido.",
					java.util.Map.of("run", MENSAJE));
		}
		String normalizado = run.replace(".", "").replace("-", "").toUpperCase(Locale.ROOT);
		if (!CANONICO.matcher(normalizado).matches()) {
			throw new ReglaNegocioException(HttpStatus.BAD_REQUEST, "El RUN tiene un formato inválido.",
					java.util.Map.of("run", MENSAJE));
		}
		return normalizado;
	}
}
