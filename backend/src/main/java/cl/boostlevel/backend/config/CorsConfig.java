package cl.boostlevel.backend.config;

import java.util.Arrays;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
public class CorsConfig {
	@Bean
	CorsConfigurationSource corsConfigurationSource(
			@Value("${boostlevel.cors.allowed-origins}") String allowedOrigins) {
		List<String> origins = Arrays.stream(allowedOrigins.split(","))
				.map(String::trim).filter(origin -> !origin.isEmpty()).toList();
		if (origins.isEmpty() || origins.contains("*")) {
			throw new IllegalStateException("CORS_ALLOWED_ORIGINS debe contener orígenes explícitos y no puede usar '*'.");
		}
		CorsConfiguration api = new CorsConfiguration();
		api.setAllowedOrigins(origins);
		api.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
		api.setAllowedHeaders(List.of("Authorization", "Content-Type", "Accept"));
		api.setAllowCredentials(false);
		api.setMaxAge(3600L);

		UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
		source.registerCorsConfiguration("/api/v1/**", api);
		return source;
	}
}
