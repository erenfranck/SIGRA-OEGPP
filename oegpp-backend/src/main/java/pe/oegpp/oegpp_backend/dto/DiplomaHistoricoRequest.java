package pe.oegpp.oegpp_backend.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

// Una línea del libro de diplomas.
public record DiplomaHistoricoRequest(
        @NotNull(message = "El libro es obligatorio")
        Long idLibro,

        @Positive(message = "La página (folio) debe ser mayor a 0")
        Integer folio,

        @Size(max = 50, message = "El número de registro admite hasta 50 caracteres")
        String numeroRegistro,

        @NotNull(message = "La fecha de emisión es obligatoria")
        @PastOrPresent(message = "La fecha de emisión no puede ser futura")
        LocalDate fechaEmision,

        @Positive(message = "Las horas deben ser mayores a 0")
        Integer horasAcademicas) {
}