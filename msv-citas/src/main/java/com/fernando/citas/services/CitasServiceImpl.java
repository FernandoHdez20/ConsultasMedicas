package com.fernando.citas.services;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fernando.citas.dto.CitasRequest;
import com.fernando.citas.dto.CitasResponse;
import com.fernando.citas.entities.Citas;
import com.fernando.citas.mappers.CitasMapper;
import com.fernando.citas.repositories.CitasRepository;
import com.fernando.commons.clients.MedicoClient;
import com.fernando.commons.clients.PacienteClient;
import com.fernando.commons.dto.MedicoResponse;
import com.fernando.commons.dto.PacienteResponse;
import com.fernando.commons.enums.EstadoCita;
import com.fernando.commons.enums.EstadoRegistro;
import com.fernando.commons.exceptions.EntidadRelacionadaException;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@AllArgsConstructor
@Slf4j
@Transactional
public class CitasServiceImpl implements CitasService{
	
	private final CitasRepository citasRepository;
	
	private final CitasMapper citasMapper;
	
	private final MedicoClient medicoClient;
	
	private final PacienteClient pacienteClient;
	
	private final List<EstadoCita> ESTADOS_INVALIDOS_MODIFICACION = List.of(EstadoCita.CONFIRMADA,EstadoCita.EN_CURSO);

	@Override
	@Transactional(readOnly = true)
	public List<CitasResponse> listar() {
		
		return citasRepository.findByEstadoRegistro(EstadoRegistro.ACTIVO).stream()
				.map(cita -> 
					 citasMapper.entidadAResponse(
							cita, 
							obtenerPacienteSinEstado(cita.getIdPaciente()), 
							obtenerMedicoSinEstado(cita.getIdMedico()))
				).toList();
		
		/*return citasRepository::findByEstadoRegistro(EstadoRegistro.ACTIVO).stream()
		 * .map(citasMapper::entidadAResponse).toList();
		 * */
	}

	@Override
	@Transactional(readOnly = true)
	public CitasResponse obtenerPorId(long id) {
		
		Citas cita = obtenerCitaActivaOExceptions(id);
		
		return  citasMapper.entidadAResponse(cita, obtenerPacienteSinEstado(cita.getIdPaciente()), obtenerMedicoSinEstado(cita.getIdMedico()));
	}
	
	@Override
	public void medicoTieneCitasAsignadas(Long idMedico) {
		log.info("Buscando citas asignadas en estado {} o {} para el medico con id: {}", 
				ESTADOS_INVALIDOS_MODIFICACION, idMedico);
		
		boolean tieneCitas = citasRepository
				.existsByIdMedicoAndEstadoRegistroAndEstadoCitaIn(
						idMedico, 
						EstadoRegistro.ACTIVO, 
						ESTADOS_INVALIDOS_MODIFICACION);
		
	if(tieneCitas)
		throw new EntidadRelacionadaException("No se puede modificar el médico ya que tiene citas con estado: " + ESTADOS_INVALIDOS_MODIFICACION);
		
	}

	@Override
	public void pacienteTieneCitasAsignadas(Long idPaciente) {
		log.info("Buscando citas asignadas en estados {} para el paciente con id: {}", 
				ESTADOS_INVALIDOS_MODIFICACION, idPaciente);
		
		boolean tieneCitas = citasRepository
				.existsByIdPacienteAndEstadoRegistroAndEstadoCitaIn(
						idPaciente, 
						EstadoRegistro.ACTIVO, 
						ESTADOS_INVALIDOS_MODIFICACION);
		
	if(tieneCitas)
		throw new EntidadRelacionadaException("No se puede modificar el paciente ya que tiene citas con estado: " + ESTADOS_INVALIDOS_MODIFICACION);
		
	}

	@Override
	public CitasResponse registrar(CitasRequest request) {
		
		log.info("Registrando nueva cita: {}", request);
		
		
		//Esto valida que el id del medico esté activo en el microservicio de Medicos
		MedicoResponse medico = obtenerMedicoActivo(request.idMedico());
		
		PacienteResponse paciente = obtenerPacienteActivo(request.idPaciente());
	
		Citas cita = citasRepository.save(citasMapper.requestAEntidad(request));

		log.info("Cita registrada exitosamente: {}", cita.getId());
		
		return  citasMapper.entidadAResponse(cita, paciente, medico);
	}
	
	@Override
	public void actualizarEstadoCita(Long idCita, Long idEstadoCita) {
		Citas citas = obtenerCitaActivaOExceptions(idCita);
		log.info("Actualizando estado de la cita: {}", citas.getId());
		
		EstadoCita estadoCita = EstadoCita.obtenerEstadoCitaPorCodigo(idEstadoCita);
		citas.ActualizarEstadoCita(estadoCita);
		
		log.info("Estado de la cita: {} actualizado correctamente", citas.getId());
		
	}

	@Override
	public CitasResponse actualizar(CitasRequest request, long id) {
		Citas cita = obtenerCitaActivaOExceptions(id);
		
		MedicoResponse medico = obtenerMedicoActivo(request.idMedico());
		
		PacienteResponse paciente = obtenerPacienteActivo(request.idPaciente());
		
		log.info("Actualizando Cita: {}", cita.getId());
		
		cita.actualizar(
	            request.idPaciente(),
	            request.idMedico(),
	            request.fechaCita(),
	            request.sintomas());
		
		if(request.idEstadoCita() != null) {
			EstadoCita estadoCita =  EstadoCita.obtenerEstadoCitaPorCodigo(request.idEstadoCita());
			cita.ActualizarEstadoCita(estadoCita);
		}
		
		log.info("cita actualizada: {}", cita.getId());
		
		return  citasMapper.entidadAResponse(cita, paciente, medico);
	}

	@Override
	public void eliminar(Long id) {
		
		Citas citas = obtenerCitaActivaOExceptions(id);

	    citas.eliminar();
	}
	
	private Citas obtenerCitaActivaOExceptions(Long id) {
		return citasRepository.findByIdAndEstadoRegistro(id, EstadoRegistro.ACTIVO)
		.orElseThrow(() -> new RuntimeException("Cita no encontrada"));
        
	}
	
	
	private MedicoResponse obtenerMedicoActivo(Long id) {
		log.info("Buscando médico activo con id {} en el servicio remoto", id);
		return medicoClient.obtenerMedicoActivoPorId(id);
		
	}
	
	private MedicoResponse obtenerMedicoSinEstado(Long id) {
		log.info("Buscando médico sin estado con id {} en el servicio remoto", id);
		return medicoClient.obtenerMedicoPorIdSinEstado(id);
		
	}
	
	private PacienteResponse obtenerPacienteActivo(Long id) {
    	log.info("Buscando paciente activo con id {}", id);
        return pacienteClient.obtenerPacienteActivoPorId(id);
    }
	
	private PacienteResponse obtenerPacienteSinEstado(Long id) {
		log.info("Buscando paciente sin estado con id {} en el servicio remoto", id);
		return pacienteClient.obtenerPacientePorIdSinEstado(id);
		
	}

	


	


	

}
