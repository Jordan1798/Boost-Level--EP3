package cl.boostlevel.backend.model;

import java.time.Instant;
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
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "sesion_jwt")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class SesionJwt {
	@Id @GeneratedValue(strategy = GenerationType.UUID)
	private UUID id;
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "usuario_id", nullable = false)
	private Usuario usuario;
	@Column(name = "creado_en", nullable = false)
	private Instant creadoEn;
	@Column(name = "expira_en", nullable = false)
	private Instant expiraEn;
	@Column(name = "revocado_en")
	private Instant revocadoEn;

	public SesionJwt(Usuario usuario, Instant creadoEn, Instant expiraEn) {
		this.usuario = usuario; this.creadoEn = creadoEn; this.expiraEn = expiraEn;
	}
	public void revocar(Instant instante) { if (revocadoEn == null) revocadoEn = instante; }
	public boolean estaVigente(Instant ahora) { return revocadoEn == null && expiraEn.isAfter(ahora) && usuario.isActivo(); }
}
