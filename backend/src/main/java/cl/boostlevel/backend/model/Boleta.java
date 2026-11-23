package cl.boostlevel.backend.model;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "boleta")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Boleta {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID id;

	@Column(name = "intento_id", length = 100, nullable = false, unique = true, updatable = false)
	@NotBlank
	@Size(max = 100)
	private String intentoId;

	@Column(name = "creado_en", nullable = false, updatable = false)
	@NotNull
	private Instant creadoEn;

	@Enumerated(EnumType.STRING)
	@Column(length = 20, nullable = false)
	@NotNull
	private EstadoBoleta estado;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "cliente_id")
	private Usuario cliente;

	@Column(name = "contacto_nombre", length = 50, nullable = false)
	@NotBlank
	@Size(max = 50)
	private String contactoNombre;

	@Column(name = "contacto_apellidos", length = 100, nullable = false)
	@NotBlank
	@Size(max = 100)
	private String contactoApellidos;

	@Column(name = "contacto_correo", length = 100, nullable = false)
	@NotBlank
	@Email
	@Size(max = 100)
	private String contactoCorreo;

	@Enumerated(EnumType.STRING)
	@Column(name = "modalidad_entrega", length = 20, nullable = false)
	@NotNull
	private ModalidadEntrega modalidadEntrega;

	@Column(name = "region_entrega", length = 100, nullable = false)
	private String regionEntrega;

	@Column(name = "comuna_entrega", length = 100, nullable = false)
	private String comunaEntrega;

	@Column(name = "direccion_entrega", length = 300, nullable = false)
	private String direccionEntrega;

	@Column(nullable = false)
	@PositiveOrZero
	private long subtotal;

	@Column(nullable = false)
	@PositiveOrZero
	private long descuento;

	@Column(name = "costo_entrega", nullable = false)
	@PositiveOrZero
	private long costoEntrega;

	@Column(nullable = false)
	@PositiveOrZero
	private long total;

	@OneToMany(mappedBy = "boleta", cascade = CascadeType.PERSIST)
	@OrderBy("posicion ASC")
	private List<DetalleBoleta> detalles = new ArrayList<>();

	public Boleta(String intentoId, Instant creadoEn, EstadoBoleta estado, Usuario cliente,
			String contactoNombre, String contactoApellidos, String contactoCorreo,
			ModalidadEntrega modalidadEntrega, String regionEntrega, String comunaEntrega,
			String direccionEntrega, long subtotal, long descuento, long costoEntrega, long total) {
		this.intentoId = intentoId;
		this.creadoEn = creadoEn;
		this.estado = estado;
		this.cliente = cliente;
		this.contactoNombre = contactoNombre;
		this.contactoApellidos = contactoApellidos;
		this.contactoCorreo = contactoCorreo;
		this.modalidadEntrega = modalidadEntrega;
		this.regionEntrega = regionEntrega;
		this.comunaEntrega = comunaEntrega;
		this.direccionEntrega = direccionEntrega;
		this.subtotal = subtotal;
		this.descuento = descuento;
		this.costoEntrega = costoEntrega;
		this.total = total;
	}

	public void agregarDetalle(DetalleBoleta detalle) {
		detalle.asociarBoleta(this);
		this.detalles.add(detalle);
	}
}
