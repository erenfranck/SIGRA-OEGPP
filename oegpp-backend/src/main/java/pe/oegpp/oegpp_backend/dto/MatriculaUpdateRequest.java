package pe.oegpp.oegpp_backend.dto;

import java.time.LocalDate;

public record MatriculaUpdateRequest(
        LocalDate fechaInicio,
        LocalDate fechaFin,
        String observaciones) {
}