package pe.oegpp.oegpp_backend.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

// Libro donde se registra el documento, la página (folio) y el número de registro (ej. FCM-181).
public record EmisionRequest(
        @NotNull(message = "El libro es obligatorio")
        Long idLibro,

        @Positive(message = "La página (folio) debe ser mayor a 0")
        Integer folio,

        @Size(max = 50, message = "El número de registro admite hasta 50 caracteres")
        String numeroRegistro) {
}