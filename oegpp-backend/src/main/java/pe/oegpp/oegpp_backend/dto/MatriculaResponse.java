package pe.oegpp.oegpp_backend.dto;

import pe.oegpp.oegpp_backend.entity.Cliente;
import pe.oegpp.oegpp_backend.entity.Matricula;

import java.math.BigDecimal;
import java.time.LocalDate;

public record MatriculaResponse(
        Long idMatricula,
        String codigoMatricula,
        Long idCliente,
        String cliente,
        Long idCurso,
        String curso,
        LocalDate fechaMatricula,
        LocalDate fechaInicio,
        LocalDate fechaFin,
        String estado,
        BigDecimal notaFinal,
        String observaciones) {

    public static MatriculaResponse de(Matricula m) {
        Cliente c = m.getCliente();
        String nombre = c.getNombres() + " " + c.getApellidoPaterno()
                + (c.getApellidoMaterno() != null ? " " + c.getApellidoMaterno() : "");
        return new MatriculaResponse(m.getIdMatricula(), m.getCodigoMatricula(),
                c.getIdCliente(), nombre.trim(),
                m.getCurso().getIdCurso(), m.getCurso().getNombre(),
                m.getFechaMatricula(), m.getFechaInicio(), m.getFechaFin(),
                m.getEstado(), m.getNotaFinal(), m.getObservaciones());
    }
}