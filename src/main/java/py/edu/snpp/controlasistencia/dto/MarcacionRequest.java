package py.edu.snpp.controlasistencia.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record MarcacionRequest(
        @NotNull(message = "El id del empleado es obligatorio")
        Long empleadoId,

        @Size(max = 200, message = "La observación admite hasta 200 caracteres")
        String observacion
) {}
