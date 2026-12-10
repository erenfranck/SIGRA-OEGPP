package pe.oegpp.oegpp_backend.dto;

import pe.oegpp.oegpp_backend.entity.Diploma;

import java.time.LocalDate;

public record DiplomaResponse(
        Long idDiploma,
        Long idMatricula,
        String codigoMatricula,
        String cliente,
        String curso,
        String codigoDiploma,
        String codigoVerificacion,
        LocalDate fechaEmision,
        LocalDate fechaCulminacion,
        Integer horasAcademicas,
        String estado,
        Long idLibro,
        String libro,
        Integer folio,
        String numeroRegistro,
        String observaciones) {

    public static DiplomaResponse de(Diploma d) {
        return new DiplomaResponse(d.getIdDiploma(),
                d.getMatricula().getIdMatricula(), d.getMatricula().getCodigoMatricula(),
                Nombres.completo(d.getMatricula().getCliente()),
                d.getMatricula().getCurso().getNombre(),
                d.getCodigoDiploma(), d.getCodigoVerificacion(),
                d.getFechaEmision(), d.getFechaCulminacion(), d.getHorasAcademicas(),
                d.getEstado(),
                d.getLibro() != null ? d.getLibro().getIdLibro() : null,
                d.getLibro() != null ? d.getLibro().getNombre() : null,
                d.getFolio(), d.getNumeroRegistro(), d.getObservaciones());
    }
}