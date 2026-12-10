package pe.oegpp.oegpp_backend.dto;

import pe.oegpp.oegpp_backend.entity.Modulo;

public record ModuloResponse(
        Long idModulo,
        Long idCurso,
        String codigo,
        String nombre,
        String descripcion,
        Integer orden,
        Integer horasAcademicas,
        String estado) {

    public static ModuloResponse de(Modulo m) {
        return new ModuloResponse(m.getIdModulo(), m.getCurso().getIdCurso(), m.getCodigo(),
                m.getNombre(), m.getDescripcion(), m.getOrden(), m.getHorasAcademicas(), m.getEstado());
    }
}