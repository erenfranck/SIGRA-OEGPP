package pe.oegpp.oegpp_backend.dto;

import java.util.List;

public record HistoricoResponse(
        ClienteResponse cliente,
        Long idMatricula,
        String codigoMatricula,
        String estadoMatricula,
        List<CertificadoResponse> certificados,
        DiplomaResponse diploma) {
}