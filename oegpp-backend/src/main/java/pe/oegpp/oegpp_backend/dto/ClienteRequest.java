package pe.oegpp.oegpp_backend.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ClienteRequest(
        @NotBlank(message = "El tipo de documento es obligatorio")
        @Size(max = 20, message = "El tipo de documento admite hasta 20 caracteres")
        String tipoDocumento,

        @NotBlank(message = "El número de documento es obligatorio")
        @Size(max = 20, message = "El número de documento admite hasta 20 caracteres")
        String numeroDocumento,

        @NotBlank(message = "Los nombres son obligatorios")
        @Size(max = 100, message = "Los nombres admiten hasta 100 caracteres")
        String nombres,

        @NotBlank(message = "El apellido paterno es obligatorio")
        @Size(max = 100, message = "El apellido paterno admite hasta 100 caracteres")
        String apellidoPaterno,

        @Size(max = 100, message = "El apellido materno admite hasta 100 caracteres")
        String apellidoMaterno,

        @Email(message = "El correo no tiene un formato válido")
        @Size(max = 150, message = "El correo admite hasta 150 caracteres")
        String correo,

        @Size(max = 20, message = "El teléfono admite hasta 20 caracteres")
        String telefono,

        @Size(max = 200, message = "La dirección admite hasta 200 caracteres")
        String direccion) {
}