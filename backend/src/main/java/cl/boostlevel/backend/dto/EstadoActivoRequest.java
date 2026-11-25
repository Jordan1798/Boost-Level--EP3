package cl.boostlevel.backend.dto;

import jakarta.validation.constraints.NotNull;

public record EstadoActivoRequest(@NotNull Boolean activo) {
}
