package pe.oegpp.oegpp_backend.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UsuarioRequest(
        @NotBlank(message = "El usuario es obligatorio")
        @Pattern(regexp = "^[A-Za-z0-9._-]{4,50}$",
                message = "El usuario debe tener de 4 a 50 caracteres: letras, números, punto, guion o guion bajo")
        String usuario,

        @NotBlank(message = "La contraseña es obligatoria")
        @Size(min = 8, max = 72, message = "La contraseña debe tener entre 8 y 72 caracteres")
        String password,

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

        @Size(max = 30, message = "El teléfono admite hasta 30 caracteres")
        String telefono,

        @NotNull(message = "El rol es obligatorio")
        Long idRol) {
}