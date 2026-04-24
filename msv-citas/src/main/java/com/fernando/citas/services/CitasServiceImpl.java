package com.fernando.citas.services;

import com.fernando.citas.controllers.CitasController;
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
import com.fernando.commons.enums.DisponibilidadMedico;
import com.fernando.commons.enums.EstadoCita;
import com.fernando.commons.enums.EstadoRegistro;
import com.fernando.commons.exceptions.EntidadRelacionadaException;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@AllArgsConstructor
@Slf4j
@Transactional
public class CitasServiceImpl implements CitasService {

	private final CitasController citasController;

	private final CitasRepository citasRepository;

	private final CitasMapper citasMapper;

	private final MedicoClient medicoClient;

	private final PacienteClient pacienteClient;

	// private final List<EstadoCita> ESTADOS_INVALIDOS_MODIFICACION =
	// List.of(EstadoCita.CONFIRMADA, EstadoCita.EN_CURSO);

	// estados de una cita considerados como activos.
	private final List<EstadoCita> ESTADOS_INVALIDOS_REGISTRO_ASIGNADOS_ASIGNADOS = List.of(EstadoCita.PENDIENTE,
			EstadoCita.CONFIRMADA, EstadoCita.EN_CURSO);



	@Override
	@Transactional(readOnly = true)
	public List<CitasResponse> listar() {

		return citasRepository
				.findByEstadoRegistro(EstadoRegistro.ACTIVO).stream().map(cita -> citasMapper.entidadAResponse(cita,
						obtenerPacienteSinEstado(cita.getIdPaciente()), obtenerMedicoSinEstado(cita.getIdMedico())))
				.toList();

		/*
		 * return citasRepository::findByEstadoRegistro(EstadoRegistro.ACTIVO).stream()
		 * .map(citasMapper::entidadAResponse).toList();
		 */
	}

	@Override
	@Transactional(readOnly = true)
	public CitasResponse obtenerPorId(long id) {

		Citas cita = obtenerCitaActivaOExceptions(id);

		return citasMapper.entidadAResponse(cita, obtenerPacienteSinEstado(cita.getIdPaciente()),
				obtenerMedicoSinEstado(cita.getIdMedico()));
	}

	@Override
	public void medicoTieneCitasAsignadas(Long idMedico) {
		log.info("Buscando citas asignadas en estado {} o {} para el medico con id: {}",
				ESTADOS_INVALIDOS_REGISTRO_ASIGNADOS_ASIGNADOS, idMedico);

		boolean tieneCitas = citasRepository.existsByIdMedicoAndEstadoRegistroAndEstadoCitaIn(idMedico,
				EstadoRegistro.ACTIVO, ESTADOS_INVALIDOS_REGISTRO_ASIGNADOS_ASIGNADOS);

		if (tieneCitas)
			throw new EntidadRelacionadaException("No se puede modificar el médico ya que tiene citas con estado: "
					+ ESTADOS_INVALIDOS_REGISTRO_ASIGNADOS_ASIGNADOS);

	}

	@Override
	public void pacienteTieneCitasAsignadas(Long idPaciente) {
		log.info("Buscando citas asignadas en estados {} para el paciente con id: {}",
				ESTADOS_INVALIDOS_REGISTRO_ASIGNADOS_ASIGNADOS, idPaciente);

		boolean tieneCitas = citasRepository.existsByIdPacienteAndEstadoRegistroAndEstadoCitaIn(idPaciente,
				EstadoRegistro.ACTIVO, ESTADOS_INVALIDOS_REGISTRO_ASIGNADOS_ASIGNADOS);

		if (tieneCitas)
			throw new EntidadRelacionadaException("No se puede modificar el paciente ya que tiene citas con estado: "
					+ ESTADOS_INVALIDOS_REGISTRO_ASIGNADOS_ASIGNADOS);

	}

	@Override
	public CitasResponse registrar(CitasRequest request) {

		log.info("Registrando nueva Cita: {}", request);

		MedicoResponse medico = obtenerMedicoActivo(request.idMedico());

		validarDisponibilidadMedico(medico);

		PacienteResponse paciente = obtenerPacienteActivo(request.idPaciente());

		pacienteTieneRegistrosAsignados(request.idPaciente());

		medicoTieneCitasAsignadas(request.idMedico());

		Citas cita = citasRepository.save(citasMapper.requestAEntidad(request));

		cambiarDisponibilidadSegunEstadoCita(cita.getIdMedico(), cita.getEstadoCita());

		log.info("Cita registrada exitosamente: {}", cita.getId());
		return citasMapper.entidadAResponse(cita, paciente, medico);

	}

	@Override
	public CitasResponse actualizar(CitasRequest request, long id) {
		Citas cita = obtenerCitaActivaOExceptions(id);

		log.info("Actualizando Cita con id: {}", cita.getId());

		Long idMedicoAnterior = cita.getIdMedico();

		EstadoCita nuevoEstadoCita = request.idEstadoCita() != null
				? EstadoCita.obtenerEstadoCitaPorCodigo(request.idEstadoCita())
				: null;

		if (nuevoEstadoCita == EstadoCita.CANCELADA) {
			cita.actualizarEstadoCita(nuevoEstadoCita);

			cambiarDisponibilidadSegunEstadoCita(cita.getIdMedico(), cita.getEstadoCita());

			return citasMapper.entidadAResponse(cita, obtenerPacienteActivo(cita.getIdPaciente()),
					obtenerMedicoActivo(cita.getIdMedico()));
		}

		MedicoResponse nuevoMedico = cita.getIdMedico().equals(request.idMedico()) ? null
				: obtenerMedicoActivo(request.idMedico());

		PacienteResponse nuevoPaciente = cita.getIdPaciente().equals(request.idPaciente()) ? null
				: obtenerPacienteActivo(request.idPaciente());

		if (nuevoMedico != null) {
			validarDisponibilidadMedico(nuevoMedico);
		}

		if (nuevoPaciente != null) {
			pacienteTieneRegistrosAsignados(request.idPaciente());
		}

		cita.actualizar(request.idPaciente(), request.idMedico(), request.fechaCita(), request.sintomas());

		if (nuevoEstadoCita == EstadoCita.CONFIRMADA) {
			cita.actualizarEstadoCita(nuevoEstadoCita);
		}

		if (nuevoMedico != null) {
			cambiarDisponiblidadMedico(idMedicoAnterior, DisponibilidadMedico.DISPONIBLE.getCodigo());
		}

		cambiarDisponibilidadSegunEstadoCita(cita.getIdMedico(), cita.getEstadoCita());

		return citasMapper.entidadAResponse(cita, obtenerPacienteActivo(cita.getIdPaciente()),
				obtenerMedicoActivo(cita.getIdMedico()));

	}

	@Override
	public void eliminar(Long id) {

		Citas cita = obtenerCitaActivaOExceptions(id);

		cita.eliminar();

		if (cita.getEstadoCita() == EstadoCita.PENDIENTE || cita.getEstadoCita() == EstadoCita.CONFIRMADA)

			/*
			 * if(cita.getEstadoCita() == EstadoCita.PENDIENTE) {
			 * cambiarDisponiblidadMedico(cita.getIdMedico(),
			 * DisponibilidadMedico.DISPONIBLE.getCodigo()); }
			 */

			cambiarDisponiblidadMedico(cita.getIdMedico(), DisponibilidadMedico.DISPONIBLE.getCodigo());

		log.info("Cita con id {} ha sido marcada como eliminada", id);
	}

	@Override
	public void actualizarEstadoCita(Long idCita, Long idEstadoCita) {
		Citas cita = obtenerCitaActivaOExceptions(idCita);
		log.info("Actualizando estado de la cita: {}", cita.getId());

		EstadoCita estadoCita = EstadoCita.obtenerEstadoCitaPorCodigo(idEstadoCita);
		cita.actualizarEstadoCita(estadoCita);

		cambiarDisponibilidadSegunEstadoCita(cita.getIdMedico(), cita.getEstadoCita());

		log.info("Estado de la cita {} actualizado correctamente", cita.getId());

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

	private void pacienteTieneRegistrosAsignados(Long idPaciente) {

		log.info("Validando si el paciente tiene una cita activa en los estados: {}",
				ESTADOS_INVALIDOS_REGISTRO_ASIGNADOS_ASIGNADOS);
		if (citasRepository.existsByIdPacienteAndEstadoRegistroAndEstadoCitaIn(idPaciente, EstadoRegistro.ACTIVO,
				ESTADOS_INVALIDOS_REGISTRO_ASIGNADOS_ASIGNADOS))

			throw new EntidadRelacionadaException(
					"No se puede registrar la cita ya que el paciente solo puede tener una cita activa con los estados "
							+ ESTADOS_INVALIDOS_REGISTRO_ASIGNADOS_ASIGNADOS);
	}

	private void medicoTieneRegistrosAsignados(Long idMedico) {
		log.info("Validando si el médico tiene una cita activa en los estados: {}",
				ESTADOS_INVALIDOS_REGISTRO_ASIGNADOS_ASIGNADOS);

		if (citasRepository.existsByIdMedicoAndEstadoRegistroAndEstadoCitaIn(idMedico, EstadoRegistro.ACTIVO,
				ESTADOS_INVALIDOS_REGISTRO_ASIGNADOS_ASIGNADOS))

			throw new EntidadRelacionadaException(
					"No se puede registrar la cita ya que el medico solo puede tener una cita activa con los estados "
							+ ESTADOS_INVALIDOS_REGISTRO_ASIGNADOS_ASIGNADOS);
	}

	private void validarDisponibilidadMedico(MedicoResponse medico) {

		log.info("Validando si el médico se encuentra en el esatado {}", DisponibilidadMedico.DISPONIBLE);

		if (!DisponibilidadMedico.DISPONIBLE.getDescripcion().equalsIgnoreCase(medico.disponibilidad())) {

			throw new IllegalStateException("El médico no se encuentra en estado " + DisponibilidadMedico.DISPONIBLE);
		}
	}

	private void cambiarDisponibilidadSegunEstadoCita(Long idMedico, EstadoCita estadoCita) {
		switch (estadoCita) {
		case PENDIENTE, CONFIRMADA ->
			cambiarDisponiblidadMedico(idMedico, DisponibilidadMedico.NO_DISPONIBLE.getCodigo());

		case EN_CURSO -> cambiarDisponiblidadMedico(idMedico, DisponibilidadMedico.EN_CONSULTA.getCodigo());

		case FINALIZADA, CANCELADA -> {
			cambiarDisponiblidadMedico(idMedico, DisponibilidadMedico.DISPONIBLE.getCodigo());
		}

		}
	}

	private void cambiarDisponiblidadMedico(Long idMedico, Long idDisponibilidad) {
		log.info("Actualizando disponibilidad de médico con id {} a {}", idMedico,
				DisponibilidadMedico.obtenerDisponibilidadPorCodigo(idDisponibilidad));

		medicoClient.actualizarDisponibilidadMedico(idMedico, idDisponibilidad);
	}

}
