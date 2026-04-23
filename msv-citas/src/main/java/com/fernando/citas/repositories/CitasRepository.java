package com.fernando.citas.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.fernando.citas.entities.Citas;
import java.util.List;
import java.util.Optional;

import com.fernando.commons.enums.EstadoCita;
import com.fernando.commons.enums.EstadoRegistro;


@Repository
public interface CitasRepository extends JpaRepository<Citas, Long> {
	
	List<Citas> findByEstadoRegistro(EstadoRegistro estadoRegistro);
	
	Optional<Citas> findByIdAndEstadoRegistro(Long id, EstadoRegistro estadoRegistro);
	
	boolean existsByIdMedicoAndEstadoRegistroAndEstadoCitaIn(Long idMedico, EstadoRegistro estadoRegistro, List<EstadoCita> estadosCita);
	
	boolean existsByIdPacienteAndEstadoRegistroAndEstadoCitaIn(Long idPaciente, EstadoRegistro estadoRegistro, List<EstadoCita> estadosCita);
	
	
	

}
