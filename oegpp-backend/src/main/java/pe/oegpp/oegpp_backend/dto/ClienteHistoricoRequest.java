package pe.oegpp.oegpp_backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// Datos de la persona tal como figuran en el libro. El documento es opcional.
public record ClienteHistoricoRequest(
        @Size(max = 20, message = "El tipo de documento admite hasta 20 caracteres")
        String tipoDocumento,

        @Size(max = 20, message = "El número de documento admite hasta 20 caracteres")
        String numeroDocumento,

        @NotBlank(message = "Los nombres son obligatorios")
        @Size(max = 100, message = "Los nombres admiten hasta 100 caracteres")
        String nombres,

        @NotBlank(message = "El apellido paterno es obligatorio")
        @Size(max = 100, message = "El apellido paterno admite hasta 100 caracteres")
        String apellidoPaterno,

        @Size(max = 100, message = "El apellido materno admite hasta 100 caracteres")
        String apellidoMaterno) {
}