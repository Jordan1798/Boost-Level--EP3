package cl.boostlevel.backend.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import cl.boostlevel.backend.dto.compra.CompraLineaRequest;
import cl.boostlevel.backend.dto.compra.CompraRequest;
import cl.boostlevel.backend.dto.venta.VentaResponse;
import cl.boostlevel.backend.exception.ReglaNegocioException;
import cl.boostlevel.backend.model.Boleta;
import cl.boostlevel.backend.model.DetalleBoleta;
import cl.boostlevel.backend.model.EstadoBoleta;
import cl.boostlevel.backend.model.ModalidadEntrega;
import cl.boostlevel.backend.model.Producto;
import cl.boostlevel.backend.model.RolUsuario;
import cl.boostlevel.backend.model.Usuario;
import cl.boostlevel.backend.repository.BoletaRepository;
import cl.boostlevel.backend.repository.ProductoRepository;
import cl.boostlevel.backend.repository.UsuarioRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CompraService {
	private static final long MAX_ENTERO_SEGURO = 9_007_199_254_740_991L;
	private final ProductoRepository productos;
	private final BoletaRepository boletas;
	private final UsuarioRepository usuarios;
	private final RegionesEntrega regiones;

	public CompraService(ProductoRepository productos, BoletaRepository boletas,
			UsuarioRepository usuarios, RegionesEntrega regiones) {
		this.productos = productos;
		this.boletas = boletas;
		this.usuarios = usuarios;
		this.regiones = regiones;
	}

	@Transactional
	public ResultadoCompra procesar(CompraRequest request, String correoAutenticado) {
		String intentoId = request.intentoId().trim();
		Usuario cliente = buscarCliente(correoAutenticado);
		var existente = boletas.findByIntentoId(intentoId);
		if (existente.isPresent()) return devolverReintento(existente.get(), request, cliente);

		Map<String, CompraLineaRequest> porProducto = validarLineas(request.items());
		List<Producto> bloqueados = productos.findAllActivosPorIdsConBloqueo(porProducto.keySet());
		if (bloqueados.size() != porProducto.size()) throw conflicto("Uno o más productos ya no están disponibles.");
		Map<String, Producto> productoPorId = new HashMap<>();
		bloqueados.forEach(producto -> productoPorId.put(producto.getId(), producto));

		// Revisa otra vez después de bloquear inventario para evitar procesar dos veces el mismo intento.
		existente = boletas.findByIntentoId(intentoId);
		if (existente.isPresent()) return devolverReintento(existente.get(), request, cliente);

		EntregaNormalizada entrega = validarEntrega(request);
		validarContacto(request);
		String correoContacto = normalizarCorreo(request.contacto().correo());
		List<LineaCalculada> lineas = new ArrayList<>();
		long subtotal = 0;
		int posicion = 0;
		for (CompraLineaRequest linea : request.items()) {
			Producto producto = productoPorId.get(linea.productoId().trim());
			long precioVigente = producto.getPrecioOferta() == null ? producto.getPrecio() : producto.getPrecioOferta();
			if (linea.precioUnitarioConfirmado() != precioVigente) {
				throw new ReglaNegocioException(HttpStatus.CONFLICT,
						"El precio de uno o más productos cambió. Revisa el resumen antes de confirmar.",
						Map.of("productoId", producto.getId()));
			}
			if (linea.cantidad() > producto.getStock()) {
				throw new ReglaNegocioException(HttpStatus.CONFLICT,
						"No hay stock suficiente para uno o más productos.",
						Map.of(producto.getCodigo(), "Stock disponible: " + producto.getStock() + "."));
			}
			long importeLinea = multiplicarSeguro(precioVigente, linea.cantidad());
			subtotal = sumarSeguro(subtotal, importeLinea);
			lineas.add(new LineaCalculada(producto, posicion++, linea.cantidad(), precioVigente, importeLinea));
		}

		ModalidadEntrega modalidad = entrega.modalidad();
		long descuento = aplicaDescuentoDuoc(cliente)
				? BigDecimal.valueOf(subtotal).multiply(new BigDecimal("0.20")).setScale(0, RoundingMode.HALF_UP).longValueExact()
				: 0;
		long costoEntrega = 0; // EP2 establece explícitamente costo cero para domicilio y retiro.
		long total = sumarSeguro(subtotal - descuento, costoEntrega);
		validarResultadoPago(request.resultadoSimulado());

		Boleta boleta = new Boleta(intentoId, Instant.now(), EstadoBoleta.CONFIRMADO, cliente,
				request.contacto().nombre().trim(), request.contacto().apellidos().trim(), correoContacto,
					modalidad, entrega.region(), entrega.comuna(), entrega.direccion(),
					subtotal, descuento, costoEntrega, total);
		for (LineaCalculada linea : lineas) {
			linea.producto().descontarStock(linea.cantidad());
			boleta.agregarDetalle(new DetalleBoleta(linea.producto(), linea.posicion(),
					linea.producto().getCodigo(), linea.producto().getNombre(), linea.producto().getPrecio(),
					linea.precioUnitario(), linea.cantidad(), linea.subtotal()));
		}
		Boleta guardada;
		try { guardada = boletas.saveAndFlush(boleta); }
		catch (DataIntegrityViolationException ex) {
			// Unique(intento_id) es la barrera final ante reintentos concurrentes; toda la transacción revierte.
			throw conflicto("El identificador de intento ya fue utilizado.");
		}
		return new ResultadoCompra(VentaResponse.desde(guardada, guardada.getDetalles()), false);
	}

	@Transactional(readOnly = true)
	public List<VentaResponse> listarMias(String correoAutenticado) {
		Usuario cliente = buscarCliente(correoAutenticado);
		return boletas.findAllByCliente_IdAndEstadoOrderByCreadoEnDesc(cliente.getId(), EstadoBoleta.CONFIRMADO)
				.stream().map(this::respuestaCompleta).toList();
	}

	@Transactional(readOnly = true)
	public VentaResponse obtenerMia(UUID id, String correoAutenticado) {
		Usuario cliente = buscarCliente(correoAutenticado);
		Boleta boleta = boletas.findByIdAndCliente_IdAndEstado(id, cliente.getId(), EstadoBoleta.CONFIRMADO)
				.orElseThrow(() -> new ReglaNegocioException(HttpStatus.NOT_FOUND, "Boleta no encontrada."));
		return respuestaCompleta(boleta);
	}

	private ResultadoCompra devolverReintento(Boleta boleta, CompraRequest request, Usuario cliente) {
		boolean mismoCliente = cliente == null ? boleta.getCliente() == null
				&& boleta.getContactoCorreo().equals(normalizarCorreo(request.contacto().correo()))
				: boleta.getCliente() != null && boleta.getCliente().getId().equals(cliente.getId());
		if (!mismoCliente || !coincideSolicitud(boleta, request)) {
			throw conflicto("El identificador de intento ya está asociado a otra compra.");
		}
		return new ResultadoCompra(VentaResponse.desde(boleta, boleta.getDetalles()), true);
	}

	private boolean coincideSolicitud(Boleta boleta, CompraRequest request) {
		if (!boleta.getContactoNombre().equals(request.contacto().nombre().trim())
				|| !boleta.getContactoApellidos().equals(request.contacto().apellidos().trim())
				|| !boleta.getContactoCorreo().equals(normalizarCorreo(request.contacto().correo()))) return false;
		try {
			EntregaNormalizada entrega = validarEntrega(request);
			if (boleta.getModalidadEntrega() != entrega.modalidad()
					|| !boleta.getRegionEntrega().equals(entrega.region())
					|| !boleta.getComunaEntrega().equals(entrega.comuna())
					|| !boleta.getDireccionEntrega().equals(entrega.direccion())) return false;
		} catch (ReglaNegocioException ex) { return false; }
		if (boleta.getDetalles().size() != request.items().size()) return false;
		Map<String, Integer> cantidades = new HashMap<>();
		boleta.getDetalles().forEach(detalle -> cantidades.put(detalle.getProducto().getId(), detalle.getCantidad()));
		for (CompraLineaRequest linea : request.items()) {
			String productoId = linea.productoId().trim();
			if (!Integer.valueOf(linea.cantidad()).equals(cantidades.get(productoId))) return false;
			var detalle = boleta.getDetalles().stream().filter(d -> d.getProducto().getId().equals(productoId)).findFirst();
			if (detalle.isEmpty() || detalle.get().getPrecioUnitario() != linea.precioUnitarioConfirmado()) return false;
		}
		return true;
	}

	private VentaResponse respuestaCompleta(Boleta boleta) {
		return VentaResponse.desde(boleta, boleta.getDetalles());
	}

	private Usuario buscarCliente(String correo) {
		if (correo == null) return null;
		Usuario usuario = usuarios.findByCorreoIgnoreCaseAndActivoTrue(correo)
				.orElseThrow(() -> new ReglaNegocioException(HttpStatus.UNAUTHORIZED, "No autenticado o sesión inválida."));
		if (usuario.getRol() != RolUsuario.CLIENTE)
			throw new ReglaNegocioException(HttpStatus.FORBIDDEN, "Solo un usuario CLIENTE puede realizar compras.");
		return usuario;
	}

	private Map<String, CompraLineaRequest> validarLineas(List<CompraLineaRequest> items) {
		Set<String> ids = new HashSet<>();
		Map<String, CompraLineaRequest> porId = new HashMap<>();
		for (CompraLineaRequest item : items) {
			String id = item.productoId().trim();
			if (!ids.add(id)) throw new ReglaNegocioException(HttpStatus.BAD_REQUEST,
					"El carrito debe incluir una sola línea por producto.", Map.of("productoId", "Producto duplicado."));
			porId.put(id, item);
		}
		return porId;
	}

	private EntregaNormalizada validarEntrega(CompraRequest request) {
		var entrega = request.entrega();
		ModalidadEntrega modalidad;
		try { modalidad = ModalidadEntrega.valueOf(entrega.modalidadNormalizada()); }
		catch (IllegalArgumentException ex) {
			throw new ReglaNegocioException(HttpStatus.BAD_REQUEST, "Selecciona una modalidad de entrega válida.",
					Map.of("modalidad", "Usa DOMICILIO o RETIRO."));
		}
		if (modalidad == ModalidadEntrega.RETIRO) return new EntregaNormalizada(modalidad, "", "", "");
		String region = trim(entrega.regionId());
		String comuna = trim(entrega.comunaId());
		String direccion = trim(entrega.direccion());
		Map<String, String> campos = new HashMap<>();
		if (region.isEmpty()) campos.put("regionId", "Selecciona una región.");
		if (comuna.isEmpty() || !regiones.contiene(region, comuna)) campos.put("comunaId", "Selecciona una comuna válida para la región.");
		if (direccion.isEmpty()) campos.put("direccion", "Ingresa una dirección.");
		if (!campos.isEmpty()) throw new ReglaNegocioException(HttpStatus.BAD_REQUEST, "Revisa los datos de entrega.", campos);
		return new EntregaNormalizada(modalidad, region, comuna, direccion);
	}

	private void validarContacto(CompraRequest request) {
		String correo = normalizarCorreo(request.contacto().correo());
		if (!correo.matches("^[^\\s@]+@(duoc\\.cl|profesor\\.duoc\\.cl|gmail\\.com)$")) {
			throw new ReglaNegocioException(HttpStatus.BAD_REQUEST,
					"El correo de contacto debe pertenecer a un dominio permitido.",
					Map.of("correo", "Se permiten duoc.cl, profesor.duoc.cl y gmail.com."));
		}
	}

	private void validarResultadoPago(String resultado) {
		if (resultado == null || resultado.isBlank()) throw new ReglaNegocioException(HttpStatus.BAD_REQUEST,
				"Debes indicar el resultado simulado del pago.", Map.of("resultadoSimulado", "Usa aceptado o rechazado."));
		if (resultado.trim().equalsIgnoreCase("rechazado"))
			throw new ReglaNegocioException(HttpStatus.PAYMENT_REQUIRED,
					"El pago de demostración fue rechazado. No se generó la boleta ni se descontó stock.");
		if (!resultado.trim().equalsIgnoreCase("aceptado"))
			throw new ReglaNegocioException(HttpStatus.BAD_REQUEST, "El resultado simulado del pago no es válido.",
					Map.of("resultadoSimulado", "Usa aceptado o rechazado."));
	}

	private boolean aplicaDescuentoDuoc(Usuario cliente) {
		return cliente != null && cliente.isActivo() && cliente.getRol() == RolUsuario.CLIENTE
				&& cliente.getCorreo().toLowerCase(Locale.ROOT).endsWith("@duoc.cl");
	}

	private long multiplicarSeguro(long precio, int cantidad) {
		try {
			long resultado = Math.multiplyExact(precio, cantidad);
			if (resultado > MAX_ENTERO_SEGURO) throw new ArithmeticException();
			return resultado;
		} catch (ArithmeticException ex) { throw totalInvalido(); }
	}

	private long sumarSeguro(long a, long b) {
		try {
			long resultado = Math.addExact(a, b);
			if (resultado > MAX_ENTERO_SEGURO) throw new ArithmeticException();
			return resultado;
		} catch (ArithmeticException ex) { throw totalInvalido(); }
	}

	private ReglaNegocioException totalInvalido() {
		return new ReglaNegocioException(HttpStatus.BAD_REQUEST, "El total excede el rango permitido.");
	}
	private ReglaNegocioException conflicto(String mensaje) { return new ReglaNegocioException(HttpStatus.CONFLICT, mensaje); }
	private String normalizarCorreo(String correo) { return correo.trim().toLowerCase(Locale.ROOT); }
	private String trim(String value) { return value == null ? "" : value.trim(); }

	public record ResultadoCompra(VentaResponse boleta, boolean repetida) { }
	private record LineaCalculada(Producto producto, int posicion, int cantidad, long precioUnitario, long subtotal) { }
	private record EntregaNormalizada(ModalidadEntrega modalidad, String region, String comuna, String direccion) { }
}
