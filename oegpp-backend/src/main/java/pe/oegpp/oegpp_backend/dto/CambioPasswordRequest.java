package pe.oegpp.oegpp_backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// El usuario cambia su propia contraseña.
public record CambioPasswordRequest(
        @NotBlank(message = "La contraseña actual es obligatoria")
        String actualPassword,

        @NotBlank(message = "La contraseña nueva es obligatoria")
        @Size(min = 8, max = 72, message = "La contraseña debe tener entre 8 y 72 caracteres")
        String nuevaPassword) {
}