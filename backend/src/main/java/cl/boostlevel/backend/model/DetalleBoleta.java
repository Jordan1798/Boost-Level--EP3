package cl.boostlevel.backend.model;

import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "detalle_boleta", uniqueConstraints = {
		@UniqueConstraint(name = "uk_detalle_boleta_producto", columnNames = { "boleta_id", "producto_id" }),
		@UniqueConstraint(name = "uk_detalle_boleta_posicion", columnNames = { "boleta_id", "posicion" })
})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class DetalleBoleta {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "boleta_id", nullable = false)
	private Boleta boleta;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "producto_id", nullable = false, updatable = false)
	private Producto producto;

	@Column(nullable = false, updatable = false)
	private int posicion;

	@Column(name = "codigo_producto", length = 30, nullable = false, updatable = false)
	@NotBlank
	@Size(max = 30)
	private String codigoProducto;

	@Column(name = "nombre_producto", length = 100, nullable = false, updatable = false)
	@NotBlank
	@Size(max = 100)
	private String nombreProducto;

	@Column(name = "precio_lista", nullable = false, updatable = false)
	@PositiveOrZero
	private long precioLista;

	@Column(name = "precio_unitario", nullable = false, updatable = false)
	@PositiveOrZero
	private long precioUnitario;

	@Column(nullable = false, updatable = false)
	@Positive
	private int cantidad;

	@Column(nullable = false, updatable = false)
	@PositiveOrZero
	private long subtotal;

	public DetalleBoleta(Producto producto, int posicion, String codigoProducto,
			String nombreProducto, long precioLista, long precioUnitario,
			int cantidad, long subtotal) {
		this.producto = producto;
		this.posicion = posicion;
		this.codigoProducto = codigoProducto;
		this.nombreProducto = nombreProducto;
		this.precioLista = precioLista;
		this.precioUnitario = precioUnitario;
		this.cantidad = cantidad;
		this.subtotal = subtotal;
	}

	void asociarBoleta(Boleta boleta) {
		this.boleta = boleta;
	}
}
