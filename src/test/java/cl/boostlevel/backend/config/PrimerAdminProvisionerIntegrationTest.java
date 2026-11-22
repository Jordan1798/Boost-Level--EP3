package cl.boostlevel.backend.config;

import static org.assertj.core.api.Assertions.assertThat;

import cl.boostlevel.backend.model.RolUsuario;
import cl.boostlevel.backend.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest(properties = {
		"boostlevel.bootstrap-admin.enabled=true",
		"BOOTSTRAP_ADMIN_RUN=12345678K",
		"BOOTSTRAP_ADMIN_NOMBRE=Admin",
		"BOOTSTRAP_ADMIN_APELLIDOS=Inicial",
		"BOOTSTRAP_ADMIN_CORREO=bootstrap-test@gmail.com",
		"BOOTSTRAP_ADMIN_FECHA_NACIMIENTO=1980-01-01",
		"BOOTSTRAP_ADMIN_REGION=Valparaíso",
		"BOOTSTRAP_ADMIN_COMUNA=Valparaíso",
		"BOOTSTRAP_ADMIN_DIRECCION=Dirección de prueba 123",
		"BOOTSTRAP_ADMIN_PASSWORD=Prueba-bootstrap-segura-2026",
		"spring.datasource.url=jdbc:h2:mem:bootstrap-provision-test;MODE=PostgreSQL;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE"
})
@ActiveProfiles("test")
class PrimerAdminProvisionerIntegrationTest {
	private static final String PASSWORD_PRUEBA = "Prueba-bootstrap-segura-2026";

	@Autowired UsuarioRepository usuarios;
	@Autowired PasswordEncoder passwordEncoder;

	@Test
	void propertyActivaProvisionamientoDeUnAdminCifradoEnH2() {
		var admins = usuarios.findAllByRolAndActivoTrueOrderByApellidosAsc(RolUsuario.ADMIN);
		assertThat(admins).hasSize(1);
		assertThat(admins.getFirst().getCorreo()).isEqualTo("bootstrap-test@gmail.com");
		assertThat(admins.getFirst().getPasswordHash()).startsWith("$2").isNotEqualTo(PASSWORD_PRUEBA);
		assertThat(passwordEncoder.matches(PASSWORD_PRUEBA, admins.getFirst().getPasswordHash())).isTrue();
	}
}
