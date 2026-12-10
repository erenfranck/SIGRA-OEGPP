package pe.oegpp.oegpp_backend.dto;

import pe.oegpp.oegpp_backend.entity.MatriculaModulo;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ModuloNotaResponse(
        Long idMatriculaModulo,
        Long idModulo,
        String codigoModulo,
        String modulo,
        Integer orden,
        String estado,
        BigDecimal nota,
        LocalDate fechaInicio,
        LocalDate fechaCulminacion,
        String observaciones) {

    public static ModuloNotaResponse de(MatriculaModulo mm) {
        return new ModuloNotaResponse(mm.getIdMatriculaModulo(),
                mm.getModulo().getIdModulo(), mm.getModulo().getCodigo(), mm.getModulo().getNombre(),
                mm.getModulo().getOrden(), mm.getEstado(), mm.getNota(),
                mm.getFechaInicio(), mm.getFechaCulminacion(), mm.getObservaciones());
    }
}