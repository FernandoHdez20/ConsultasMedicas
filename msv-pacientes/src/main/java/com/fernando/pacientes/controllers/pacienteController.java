package com.fernando.pacientes.controllers;

import com.fernando.commons.controllers.CommonController;
import com.fernando.commons.dto.PacienteRequest;
import com.fernando.commons.dto.PacienteResponse;
import com.fernando.pacientes.services.PacienteService;

import jakarta.validation.constraints.Positive;

import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Validated
public class pacienteController extends CommonController<PacienteRequest, PacienteResponse, PacienteService>{

    public pacienteController(PacienteService service){
        super(service);
    }
    
    @GetMapping("/id-paciente/{id}")
    public ResponseEntity<PacienteResponse> obtenerPacientePorIdSinEstado(
            @PathVariable @Positive(message = "El ID debe ser positivo") Long id) {
        return ResponseEntity.ok(service.obtenerPacientePoridSinEstado(id));
    }
}
