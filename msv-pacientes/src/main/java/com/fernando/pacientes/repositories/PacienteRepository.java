package com.fernando.pacientes.repositories;

import com.fernando.pacientes.entities.Paciente;
import com.fernando.commons.enums.EstadoRegistro;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PacienteRepository extends JpaRepository<Paciente, Long> {
	
	
    List<Paciente> findByEstadoRegistro(EstadoRegistro estadoRegistro);
    
    Optional<Paciente> findByIdAndEstadoRegistro(Long id, EstadoRegistro estadoRegistro);
    
    boolean existsByEmailIgnoreCaseAndEstadoRegistro(String email, EstadoRegistro estado);
    
    boolean existsByEmailIgnoreCaseAndIdNotAndEstadoRegistro(String email, Long id, EstadoRegistro estado);


    boolean existsByTelefonoAndEstadoRegistro(String telefono, EstadoRegistro estado);

   
    boolean existsByTelefonoAndIdNotAndEstadoRegistro(String telefono,Long id, EstadoRegistro estado);





}
