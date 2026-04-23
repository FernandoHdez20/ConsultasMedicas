package com.fernando.citas.entities;

import java.time.LocalDateTime;

import com.fernando.commons.enums.EstadoCita;
import com.fernando.commons.enums.EstadoRegistro;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(name = "CITAS")
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Getter
@Setter
@ToString
public class Citas {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "ID_CITA")
	private Long id;

	@Column(name = "ID_PACIENTE", nullable = false)
	private Long idPaciente;

	@Column(name = "ID_MEDICO", nullable = false)
	private Long idMedico;

	@Column(name = "FECHA_CITA", nullable = false)
	private LocalDateTime fechaCita;

	@Column(name = "SINTOMAS", nullable = false, length = 500)
	private String sintomas;

	@Column(name = "ESTADO_CITA", nullable = false)
	private EstadoCita estadoCita;

	@Column(name = "ESTADO_REGISTRO", nullable = false)
	private EstadoRegistro estadoRegistro;

	public void actualizar(Long idPaciente, Long idMedico, LocalDateTime fechaCita, String sintomas) {
		this.puedeActualizar();
		this.idPaciente = idPaciente;
		this.idMedico = idMedico;
		this.fechaCita = fechaCita;
		this.sintomas = sintomas;
	}

	public void eliminar() {
		this.puedeEliminar();
		this.estadoRegistro = EstadoRegistro.ELIMINADO;

	}

	public void ActualizarEstadoCita(EstadoCita nuevoEstadoCita) {
		switch (this.estadoCita) {

		case PEDIENTE -> {
			if (!(nuevoEstadoCita.equals(EstadoCita.CONFIRMADA) || nuevoEstadoCita.equals(EstadoCita.CANCELADA)
					|| nuevoEstadoCita.equals(EstadoCita.PEDIENTE)))
				throw new IllegalStateException("La cita con estado " + this.estadoCita + " solo puede cambiar a "
						+ EstadoCita.CONFIRMADA + " o " + EstadoCita.CANCELADA);
		}

		case CONFIRMADA -> {
			if (!(nuevoEstadoCita.equals(EstadoCita.EN_CURSO) || nuevoEstadoCita.equals(EstadoCita.CANCELADA)
					|| nuevoEstadoCita.equals(EstadoCita.EN_CURSO)))
				throw new IllegalStateException("La cita con estado " + this.estadoCita + " solo puede cambiar a "
						+ EstadoCita.EN_CURSO + " o " + EstadoCita.CANCELADA);

		}

		case EN_CURSO -> {
			if (!nuevoEstadoCita.equals(EstadoCita.FINALIZADA))
				throw new IllegalStateException(
						"La cita con estado " + this.estadoCita + " solo puede cambiar a " + EstadoCita.FINALIZADA);

		}

		case FINALIZADA, CANCELADA -> {
			if (!nuevoEstadoCita.equals(this.estadoCita))
				throw new IllegalStateException(
						"La cita con estado " + this.estadoCita + " no puede cambiar de estado ");

		}

		}
		
		this.estadoCita = nuevoEstadoCita;

	}
	
	private void puedeEliminar() {
		if (this.estadoCita.equals(EstadoCita.CONFIRMADA) || this.estadoCita.equals(EstadoCita.EN_CURSO)) {
			throw new IllegalStateException("Una cita con estado " + EstadoCita.CONFIRMADA + " o " + EstadoCita.EN_CURSO
					+ " no se puede actualizar o eliminar");
		}
	}

	private void puedeActualizar() {
		if (!(this.estadoCita.equals(EstadoCita.PEDIENTE) || 
				this.estadoCita.equals(EstadoCita.CONFIRMADA))) {

			throw new IllegalStateException("La cita se puede actualizar si esá en estado de: " + EstadoCita.PEDIENTE
					+ " o " + EstadoCita.CONFIRMADA);
		}
	}
	
	
}
