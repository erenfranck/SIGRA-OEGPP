package pe.oegpp.oegpp_backend.dto;

import pe.oegpp.oegpp_backend.entity.Cliente;

public record ClienteResponse(
        Long idCliente,
        String tipoDocumento,
        String numeroDocumento,
        String nombres,
        String apellidoPaterno,
        String apellidoMaterno,
        String nombreCompleto,
        String correo,
        String telefono,
        String direccion,
        String estado,
        String fechaRegistro) {

    public static ClienteResponse de(Cliente c) {
        return new ClienteResponse(c.getIdCliente(), c.getTipoDocumento(), c.getNumeroDocumento(),
                c.getNombres(), c.getApellidoPaterno(), c.getApellidoMaterno(),
                Nombres.completo(c), c.getCorreo(), c.getTelefono(), c.getDireccion(),
                c.getEstado(),
                c.getFechaRegistro() == null ? null : c.getFechaRegistro().toString());
    }
}