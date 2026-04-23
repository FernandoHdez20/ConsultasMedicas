package com.fernando.commons.dto;


public record MedicoResponse(
        Long id,
        String nombre,
        Integer edad,
        String email,
        String telefono,
        String cedula,
        String especialidad,
        String disponibilidad
) {}
