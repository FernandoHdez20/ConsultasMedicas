package com.fernando.citas.dto;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fernando.commons.dto.DatosMedico;
import com.fernando.commons.dto.DatosPaciente;

public record CitasResponse(
		Long id, 
		DatosPaciente paciente,
		DatosMedico medico,
		@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy HH:mm")
		LocalDateTime fechaCita,
		String Sintomas,
		String estadoCita
		
		) {

}
