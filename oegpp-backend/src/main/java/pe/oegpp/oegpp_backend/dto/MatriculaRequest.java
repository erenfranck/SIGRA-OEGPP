package pe.oegpp.oegpp_backend.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record MatriculaRequest(
        @NotNull(message = "El cliente es obligatorio")
        Long idCliente,

        @NotNull(message = "El curso es obligatorio")
        Long idCurso,

        LocalDate fechaInicio,
        LocalDate fechaFin,
        String observaciones) {
}