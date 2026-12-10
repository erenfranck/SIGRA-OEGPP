package pe.oegpp.oegpp_backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record CursoRequest(
        @NotBlank(message = "El código es obligatorio")
        @Size(max = 30, message = "El código admite hasta 30 caracteres")
        String codigo,

        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 150, message = "El nombre admite hasta 150 caracteres")
        String nombre,

        String descripcion,

        @NotNull(message = "Las horas académicas son obligatorias")
        @Positive(message = "Las horas académicas deben ser mayores a 0")
        Integer horasAcademicas,

        @NotBlank(message = "La modalidad es obligatoria")
        @Pattern(
                regexp = "VIRTUAL",
                message = "OEGPP solo permite cursos de modalidad VIRTUAL"
        )
        String modalidad,

        @Pattern(regexp = "ACTIVO|INACTIVO", message = "El estado debe ser ACTIVO o INACTIVO")
        String estado,

        LocalDate fechaInicio,
        LocalDate fechaFin) {
}
