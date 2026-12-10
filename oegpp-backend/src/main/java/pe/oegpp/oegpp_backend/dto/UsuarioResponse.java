package pe.oegpp.oegpp_backend.dto;

import pe.oegpp.oegpp_backend.entity.Usuario;

public record UsuarioResponse(
        Long idUsuario,
        String usuario,
        String nombres,
        String apellidoPaterno,
        String apellidoMaterno,
        String nombreCompleto,
        String correo,
        String telefono,
        String estado,
        Long idRol,
        String rol,
        String fechaCreacion) {

    public static UsuarioResponse de(Usuario u) {
        StringBuilder sb = new StringBuilder(u.getNombres().trim()).append(' ').append(u.getApellidoPaterno().trim());
        if (u.getApellidoMaterno() != null && !u.getApellidoMaterno().isBlank()) {
            sb.append(' ').append(u.getApellidoMaterno().trim());
        }
        return new UsuarioResponse(u.getIdUsuario(), u.getUsuario(), u.getNombres(),
                u.getApellidoPaterno(), u.getApellidoMaterno(), sb.toString(),
                u.getCorreo(), u.getTelefono(), u.getEstado(),
                u.getRol().getIdRol(), u.getRol().getNombre(),
                u.getFechaCreacion() == null ? null : u.getFechaCreacion().toString());
    }
}