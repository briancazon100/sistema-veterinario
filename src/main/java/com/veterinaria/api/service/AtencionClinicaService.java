package com.veterinaria.api.service;

import com.veterinaria.api.dtos.atencionClinicaDto.AtencionClinicaRequestDto;
import com.veterinaria.api.dtos.atencionClinicaDto.AtencionClinicaResponseDto;
import com.veterinaria.api.dtos.atencionClinicaDto.CambiarEstadoRequestDto;
import com.veterinaria.api.dtos.atencionClinicaDto.FechaFinYEstadoAtencionRequestDto;
import com.veterinaria.api.dtos.clienteDto.ClienteResponseDto;
import com.veterinaria.api.entity.*;
import com.veterinaria.api.entity.enums.EstadoAtencionClinica;
import com.veterinaria.api.entity.enums.TipoAtencion;
import com.veterinaria.api.exception.BadRequestException;
import com.veterinaria.api.exception.ResourceNotFoundException;
import com.veterinaria.api.repository.AtencionClinicaRepository;
import com.veterinaria.api.repository.MascotaRepository;
import com.veterinaria.api.repository.VeterinariaRepository;
import com.veterinaria.api.repository.VeterinarioRepository;
import com.veterinaria.api.repository.specification.AtencionSpecification;
import com.veterinaria.api.repository.specification.ClienteSpecification;
import com.veterinaria.api.security.TenantContext;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AtencionClinicaService {

    private final AtencionClinicaRepository consultaMedicaRepository;
    private final MascotaRepository mascotaRepository;
    private final VeterinarioRepository veterinarioRepository;
    private final VeterinariaRepository veterinariaRepository;


    //metodo para guardar una consulta medica
    @Transactional
    public AtencionClinicaResponseDto save (AtencionClinicaRequestDto consultaMedicaRequestDto){
        Long veterinariaId = TenantContext.getCurrentTenant();  //obtenemos el id de la veterinaria activa
        Veterinaria veterinaria= veterinariaRepository.findById(veterinariaId).orElseThrow(()->
                new ResourceNotFoundException("No se encontró la veterinaria con id "+veterinariaId));


        //verificar si la mascota existe
        // en caso de que no exista lanzará la exception inmediatamente, de lo contrario guardará en el objeto mascota
        Mascota mascota= mascotaRepository.findByIdAndEstadoTrueAndVeterinariaId(consultaMedicaRequestDto.mascotaId(),veterinariaId).orElseThrow(
                ()-> new ResourceNotFoundException("No se encontró a la mascota con id "+consultaMedicaRequestDto.mascotaId())
        );

        //verficar si el veterinario existe
        Veterinario veterinario= veterinarioRepository.findByIdAndEstadoTrueAndVeterinariaId(consultaMedicaRequestDto.veterinarioId(), veterinariaId).orElseThrow(
                ()-> new ResourceNotFoundException("No se encontró al veterinario con id "+consultaMedicaRequestDto.veterinarioId())

        );


        //validar que si el user eligió CONSULTA, que si o si el estado sea Finalizada, y de paso le ponemos la fecha de ahora
        if(consultaMedicaRequestDto.tipoAtencion().equals(TipoAtencion.CONSULTA) &&
                consultaMedicaRequestDto.estado().equals(EstadoAtencionClinica.EN_CURSO)){
            throw new BadRequestException("En caso de que la atención sea una CONSULTA, el estado deberá ser FINALIZADA");

        }

        if (
                (
                        consultaMedicaRequestDto.tipoAtencion().equals(TipoAtencion.INTERNACION)
                                || consultaMedicaRequestDto.tipoAtencion().equals(TipoAtencion.CIRUGIA)
                                || consultaMedicaRequestDto.tipoAtencion().equals(TipoAtencion.TRATAMIENTO_DIARIO)
                )
                        &&
                        consultaMedicaRequestDto.estado().equals(EstadoAtencionClinica.FINALIZADA)
        ) {
            throw new BadRequestException(
                    "No es posible que una internación, cirugía o tratamiento diario sean finalizados hoy, debe tener un estado: en curso y seguimiento lógico en Evoluciones"
            );
        }


        //  pasar de dto a entidad para luego poder mandarle a la base de datos, y asignar fecha actual
        AtencionClinica consulta = AtencionClinica.builder()
                .fechaInicio(LocalDate.now())
                .motivo(consultaMedicaRequestDto.motivo())
                .peso(consultaMedicaRequestDto.peso())
                .temperatura(consultaMedicaRequestDto.temperatura())
                .frecuencia_cardiaca(consultaMedicaRequestDto.frecuenciaCardiaca())
                .diagnostico(consultaMedicaRequestDto.diagnostico())
                .observaciones(consultaMedicaRequestDto.observaciones())
                .mascota(mascota)
                .veterinario(veterinario)
                .veterinaria(veterinaria)
                .fechaFin(consultaMedicaRequestDto.fechaFin())
                .detalleProcedimiento((consultaMedicaRequestDto.detalleProcedimiento()))
                .tipoAtencion(consultaMedicaRequestDto.tipoAtencion())
                .estado(consultaMedicaRequestDto.estado())
                .build();

        //guardar la entidad creada en la db
        AtencionClinica consultaMedicaGuardada= consultaMedicaRepository.save(consulta);

        // retornar el dto
        return mapToDTO(consultaMedicaGuardada);

    }



    //metodo para actualizar unicamente los atributos:fechaFin y estado
    @Transactional
    public AtencionClinicaResponseDto editarAtributos(Long atencionId, FechaFinYEstadoAtencionRequestDto dto){
        Long veterinariaId = TenantContext.getCurrentTenant();  //obtenemos el id de la veterinaria activa



        //validar que la fecha fin no sea posterior a hoy
        if(dto.fechaFin().isAfter(LocalDate.now())){
            throw new BadRequestException("La fecha fin no debe ser posterior a hoy");
        }

        //primero buscamos la atencion clinica a editar
        AtencionClinica atencionClinica= consultaMedicaRepository.findByIdAndVeterinariaId(atencionId, veterinariaId).orElseThrow(()->
                new ResourceNotFoundException("No se encontrò la atenciòn con id  "+atencionId));


        //una vez que ya encontramos la atencion, editamos los datos necesarios
        atencionClinica.setFechaFin(dto.fechaFin());
        atencionClinica.setEstado(dto.estadoAtencionClinica());

        //en caso de que el estado de la atencion sea FALLECIDO, deberemos setear el estado de esa mascota a False
        if(dto.estadoAtencionClinica()==EstadoAtencionClinica.FALLECIDO){
            Mascota mascota= mascotaRepository.findByIdAndEstadoTrueAndVeterinariaId(dto.mascotaId(), veterinariaId).orElseThrow(
                    ()->new ResourceNotFoundException("No se encontró a la mascota con id "+dto.mascotaId())
            );

            //le cambiamos el estado a false
            mascota.setEstado(false);
        }

        //guardar en la db
        AtencionClinica atencionClinicaActualizada= consultaMedicaRepository.save(atencionClinica);




        //retornar el dto
        return mapToDTO(atencionClinicaActualizada);

    }



    //metodo para buscar una consulta por id

    public AtencionClinicaResponseDto findById (Long id){
        Long veterinariaId = TenantContext.getCurrentTenant();  //obtenemos el id de la veterinaria activa
        //verificar si existe la consulta, si no existe lanza la exception inmediatamente, si no la guarda en el object
        AtencionClinica consultaMedica= consultaMedicaRepository.findByIdAndVeterinariaId(id,veterinariaId ).orElseThrow(()->
                new ResourceNotFoundException(
                "No se encontró la consulta con id "+id
        ));


        //pasar a dto para poder retornar
        return mapToDTO(consultaMedica);
    }



    //metodo para listar todas las consultas por mascota_id

    public List<AtencionClinicaResponseDto> findByMascotaId(Long mascotaId){
        Long veterinariaId = TenantContext.getCurrentTenant();  //obtenemos el id de la veterinaria activa
        //verificamos que exista la mascota
        if(!mascotaRepository.existsByIdAndVeterinariaId(mascotaId, veterinariaId)){
            throw  new ResourceNotFoundException("No se encontró la mascota con id "+mascotaId);
        }

        //buscar en la db la lista de consultas de la mascota y luego pasar a dto y retornar esa lista
        return consultaMedicaRepository.findByMascotaIdAndVeterinariaIdOrderByFechaInicioDesc(mascotaId, veterinariaId)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }


    //metodo para listar todas las consultas registradas durante el mes actual
    public List<AtencionClinicaResponseDto> listarConsultasEsteMes(){
        Long veterinariaId = TenantContext.getCurrentTenant();  //obtenemos el id de la veterinaria activa
        //obtenemos el mes actual
        YearMonth mesActual= YearMonth.now();

        //obtenemos el primer dia del mes
        LocalDate inicio= mesActual.atDay(1);

        //obtenemos el ultimo dia del mes
        LocalDate fin= mesActual.atEndOfMonth();

        //pasar a dto luego de haber buscado en ls db
        return consultaMedicaRepository.findByVeterinariaIdAndFechaInicioBetween(veterinariaId, inicio, fin).stream()
                .map(this::mapToDTO)
                .toList();
    }


    public Page<AtencionClinicaResponseDto> buscarAtenciones(TipoAtencion tipoAtencion, Long mascotaId, Pageable pageable) {
        Long veterinariaId = TenantContext.getCurrentTenant();  //obtenemos el id de la veterinaria activa
        // Creamos la especificación con los datos que llegaron
        Specification<AtencionClinica> spec = AtencionSpecification.filtrarAtencion(tipoAtencion, mascotaId, veterinariaId);

        // Ejecutamos la búsqueda dinámica
        Page<AtencionClinica> atencionClinicas = consultaMedicaRepository.findAll(spec, pageable);

        // Mapeamos a DTO y devolvemos
        return atencionClinicas.map(this::mapToDTO);
    }



    //metodo para editar el tipo de una atencion, esto cuando el problema inicial que tenia la mascota cambia/empeora
    //y requiere de otro de tipo de atencion, por ejemplo de tratiemiento por moquillo a internacion
    @Transactional
    public AtencionClinicaResponseDto cambiarTipoAtencion(Long atencionId, CambiarEstadoRequestDto dto){
        Long veterinariaId = TenantContext.getCurrentTenant();  //obtenemos el id de la veterinaria activa
        //validamos que no sea consulta
        if(dto.tipoAtencion()==TipoAtencion.CONSULTA){
            throw  new BadRequestException("No podes cambiar una atencion de tipo CONSULTA");
        }

        //validamos que el estado de la atencion no sea finalizada o fallecido
        if(dto.estadoAtencionClinica()==EstadoAtencionClinica.FINALIZADA || dto.estadoAtencionClinica()==EstadoAtencionClinica.FALLECIDO){
            throw new BadRequestException("No podes editar una atencion de tipo Finalizada/Fallecido");
        }

        //buscamos la atencion a editar
        AtencionClinica atencionClinica= consultaMedicaRepository.findByIdAndVeterinariaId(atencionId, veterinariaId).orElseThrow(
                ()-> new ResourceNotFoundException("No se encontró la atencion con id "+atencionId)
        );

        //actualizamos el campo de esa atencion
        atencionClinica.setTipoAtencion(dto.tipoAtencion());

        //guardar en la db los cambios
        AtencionClinica atencionClinicaActualizada=consultaMedicaRepository.save(atencionClinica);

        return mapToDTO(atencionClinicaActualizada);
    }

   public AtencionClinicaResponseDto mapToDTO(AtencionClinica consulta) {
        return new AtencionClinicaResponseDto(
                consulta.getId(),
                consulta.getFechaInicio(),
                consulta.getMotivo(),
                consulta.getPeso(),
                consulta.getTemperatura(),
                consulta.getFrecuencia_cardiaca(),
                consulta.getDiagnostico(),
                consulta.getObservaciones(),
                consulta.getMascota().getId(),
                consulta.getMascota().getNombre(),
                consulta.getVeterinario().getId(),
                consulta.getVeterinario().getNombre(),
                consulta.getFechaFin(),
                consulta.getDetalleProcedimiento(),
                consulta.getTipoAtencion(),
                consulta.getEstado()
        );
    }
}
