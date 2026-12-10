package pe.oegpp.oegpp_backend.dto;

import jakarta.validation.constraints.NotNull;

// Para emitir todos los certificados de una matrícula en el mismo libro.
public record EmisionLoteRequest(
        @NotNull(message = "El libro es obligatorio")
        Long idLibro) {
}