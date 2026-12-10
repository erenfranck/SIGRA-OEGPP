package pe.oegpp.oegpp_backend.dto;

import pe.oegpp.oegpp_backend.entity.Auditoria;

public record AuditoriaResponse(
        Long idAuditoria,
        String fechaHora,
        String usuario,
        String accion,
        String tablaAfectada,
        Long registroId,
        String descripcion,
        String ip) {

    public static AuditoriaResponse de(Auditoria a) {
        return new AuditoriaResponse(a.getIdAuditoria(),
                a.getFechaHora() == null ? null : a.getFechaHora().toString(),
                a.getUsuario() == null ? null : a.getUsuario().getUsuario(),
                a.getAccion(), a.getTablaAfectada(), a.getRegistroId(), a.getDescripcion(),
                a.getIp() == null ? null : a.getIp().getHostAddress());
    }
}