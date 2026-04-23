package com.fernando.citas.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import com.fernando.citas.dto.CitasRequest;
import com.fernando.citas.dto.CitasResponse;
import com.fernando.citas.services.CitasService;
import com.fernando.commons.controllers.CommonController;
import com.fernando.commons.dto.MedicoResponse;

import jakarta.validation.constraints.Positive;

@RestController
@Validated
public class CitasController extends CommonController<CitasRequest, CitasResponse, CitasService>{

	public CitasController(CitasService service) {
		super(service);
	}
	
	@PatchMapping("/{idCita}/estado/{idEstado}")
	public ResponseEntity<Void> actualizarEstadoCita(
			@PathVariable @Positive(message = "El idCita debe ser positivo") Long idCita,
			@PathVariable @Positive(message = "El idEstado debe ser positivo") Long idEstado){
		service.actualizarEstadoCita(idCita, idEstado);
		return ResponseEntity.noContent().build();
		
	}
	
	@GetMapping("/idMedico/{idMedico}/citas-asignadas")
	public ResponseEntity<Void> medicoTieneCitasAsignadas(
			@PathVariable @Positive(message = "El idMedico debe ser positivo") Long idMedico){
		service.medicoTieneCitasAsignadas(idMedico);
		return ResponseEntity.noContent().build();
	}
	
	
	@GetMapping("/idPaciente/{idPaciente}/citas-asignadas")
	public ResponseEntity<Void> pacienteTieneCitasAsignadas(
			@PathVariable @Positive(message = "El idPaciente debe ser positivo") Long idPaciente){
		service.pacienteTieneCitasAsignadas(idPaciente);
		return ResponseEntity.noContent().build();
	}

}
