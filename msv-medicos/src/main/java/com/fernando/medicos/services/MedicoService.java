package com.fernando.medicos.services;

import com.fernando.commons.dto.MedicoResponse;
import com.fernando.commons.dto.MedicoRequest;
import com.fernando.commons.services.CrudService;

public interface MedicoService extends CrudService<MedicoRequest, MedicoResponse> {
	
    MedicoResponse obteneMedicoPorIdSinEstado(Long id);
    
    void actualizarDisponibilidadMedico(Long idMedico, Long idDisponibilidad);
}