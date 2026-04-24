package com.fernando.medicos.services;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fernando.commons.dto.MedicoResponse;
import com.fernando.commons.clients.CitaClient;
import com.fernando.commons.dto.MedicoRequest;
import com.fernando.commons.enums.DisponibilidadMedico;
import com.fernando.commons.enums.EspecialidadMedico;
import com.fernando.commons.enums.EstadoRegistro;
import com.fernando.commons.exceptions.RecursoNoEncontradoException;
import com.fernando.medicos.entities.Medico;
import com.fernando.medicos.mappers.MedicoMapper;
import com.fernando.medicos.repositories.MedicoRepository;

import java.util.List;

@Service
@AllArgsConstructor
@Slf4j
@Transactional
public class MedicoServiceImpl implements MedicoService {

    private final MedicoRepository medicoRepository;
    private final MedicoMapper medicoMapper;
    
    private final CitaClient citaClient;

    @Override
    public List<MedicoResponse> listar() {
        return estadoMedico(EstadoRegistro.ACTIVO);
    }

    @Override
    public MedicoResponse obtenerPorId(long id) {
        validarEstadoPorId(EstadoRegistro.ACTIVO, id);
        Medico medico = obtenerMedicoActivoOException(id);
        return medicoMapper.entidadAResponse(medico);
    }

    @Override
    public MedicoResponse obteneMedicoPorIdSinEstado(Long id) {
        return medicoMapper.entidadAResponse(medicoRepository.findById(id).orElseThrow(()-> 
        new RecursoNoEncontradoException("Medico sin estado no encontrado con el id: " + id)));
    }
    
    @Override
    public void actualizarDisponibilidadMedico(Long idMedico, Long idDisponibilidad) {
    	Medico medico = obtenerMedicoActivoOException(idMedico);
    	
    	DisponibilidadMedico nuevaDisponibilidad = DisponibilidadMedico.obtenerDisponibilidadPorCodigo(idDisponibilidad);
    	
    	if(medico.getDisponibilidad() == nuevaDisponibilidad)
    		return;
    	
    	DisponibilidadMedico anteriorDisponibilidad = medico.getDisponibilidad();
    	
    	medico.setDisponibilidad(nuevaDisponibilidad);
    	
    	log.info("Disponibilidad del médico con el id {} cambió de {} a {}", 
    			idMedico, anteriorDisponibilidad, nuevaDisponibilidad);
    }

    @Override
    public MedicoResponse registrar(MedicoRequest request) {
        validarEmailPorEstado(request.email(), EstadoRegistro.ACTIVO);
        validarTelefonoPorEstado(request.telefono(), EstadoRegistro.ACTIVO);
        validarCedulaUnica(request.cedulaProfesional(), EstadoRegistro.ACTIVO);
        
        Medico medico = medicoMapper.requestAEntidad(request);
        medico.setIdEspecialidad(EspecialidadMedico.obtenerEspecialidadPorCodigo(request.idEspecialidad()));
        medico.setDisponibilidad(DisponibilidadMedico.DISPONIBLE);
        
        medicoRepository.save(medico);
        log.info("Nuevo Medico {} registrado", medico.getNombre());
        return medicoMapper.entidadAResponse(medico);
    }

    @Override
    public MedicoResponse actualizar(MedicoRequest request, long id) {
    	
        Medico medico = obtenerMedicoActivoOException(id);
        log.info("Actualizando Médico con id: {}", id);
        
        medicoTieneCitasAsignadas(id);
        
        validarActualizarUnicos(request, EstadoRegistro.ACTIVO, id);
        
        medico.actualizar(
                request.nombre(),
                request.apellidoPaterno(),
                request.apellidoMaterno(),
                request.edad(),
                request.email(),
                request.telefono(),
                request.cedulaProfesional(),
                EspecialidadMedico.obtenerEspecialidadPorCodigo(request.idEspecialidad()));
        
        log.info("Médico actualizado con exito: {}", id);

        return medicoMapper.entidadAResponse(medico);
    }

    @Override
    public void eliminar(Long id) {
        Medico medico = obtenerMedicoOException(id);
        log.info("Eliminando Médico con id: {}", id);
        
        medicoTieneCitasAsignadas(id);
        
        medico.eliminar();
        log.info("Eliminanodo con id {} ha sido eliminado");
        
  
    }


    private Medico obtenerMedicoOException(Long id) {
    	log.info("Buscando  con id {} ha sido eliminado");
        return medicoRepository.findById(id).orElseThrow(() -> 
            new RecursoNoEncontradoException("Medico no encontrado con el id " + id));
    }

    
    private Medico obtenerMedicoActivoOException(Long id) {
    	log.info("Buscando Médico con id: {}, estadoRegistro.ACTIVO", id);
        return medicoRepository.findByIdAndEstadoRegistro(id, EstadoRegistro.ACTIVO).orElseThrow(() -> 
            new RecursoNoEncontradoException("Medico Activo no encontrado con el id " + id));
    }
    
    
    private List<MedicoResponse> estadoMedico(EstadoRegistro estados) {
        return medicoRepository.findByEstadoRegistro(estados)
                .stream()
                .map(medicoMapper::entidadAResponse)
                .toList();
    }

    private void validarEstadoPorId(EstadoRegistro estados, Long id) {
        if (!medicoRepository.existsByEstadoRegistroAndId(estados, id))
            throw new IllegalArgumentException("El medico no se encuetra activo con el id: " + id);
    }

    private void validarEmailPorEstado(String email, EstadoRegistro estados) {
        if (medicoRepository.existsByEmailIgnoreCaseAndEstadoRegistro(email, EstadoRegistro.ACTIVO))
            throw new IllegalArgumentException("Ya existe un medico con el emial: " + email);
    }
    
    private void validarCedulaUnica(String cedulaProfesional, EstadoRegistro estados) {
        if (medicoRepository.existsByCedulaProfesionalAndEstadoRegistro(cedulaProfesional, EstadoRegistro.ACTIVO))
            throw new IllegalArgumentException("Ya existe un medico con la cedula profesional: " + cedulaProfesional);
    }

    private void validarTelefonoPorEstado(String telefono, EstadoRegistro estados) {
        if (medicoRepository.existsByTelefonoAndEstadoRegistro(telefono, EstadoRegistro.ACTIVO))
            throw new IllegalArgumentException("Ya existe un medico con el telefono: " + telefono);
    }

    private void validarActualizarUnicos(MedicoRequest request, EstadoRegistro estados, Long id) {
        if (medicoRepository.existsByEmailIgnoreCaseAndEstadoRegistroAndIdNot(request.email(), EstadoRegistro.ACTIVO, id))
            throw new IllegalArgumentException("Ya existe un medico con el email: " + request.email());

        if (medicoRepository.existsByTelefonoAndEstadoRegistroAndIdNot(request.telefono(), EstadoRegistro.ACTIVO, id))
            throw new IllegalArgumentException("Ya existe un medico con el telefono: " + request.telefono());
    
        if (medicoRepository.existsByCedulaProfesionalAndIdNotAndEstadoRegistro(request.cedulaProfesional(), id, EstadoRegistro.ACTIVO))
            throw new IllegalArgumentException("Ya existe un medico con la cedula profesional: " + request.cedulaProfesional());
    }
    
    private void medicoTieneCitasAsignadas(Long id) {
    	citaClient.medicoTieneCitasAsignadas(id);
    }


	
}