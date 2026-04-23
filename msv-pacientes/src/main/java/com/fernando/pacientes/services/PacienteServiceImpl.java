package com.fernando.pacientes.services;


import com.fernando.commons.clients.CitaClient;
import com.fernando.commons.clients.PacienteClient;
import com.fernando.commons.dto.PacienteRequest;
import com.fernando.commons.dto.PacienteResponse;
import com.fernando.pacientes.entities.Paciente;
import com.fernando.commons.enums.EstadoRegistro;
import com.fernando.commons.exceptions.RecursoNoEncontradoException;
import com.fernando.pacientes.mappers.PacienteMapper;
import com.fernando.pacientes.repositories.PacienteRepository;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@AllArgsConstructor
@Transactional
@Slf4j
public class PacienteServiceImpl implements PacienteService{

    private final PacienteRepository pacienteRepository;
    private final PacienteMapper pacienteMapper;
    private final CitaClient citaClient;

    @Override
    @Transactional(readOnly = true)
    public List<PacienteResponse> listar() {
        return pacienteRepository.findByEstadoRegistro(EstadoRegistro.ACTIVO)
                .stream()
                .map(pacienteMapper::entidadAResponse)
                .toList();
    }
    
    @Override
    @Transactional(readOnly = true)
    public PacienteResponse obtenerPorId(long id) { 
    	return pacienteMapper.entidadAResponse(obtenerPacienteActivoOException(id));
    	
    }
    
    @Override
	public PacienteResponse obtenerPacientePoridSinEstado(Long id) {
    	log.info("Buscando paciente sin estado con id:{}", id);
        return pacienteMapper.entidadAResponse(pacienteRepository.findById(id).orElseThrow(()->
        new RecursoNoEncontradoException("Paciente no encontrado con el id: "+id)));
	}

    

    @Override
    public PacienteResponse registrar(PacienteRequest request) {

        log.info("Registrando nuevo paciente...");

        validarEmailUnico(request.email());
        validarTelefonoUnico(request.telefono());

        Paciente paciente = pacienteMapper.requestAEntidad(request);

        paciente.setImc(paciente.calcularImc());
        paciente.setNumExpediente(paciente.generarNumExpediente());

        pacienteRepository.save(paciente);

        log.info("Paciente registrado con exito {}", paciente.getNombre());

        return pacienteMapper.entidadAResponse(paciente);
    }

    @Override
    public PacienteResponse actualizar(PacienteRequest request, long id) {

        Paciente paciente = obtenerPacienteActivoOException(id);
        
        pacienteTieneCitasAsignadas(id);
        
        log.info("Actualizando Paciente {}", paciente.getNombre());


        validarCambiosUnicos(request, id);

        paciente.actualizar(
                request.nombre(),
                request.apellidoPaterno(),
                request.apellidoMaterno(),
                request.edad(),
                request.peso(),
                request.estatura(),
                request.email(),
                request.telefono(),
                request.direccion());
        
        paciente.setNumExpediente(paciente.generarNumExpediente());
        paciente.setImc(paciente.calcularImc());
        

        log.info("Paciente actualizado con éxito {} ", paciente.getNombre());

        return pacienteMapper.entidadAResponse(paciente);
    }

    @Override
    public void eliminar(Long id) {
        Paciente paciente = obtenerPacienteActivoOException(id);

        if (paciente.getEstadoRegistro()== EstadoRegistro.ELIMINADO){
            throw new IllegalArgumentException("No se pede eliminar un paciente eliminado");
        }
        
        log.info("Eliminando Paciente con id {}", id);
        
        pacienteTieneCitasAsignadas(id); 
        
        paciente.setEstadoRegistro(EstadoRegistro.ELIMINADO);

        pacienteRepository.delete(paciente);
        
        log.info("Paciente con id {} ha sido eliminado ", id);


    }
    
    private Paciente obtenerPacienteActivoOException(Long id) {
    	log.info("Buscando Médico con id: {}, estadoRegistro.ACTIVO", id);
        return pacienteRepository.findByIdAndEstadoRegistro(id, EstadoRegistro.ACTIVO).orElseThrow(() -> 
            new RecursoNoEncontradoException("Paciente Activo no encontrado con el id " + id));
    }

    private void validarEmailUnico(String email) {

        log.info("Validando email único...");

        if (pacienteRepository.existsByEmailIgnoreCaseAndEstadoRegistro(email,EstadoRegistro.ACTIVO)) {
            throw new IllegalArgumentException(
                    "Ya existe un paciente registrado con el email: " + email
            );
        }
    }

    private void validarTelefonoUnico(String telefono) {

        log.info("Validando teléfono único...");

        if (pacienteRepository.existsByTelefonoAndEstadoRegistro(telefono,EstadoRegistro.ACTIVO)) {

            throw new IllegalArgumentException("Ya existe un paciente registrado con el teléfono: " + telefono);
        }
    }

    private void validarCambiosUnicos(PacienteRequest request, Long id) {

        log.info("Validando email al actualizar...");

        if (pacienteRepository.existsByEmailIgnoreCaseAndIdNotAndEstadoRegistro(request.email(),id, EstadoRegistro.ACTIVO)) {

            throw new IllegalArgumentException("Ya existe un paciente registrado con el email: "+ request.email());
        }

        log.info("Validando teléfono al actualizar...");

        if (pacienteRepository.existsByTelefonoAndIdNotAndEstadoRegistro(request.telefono(),id,EstadoRegistro.ACTIVO)) {

            throw new IllegalArgumentException("Ya existe un paciente registrado con el teléfono: "+ request.telefono());
        }
    }

    private void pacienteTieneCitasAsignadas(Long id) {
    	citaClient.pacienteTieneCitasAsignadas(id);
    }
	
}
