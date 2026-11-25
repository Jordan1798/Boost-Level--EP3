package cl.boostlevel.backend.model;

import java.time.LocalDate;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "usuario")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Usuario {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID id;

	@Column(length = 10, nullable = false, unique = true, updatable = false)
	@NotBlank
	@Pattern(regexp = "^[0-9]{7,8}[0-9K]$")
	private String run;

	@Column(length = 50, nullable = false)
	@NotBlank
	@Size(max = 50)
	private String nombre;

	@Column(length = 100, nullable = false)
	@NotBlank
	@Size(max = 100)
	private String apellidos;

	@Column(length = 100, nullable = false, unique = true)
	@NotBlank
	@Email
	@Size(max = 100)
	private String correo;

	@Column(name = "fecha_nacimiento", nullable = false)
	@NotNull
	private LocalDate fechaNacimiento;

	@Column(length = 100, nullable = false)
	@NotBlank
	@Size(max = 100)
	private String region;

	@Column(length = 100, nullable = false)
	@NotBlank
	@Size(max = 100)
	private String comuna;

	@Column(length = 300, nullable = false)
	@NotBlank
	@Size(max = 300)
	private String direccion;

	@JsonIgnore
	@Column(name = "password_hash", length = 255, nullable = false)
	@NotBlank
	private String passwordHash;

	@Enumerated(EnumType.STRING)
	@Column(length = 20, nullable = false)
	@NotNull
	private RolUsuario rol;

	@Column(nullable = false)
	private boolean activo;

	public Usuario(String run, String nombre, String apellidos, String correo,
			LocalDate fechaNacimiento, String region, String comuna, String direccion,
			String passwordHash, RolUsuario rol, boolean activo) {
		this.run = run;
		this.nombre = nombre;
		this.apellidos = apellidos;
		this.correo = correo;
		this.fechaNacimiento = fechaNacimiento;
		this.region = region;
		this.comuna = comuna;
		this.direccion = direccion;
		this.passwordHash = passwordHash;
		this.rol = rol;
		this.activo = activo;
	}

	public void cambiarDatos(String nombre, String apellidos, String region,
			String comuna, String direccion) {
		this.nombre = nombre;
		this.apellidos = apellidos;
		this.region = region;
		this.comuna = comuna;
		this.direccion = direccion;
	}

	public void actualizarAdministrativamente(String nombre, String apellidos, String correo,
			LocalDate fechaNacimiento, String region, String comuna, String direccion, RolUsuario rol) {
		this.nombre = nombre;
		this.apellidos = apellidos;
		this.correo = correo;
		this.fechaNacimiento = fechaNacimiento;
		this.region = region;
		this.comuna = comuna;
		this.direccion = direccion;
		this.rol = rol;
	}

	public void cambiarPasswordHash(String passwordHash) {
		this.passwordHash = passwordHash;
	}

	public void desactivar() {
		this.activo = false;
	}

	public void activar() {
		this.activo = true;
	}
}
