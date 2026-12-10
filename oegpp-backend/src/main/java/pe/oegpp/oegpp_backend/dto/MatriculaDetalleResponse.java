package pe.oegpp.oegpp_backend.dto;

import java.util.List;

public record MatriculaDetalleResponse(
        MatriculaResponse matricula,
        List<ModuloNotaResponse> modulos) {
}