package com.fernando.citas.mappers;

import org.springframework.stereotype.Component;

import com.fernando.citas.dto.CitasRequest;
import com.fernando.citas.dto.CitasResponse;
import com.fernando.citas.entities.Citas;
import com.fernando.commons.dto.DatosMedico;
import com.fernando.commons.dto.DatosPaciente;
import com.fernando.commons.dto.MedicoResponse;
import com.fernando.commons.dto.PacienteResponse;
import com.fernando.commons.enums.EstadoCita;
import com.fernando.commons.enums.EstadoRegistro;
import com.fernando.commons.mappers.CommonMapper;

@Component
public class CitasMapper implements CommonMapper<CitasRequest, CitasResponse, Citas> {

	@Override
	public Citas requestAEntidad(CitasRequest request) {
		if(request == null) return null;
		
	
		return Citas.builder()
				.idPaciente(request.idPaciente())
				.idMedico(request.idMedico())
				.fechaCita(request.fechaCita())
				.sintomas(request.sintomas())
				.estadoCita(EstadoCita.PENDIENTE)
				.estadoRegistro(EstadoRegistro.ACTIVO)
				.build();
	}

	@Override
	public CitasResponse entidadAResponse(Citas entidad) {
		if(entidad == null) return null;
		
		return new CitasResponse(
				entidad.getId(), 
				null, 
				null, 
				entidad.getFechaCita(), 
				entidad.getSintomas(), 
				entidad.getEstadoCita().getDescripcion());
	}
	
	public CitasResponse entidadAResponse(Citas entidad, PacienteResponse paciente, MedicoResponse medico) {
		if(entidad == null) return null;
		
		return new CitasResponse(
				entidad.getId(), 
				this.pacienteResponseADatosPaciente(paciente), 
				this.medicoResponseADatosMedico(medico), 
				entidad.getFechaCita(), 
				entidad.getSintomas(), 
				entidad.getEstadoCita().getDescripcion());
	}
	
	private DatosPaciente pacienteResponseADatosPaciente(PacienteResponse paciente) {
		if(paciente == null) return null;
		
		return new DatosPaciente(
				paciente.nombre(),
				paciente.numExpediente(),
				paciente.edad() + " años",
				paciente.peso() + " Kg",
				paciente.estatura() + " m.",
				String.join(" ",
						paciente.imc().toString(),
						this.clasificacionIMC(paciente.imc())),
				paciente.telefono()
				);
	}
	
	private DatosMedico medicoResponseADatosMedico(MedicoResponse medico) {
		if(medico == null) return null;
		
		return new DatosMedico(
				medico.nombre(),
				medico.cedula(),
				medico.especialidad()
				
				);
		
	}
	
	private String clasificacionIMC(Double imc) {
		if(imc < 18.5) return "Bajo de peso";
		if(imc < 25) return "Peso normal";
		if(imc < 30) return "Sobrepeso";
		if(imc < 35) return "Obesidad grado I";
		if(imc < 40) return "Obesidad grado II";
		return "Obecidad grado III";
	}
	
	

}
