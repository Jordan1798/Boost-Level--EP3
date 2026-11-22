package cl.boostlevel.backend.service;

import java.io.IOException;
import java.util.Arrays;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

/** Catálogo geográfico validado por la misma fuente de regiones de EP2. */
@Component
public class RegionesEntrega {
	private final Map<String, Set<String>> comunasPorRegion;

	public RegionesEntrega(ObjectMapper objectMapper) {
		try (var input = new ClassPathResource("regiones-entrega.json").getInputStream()) {
			Region[] regiones = objectMapper.readValue(input, Region[].class);
			this.comunasPorRegion = Arrays.stream(regiones).collect(Collectors.toUnmodifiableMap(
					Region::nombre, region -> Arrays.stream(region.comunas()).collect(Collectors.toUnmodifiableSet())));
		} catch (IOException ex) {
			throw new IllegalStateException("No se pudo cargar el catálogo de regiones de entrega.", ex);
		}
	}

	public boolean contiene(String region, String comuna) {
		return comunasPorRegion.getOrDefault(region, Set.of()).contains(comuna);
	}

	private record Region(String nombre, String[] comunas) { }
}
