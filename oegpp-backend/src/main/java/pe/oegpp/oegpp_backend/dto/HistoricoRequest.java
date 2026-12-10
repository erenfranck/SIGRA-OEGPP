package pe.oegpp.oegpp_backend.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.util.List;

// Registro de lo que ya está escrito en los libros físicos.
// La persona se indica con idCliente (si ya existe) o con sus datos en "cliente".
public record HistoricoRequest(
        Long idCliente,

        @Valid
        ClienteHistoricoRequest cliente,

        @NotNull(message = "El curso es obligatorio")
        Long idCurso,

        @Valid
        List<CertificadoHistoricoRequest> certificados,

        @Valid
        DiplomaHistoricoRequest diploma) {
}