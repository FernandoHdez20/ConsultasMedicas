package com.fernando.citas.services;

import com.fernando.citas.dto.CitasRequest;
import com.fernando.citas.dto.CitasResponse;
import com.fernando.commons.services.CrudService;

public interface CitasService extends CrudService<CitasRequest, CitasResponse>{
	
	void actualizarEstadoCita(Long idCita, Long idEstadoCita);
	
	void medicoTieneCitasAsignadas(Long idMedico);
	
	void pacienteTieneCitasAsignadas(Long idPaciente);

}
