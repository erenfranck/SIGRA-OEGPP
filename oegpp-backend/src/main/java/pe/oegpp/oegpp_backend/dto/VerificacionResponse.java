package pe.oegpp.oegpp_backend.dto;

import java.time.LocalDate;

// Respuesta pública: solo datos mínimos para comprobar un documento.
public record VerificacionResponse(
        boolean valido,
        String tipo,
        String codigo,
        String estado,
        String titular,
        String curso,
        String modulo,
        LocalDate fechaEmision,
        String libro,
        Integer folio,
        String numeroRegistro,
        String mensaje) {
}