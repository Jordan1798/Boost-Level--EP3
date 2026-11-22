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
@Table(name = "token_refresco")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class TokenRefresco {
	@Id @GeneratedValue(strategy = GenerationType.UUID)
	private UUID id;
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "sesion_id", nullable = false)
	private SesionJwt sesion;
	@Column(name = "token_hash", nullable = false, unique = true, length = 64)
	private String tokenHash;
	@Column(name = "creado_en", nullable = false)
	private Instant creadoEn;
	@Column(name = "expira_en", nullable = false)
	private Instant expiraEn;
	@Column(name = "revocado_en")
	private Instant revocadoEn;

	public TokenRefresco(SesionJwt sesion, String tokenHash, Instant creadoEn, Instant expiraEn) {
		this.sesion = sesion; this.tokenHash = tokenHash; this.creadoEn = creadoEn; this.expiraEn = expiraEn;
	}
	public void revocar(Instant instante) { if (revocadoEn == null) revocadoEn = instante; }
	public boolean estaVigente(Instant ahora) { return revocadoEn == null && expiraEn.isAfter(ahora) && sesion.estaVigente(ahora); }
}
