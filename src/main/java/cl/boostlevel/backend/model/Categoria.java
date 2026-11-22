package cl.boostlevel.backend.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "categoria")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Categoria {

	@Id
	@Column(length = 36, nullable = false, updatable = false)
	private String id;

	@Column(length = 100, nullable = false)
	@NotBlank
	@Size(max = 100)
	private String nombre;

	@Column(nullable = false)
	private boolean activo;

	public Categoria(String id, String nombre, boolean activo) {
		this.id = id;
		this.nombre = nombre;
		this.activo = activo;
	}

	public void cambiarNombre(String nombre) {
		this.nombre = nombre;
	}

	public void desactivar() {
		this.activo = false;
	}

	public void activar() {
		this.activo = true;
	}
}
