package pe.oegpp.oegpp_backend.dto;

import pe.oegpp.oegpp_backend.entity.Curso;

import java.time.LocalDate;

public record CursoResponse(
        Long idCurso,
        String codigo,
        String nombre,
        String descripcion,
        Integer horasAcademicas,
        String modalidad,
        String estado,
        LocalDate fechaInicio,
        LocalDate fechaFin) {

    public static CursoResponse de(Curso c) {
        return new CursoResponse(c.getIdCurso(), c.getCodigo(), c.getNombre(), c.getDescripcion(),
                c.getHorasAcademicas(), c.getModalidad(), c.getEstado(),
                c.getFechaInicio(), c.getFechaFin());
    }
}