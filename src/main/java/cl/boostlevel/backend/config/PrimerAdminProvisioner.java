package cl.boostlevel.backend.config;

import java.time.LocalDate;
import cl.boostlevel.backend.dto.usuario.UsuarioAdminCreateRequest;
import cl.boostlevel.backend.model.RolUsuario;
import cl.boostlevel.backend.service.UsuarioAdminService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.env.Environment;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/** Provisiona el primer ADMIN una sola vez usando valores provistos fuera del código. */
@Component
@ConditionalOnProperty(name = "boostlevel.bootstrap-admin.enabled", havingValue = "true")
public class PrimerAdminProvisioner implements ApplicationRunner {
	private static final Logger log = LoggerFactory.getLogger(PrimerAdminProvisioner.class);
	private final Environment environment;
	private final UsuarioAdminService usuarios;

	public PrimerAdminProvisioner(Environment environment, UsuarioAdminService usuarios) {
		this.environment = environment;
		this.usuarios = usuarios;
	}

	@Override
	public void run(ApplicationArguments args) {
		UsuarioAdminCreateRequest datos = new UsuarioAdminCreateRequest(
				requerido("BOOTSTRAP_ADMIN_RUN"), requerido("BOOTSTRAP_ADMIN_NOMBRE"),
				requerido("BOOTSTRAP_ADMIN_APELLIDOS"), requerido("BOOTSTRAP_ADMIN_CORREO"),
				LocalDate.parse(requerido("BOOTSTRAP_ADMIN_FECHA_NACIMIENTO")),
				requerido("BOOTSTRAP_ADMIN_REGION"), requerido("BOOTSTRAP_ADMIN_COMUNA"),
				requerido("BOOTSTRAP_ADMIN_DIRECCION"), RolUsuario.ADMIN,
				requerido("BOOTSTRAP_ADMIN_PASSWORD"));
		var creado = usuarios.provisionarPrimerAdmin(datos);
		if (creado == null) log.info("Provisionamiento inicial omitido: ya existe un ADMIN activo.");
		else log.info("Se provisionó el primer ADMIN. Desactiva BOOSTLEVEL_BOOTSTRAP_ADMIN_ENABLED al completar el arranque inicial.");
	}

	private String requerido(String nombre) {
		String valor = environment.getProperty(nombre);
		if (valor == null || valor.isBlank()) {
			throw new IllegalStateException("Falta la variable de entorno requerida para el provisionamiento inicial: " + nombre);
		}
		return valor;
	}
}
