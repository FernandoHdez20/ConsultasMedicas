package com.fernando.medicos.mappers;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;

import com.fernando.commons.dto.MedicoResponse;
import com.fernando.commons.dto.MedicoRequest;
import com.fernando.commons.enums.EstadoRegistro;
import com.fernando.commons.mappers.CommonMapper;
import com.fernando.medicos.entities.Medico;

@Component
@AllArgsConstructor
public class MedicoMapper implements CommonMapper<MedicoRequest, MedicoResponse, Medico> {
    @Override
    public Medico requestAEntidad(MedicoRequest request) {
        if (request == null) return null;

        return Medico.builder()
                .nombre(request.nombre())
                .apellidoPaterno(request.apellidoPaterno())
                .apellidoMaterno(request.apellidoMaterno())
                .edad(request.edad())
                .email(request.email())
                .telefono(request.telefono())
                .cedulaProfesional(request.cedulaProfesional())
                .estadoRegistro(EstadoRegistro.ACTIVO)
                .build();
    }

    @Override
    public MedicoResponse entidadAResponse(Medico entidad) {
        if (entidad == null) return null;

        return new MedicoResponse(
                entidad.getId(),
                String.join(" ",
                        entidad.getNombre(),
                        entidad.getApellidoPaterno(),
                        entidad.getApellidoMaterno()),
                entidad.getEdad(),
                entidad.getEmail(),
                entidad.getTelefono(),
                entidad.getCedulaProfesional(),
                entidad.getIdEspecialidad().getDescripcion(),
                entidad.getDisponibilidad().getDescripcion());
    }
}