package com.fernando.commons.clients;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "msv-citas")
public interface CitaClient {
	
	@GetMapping("/idMedico/{idMedico}/citas-asignadas")
	void medicoTieneCitasAsignadas(@PathVariable Long idMedico);
	
	
	@GetMapping("/idPaciente/{idPaciente}/citas-asignadas")
	void pacienteTieneCitasAsignadas(@PathVariable Long idPaciente);
	

}
