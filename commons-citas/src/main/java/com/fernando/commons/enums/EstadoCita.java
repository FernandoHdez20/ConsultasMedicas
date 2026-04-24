package com.fernando.commons.enums;

import com.fernando.commons.exceptions.RecursoNoEncontradoException;
import com.fernando.commons.utils.StringCustomUtils;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum EstadoCita {
	PENDIENTE(1L, "Pendiente de confirmar"),
	CONFIRMADA(2L, "Confirmada por el paciente"),
	EN_CURSO(3L, "Paciente llego a su cita"),
	FINALIZADA(4L, "Cita finalizada"),
	CANCELADA(5L, "Cita Cancelada");
	
	private final Long codigo;
	private final String Descripcion;
	
	public static EstadoCita obtenerEstadoCitaPorCodigo(Long codigo) {
		for(EstadoCita e : values()) {
			if(e.codigo == codigo) {
				return e;
			}
		}
		throw new RecursoNoEncontradoException("Codigo de cita no valido" + codigo);
		

	}
	
	public static EstadoCita obtenerEstadoCitaPorDescripcion(String Descripcion) {
		for(EstadoCita e : values()) {
			String descEStadoCita = StringCustomUtils.quitarAcentos(e.Descripcion);			
					if(descEStadoCita.equalsIgnoreCase(StringCustomUtils.quitarAcentos(Descripcion))) {
				return e;
			}
		}
		throw new RecursoNoEncontradoException("descripcion de cita no valido" + Descripcion);
		

	}

}
