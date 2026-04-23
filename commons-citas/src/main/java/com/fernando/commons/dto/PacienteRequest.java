package com.fernando.commons.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record PacienteRequest(

        @NotBlank(message = "El nombre es requerido")
        @Size(max = 50, message = "El nombre debe tener entre 1 a 50 caracteres")
        String nombre,

        @NotBlank(message = "El apellido paterno es requerido")
        @Size(max = 50, message = "El apellido paterno debe tener entre 1 a 50 caracteres")
        String apellidoPaterno,

        @NotBlank(message = "El apellido materno es requerido")
        @Size(max = 50, message = "El apellido materno debe tener entre 1 a 50 caracteres")
        String apellidoMaterno,

        @NotNull(message = "La edad es requerido")
        @Min(value = 1, message = "La edad mínima es 1")
        @Max(value = 100, message = "La edad maxima es 100")
        Short edad,

        @NotNull(message = "El peso es requerido")
        @DecimalMin(value = "0.01", message = "El peso debe ser mayor a 0")
        @DecimalMax(value = "200", message = "El peso máximo es 200 kg")
        Double peso,

        @NotNull(message = "La estatura es requerida")
        @DecimalMin(value = "1.0", message = "La estatura mínima es 1.0 m")
        @DecimalMax(value = "2.0", message = "La estatura máxima es 2.0 m")
        Double estatura,

        @NotBlank(message = "El email es requerido")
        @Email(message = "Formato de email inválido")
        String email,

        @NotBlank(message = "El telefono es requerido")
        @Pattern(regexp = "^[0-9]{10}$", message = "El teléfono debe tener exactamente 10 dígitos")
        String telefono,

        @NotBlank(message = "La direccion es requerida")
        @Size(max = 150, message = "La dirección máximo 150 caracteres")
        String direccion


) {
}
