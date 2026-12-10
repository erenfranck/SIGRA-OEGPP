package pe.oegpp.oegpp_backend.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record HistorialResponse(
        ClienteResponse cliente,
        List<MatriculaHistorial> matriculas,
        List<Responsable> responsables
        ) {

    public record Responsable(
            String tipo,
            Long idRegistro,
            String usuario,
            String nombre,
            String fechaHora) {
    }

    public record MatriculaHistorial(
            Long idMatricula,
            String codigoMatricula,
            String curso,
            String estado,
            LocalDate fechaMatricula,
            LocalDate fechaFin,
            BigDecimal notaFinal,
            List<ModuloHistorial> modulos,
            DiplomaResponse diploma) {
    }

    public record ModuloHistorial(
            Long idModulo,
            String codigoModulo,
            String modulo,
            Integer orden,
            String estado,
            BigDecimal nota,
            LocalDate fechaCulminacion,
            CertificadoResponse certificado) {
    }
}