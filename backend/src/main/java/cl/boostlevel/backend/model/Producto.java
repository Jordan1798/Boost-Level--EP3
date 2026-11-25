package cl.boostlevel.backend.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "producto")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Producto {

	@Id
	@Column(length = 30, nullable = false, updatable = false)
	private String id;

	@Column(length = 30, nullable = false, unique = true, updatable = false)
	@NotBlank
	@Pattern(regexp = "^[A-Z0-9_-]{3,30}$")
	private String codigo;

	@Column(length = 100, nullable = false)
	@NotBlank
	@Size(max = 100)
	private String nombre;

	@Column(length = 500, nullable = false)
	@Size(max = 500)
	private String descripcion;

	@Column(length = 200, nullable = false)
	@NotBlank
	@Pattern(regexp = "^(img/[a-zA-Z0-9_.-]+|https://[A-Za-z0-9.-]+\\.supabase\\.co/storage/v1/object/public/[A-Za-z0-9_-]+/productos/[A-Fa-f0-9-]+\\.(jpg|png|webp))$")
	private String imagen;

	@Column(nullable = false)
	@PositiveOrZero
	private long precio;

	@Column(name = "precio_oferta")
	@PositiveOrZero
	private Long precioOferta;

	@Column(nullable = false)
	@PositiveOrZero
	private int stock;

	@Column(name = "umbral_critico")
	@PositiveOrZero
	private Integer umbralCritico;

	@Column(nullable = false)
	private boolean activo;

	@Version
	@Column(nullable = false)
	private long version;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "categoria_id", nullable = false)
	private Categoria categoria;

	public Producto(String id, String codigo, String nombre, String descripcion, String imagen,
			long precio, Long precioOferta, int stock, Integer umbralCritico,
			boolean activo, Categoria categoria) {
		this.id = id;
		this.codigo = codigo;
		this.nombre = nombre;
		this.descripcion = descripcion;
		this.imagen = imagen;
		this.precio = precio;
		this.precioOferta = precioOferta;
		this.stock = stock;
		this.umbralCritico = umbralCritico;
		this.activo = activo;
		this.categoria = categoria;
	}

	public void descontarStock(int cantidad) {
		if (cantidad <= 0 || cantidad > stock) {
			throw new IllegalArgumentException("La cantidad debe ser positiva y no superar el stock disponible.");
		}
		stock -= cantidad;
	}

	public void actualizarDatos(String nombre, String descripcion, String imagen, long precio,
			Long precioOferta, int stock, Integer umbralCritico, Categoria categoria) {
		this.nombre = nombre;
		this.descripcion = descripcion;
		this.imagen = imagen;
		this.precio = precio;
		this.precioOferta = precioOferta;
		this.stock = stock;
		this.umbralCritico = umbralCritico;
		this.categoria = categoria;
	}

	public void desactivar() {
		this.activo = false;
	}

	public void activar() {
		this.activo = true;
	}

	public boolean esCritico() {
		return activo && umbralCritico != null && stock <= umbralCritico;
	}
}
