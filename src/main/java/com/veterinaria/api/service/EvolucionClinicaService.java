package com.veterinaria.api.service;

import com.veterinaria.api.dtos.evolucionClinicaDto.EditarEvolucionRequestDto;
import com.veterinaria.api.dtos.evolucionClinicaDto.EvolucionClinicaRequestDto;
import com.veterinaria.api.dtos.evolucionClinicaDto.EvolucionClinicaResponseDto;
import com.veterinaria.api.entity.AtencionClinica;
import com.veterinaria.api.entity.EvolucionClinica;
import com.veterinaria.api.entity.Veterinaria;
import com.veterinaria.api.entity.Veterinario;
import com.veterinaria.api.exception.BadRequestException;
import com.veterinaria.api.exception.ResourceNotFoundException;
import com.veterinaria.api.repository.AtencionClinicaRepository;
import com.veterinaria.api.repository.EvolucionClinicaRepository;
import com.veterinaria.api.repository.VeterinariaRepository;
import com.veterinaria.api.repository.VeterinarioRepository;
import com.veterinaria.api.security.TenantContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor

public class EvolucionClinicaService {

    private final EvolucionClinicaRepository evolucionClinicaRepository;
    private final AtencionClinicaRepository atencionClinicaRepository;
    private final VeterinarioRepository veterinarioRepository;
    private final VeterinariaRepository veterinariaRepository;

    //metodo para guardar una evolucion clinica
    @Transactional
    public EvolucionClinicaResponseDto save(EvolucionClinicaRequestDto dto){
        Long veterinariaId = TenantContext.getCurrentTenant();  //obtenemos el id de la veterinaria activa
        //validar que la fecha hora no sea posterior a mañana o a ahora
        if(dto.fechaHora().isAfter(LocalDateTime.now())){
            throw  new BadRequestException("La fecha y hora no debe ser posterior a hoy o a este momento");
        }

        //obetener a que atencion clinica pertenece
        AtencionClinica atencionClinica=atencionClinicaRepository.findByIdAndVeterinariaId(dto.atencionId(), veterinariaId).orElseThrow(()->
                new ResourceNotFoundException("No se encontrò la atenciòn clìnica con id "+dto.atencionId()));

        //obtener el veterinario
        Veterinario veterinario= veterinarioRepository.findByIdAndEstadoTrueAndVeterinariaId(dto.veterinarioId(), veterinariaId).orElseThrow(()->
                new ResourceNotFoundException("No se encontrò el veterinario con id "+dto.veterinarioId()));


        //obtener la veterinaria
        Veterinaria veterinaria= veterinariaRepository.findById(veterinariaId).orElseThrow(()->
                new ResourceNotFoundException("No se encontrò la veterinaria con id "+veterinariaId));

        //pasar a entity el dto que llega, para poder enviarle a la db
        EvolucionClinica evolucionClinica=EvolucionClinica.builder()
                .fechaHora(dto.fechaHora())
                .peso(dto.peso())
                .temperatura(dto.temperatura())
                .frecuenciaCardiaca(dto.frecuenciaCardiaca())
                .notasEvolucion(dto.notasEvolucion())
                .atencionClinica(atencionClinica)
                .veterinario(veterinario)
                .veterinaria(veterinaria)
                .build();

        //ahora guardar en la db
        EvolucionClinica evolucionClinicaGuardada=evolucionClinicaRepository.save(evolucionClinica);

        //maepar a dto y retornar
        return  mapToDto(evolucionClinicaGuardada);
    }




    //metodo para listar todas las evoluciones clinicas de una atencionClinica
    public List<EvolucionClinicaResponseDto> listarEvoluciones(Long atencionId){
        Long veterinariaId = TenantContext.getCurrentTenant();  //obtenemos el id de la veterinaria activa
        return evolucionClinicaRepository.findByAtencionClinicaIdAndVeterinariaIdOrderByFechaHoraDesc(atencionId, veterinariaId).stream()
                .map(this::mapToDto)
                .toList();
    }



    //metodo para editar un registro de evolucion, todos menos el veterinario , la atencionId ni la veterinaria, por reglas de negocio
    @Transactional
    public EvolucionClinicaResponseDto editar(Long evolucionId, EditarEvolucionRequestDto dto){
        Long veterinariaId = TenantContext.getCurrentTenant();  //obtenemos el id de la veterinaria activa
        //validar que la fechaHora no sea posterior a ahora
        if(dto.fechaHora().isAfter(LocalDateTime.now())){
            throw  new BadRequestException("La fecha hora no debe ser posterior a ahora");
        }

        //buscamos el id de la evolucion a editar
        EvolucionClinica evolucionClinica= evolucionClinicaRepository.findByIdAndVeterinariaId(evolucionId, veterinariaId).orElseThrow(
                ()->new ResourceNotFoundException("No se encontró la evolución con id "+evolucionId)
        );

        //una vez encontrado el registro, editamos sus campos por los que vienen del dto
        evolucionClinica.setFechaHora(dto.fechaHora());
        evolucionClinica.setPeso(dto.peso());
        evolucionClinica.setTemperatura(dto.temperatura());
        evolucionClinica.setFrecuenciaCardiaca(dto.frecuenciaCardiaca());
        evolucionClinica.setNotasEvolucion(dto.notasEvolucion());

        //guardamos en la db
        EvolucionClinica evolucionClinicaActualizada=evolucionClinicaRepository.save(evolucionClinica);

        //retornar
        return mapToDto(evolucionClinicaActualizada);
    }

    //metodo helper para pasar de entity a dto
    public EvolucionClinicaResponseDto mapToDto(EvolucionClinica evolucionClinica){
        return new EvolucionClinicaResponseDto(
                evolucionClinica.getId(),
                evolucionClinica.getFechaHora(),
                evolucionClinica.getPeso(),
                evolucionClinica.getTemperatura(),
                evolucionClinica.getFrecuenciaCardiaca(),
                evolucionClinica.getNotasEvolucion(),
                evolucionClinica.getAtencionClinica().getId(),
                evolucionClinica.getVeterinario().getId()

        ) ;
    }


}
