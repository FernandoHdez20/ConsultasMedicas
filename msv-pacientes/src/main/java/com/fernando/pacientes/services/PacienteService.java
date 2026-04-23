package com.fernando.pacientes.services;

import com.fernando.commons.dto.PacienteRequest;
import com.fernando.commons.dto.PacienteResponse;
import com.fernando.commons.services.CrudService;

public interface PacienteService extends CrudService<PacienteRequest, PacienteResponse> {
	
	PacienteResponse obtenerPacientePoridSinEstado(Long id);
	
	
}
