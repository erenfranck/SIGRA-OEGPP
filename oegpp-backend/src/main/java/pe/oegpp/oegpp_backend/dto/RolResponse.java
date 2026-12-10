package pe.oegpp.oegpp_backend.dto;

import pe.oegpp.oegpp_backend.entity.Rol;

public record RolResponse(Long idRol, String nombre, String descripcion, String estado) {

    public static RolResponse de(Rol r) {
        return new RolResponse(r.getIdRol(), r.getNombre(), r.getDescripcion(), r.getEstado());
    }
}