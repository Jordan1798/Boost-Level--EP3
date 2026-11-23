package cl.boostlevel.backend.service;

import java.nio.charset.StandardCharsets;
import java.util.Map;
import cl.boostlevel.backend.exception.ReglaNegocioException;
import org.springframework.http.HttpStatus;

/** Reglas comunes de contraseña; BCrypt solo considera de forma segura hasta 72 bytes. */
public final class PoliticaContrasenas {
	private PoliticaContrasenas() { }

	public static void validar(String password, String campo) {
		if (password == null || password.length() < 12
				|| password.getBytes(StandardCharsets.UTF_8).length > 72) {
			throw new ReglaNegocioException(HttpStatus.BAD_REQUEST,
					"La contraseña debe tener al menos 12 caracteres y no superar 72 bytes.",
					Map.of(campo, "Longitud no permitida."));
		}
	}
}
