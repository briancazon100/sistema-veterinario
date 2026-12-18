package com.veterinaria.api.service;

import com.veterinaria.api.dtos.desparasitaciones.DesparasitacionesResponseDto;
import com.veterinaria.api.dtos.turnoDto.TurnoEditarRequestDto;
import com.veterinaria.api.dtos.turnoDto.TurnoEstadoRequestDto;
import com.veterinaria.api.dtos.turnoDto.TurnoRequestDto;
import com.veterinaria.api.dtos.turnoDto.TurnoResponseDto;
import com.veterinaria.api.entity.*;
import com.veterinaria.api.entity.enums.EstadoTurno;
import com.veterinaria.api.exception.BadRequestException;
import com.veterinaria.api.exception.ResourceNotFoundException;
import com.veterinaria.api.repository.MascotaRepository;
import com.veterinaria.api.repository.TurnoRepository;
import com.veterinaria.api.repository.VeterinariaRepository;
import com.veterinaria.api.repository.VeterinarioRepository;
import com.veterinaria.api.security.TenantContext;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TurnoService {

    private final TurnoRepository turnoRepository;

    private final MascotaRepository mascotaRepository;

    private final VeterinarioRepository veterinarioRepository;

    private final VeterinariaRepository veterinariaRepository;

    private final AuditoriaService auditoriaService;

    //metodo para crear un nuevo turno
    @Transactional
    public TurnoResponseDto save (TurnoRequestDto turnoRequestDto){
        Long veterinariaId = TenantContext.getCurrentTenant();  //obtenemos el id de la veterinaria activa
        Veterinaria veterinaria= veterinariaRepository.findById(veterinariaId).orElseThrow(()-> new ResourceNotFoundException(
                "No se encontró a la veterinaria con id "+veterinariaId
        ));


        //validar que la mascota y el veterinario existan
        Mascota mascota= mascotaRepository.findByIdAndEstadoTrueAndVeterinariaId(turnoRequestDto.mascotaId(), veterinariaId)
                .orElseThrow(()-> new ResourceNotFoundException("La mascota con id "+turnoRequestDto.mascotaId()+" no existe"
        ));

        Veterinario veterinario=veterinarioRepository.findByIdAndEstadoTrueAndVeterinariaId(turnoRequestDto.veterinarioId(),
                veterinariaId).orElseThrow(()->
                new ResourceNotFoundException("El veterinario con id "+turnoRequestDto.veterinarioId()+" no existe"));


        //validar que no saque un turno que sea anterior  ya sea al dia o a la hora exacta corriente
        
        if(turnoRequestDto.fechaHora().isBefore(LocalDateTime.now())){
            throw  new BadRequestException("El turno debe ser posterior al dia u hora corriente");
        }


        // Mapear DTO a Entity para poder luego mandarle a la db
        Turno turno = Turno.builder()
                .fechaHora(turnoRequestDto.fechaHora())
                .motivo(turnoRequestDto.motivo())
                .estado(EstadoTurno.PENDIENTE)
                .mascota(mascota)
                .veterinario(veterinario)
                .veterinaria(veterinaria)
                .build();

        //pasar a la db
        Turno turnoGuardado=turnoRepository.save(turno);

        //auditoria
        auditoriaService.save(veterinariaId, "CREAR", "TURNO", "Se creó un turno(mascota: "+turnoGuardado.getMascota().getNombre()+")");


        //mepear a dto y retornar
        return mapToDTO(turnoGuardado);


    }

    //metodo para consultar los turnos pendientes del dia corriente de un veterinario
    public List<TurnoResponseDto> consultarTurnosPendientesHoy(Long veterinarioId){
        Long veterinariaId = TenantContext.getCurrentTenant();  //obtenemos el id de la veterinaria activa
        //validar si existe el veterinario
        if (!veterinarioRepository.existsByIdAndVeterinariaId(veterinarioId, veterinariaId)){
            throw new ResourceNotFoundException(("No existe el veterinario con id "+veterinarioId));
        }

        // Calcular los límites del día de hoy
        LocalDate hoy = LocalDate.now(); // Ej: 2026-10-02
        LocalDateTime inicioDia = hoy.atStartOfDay(); // 2026-10-02 00:00:00
        LocalDateTime finDia = hoy.atTime(LocalTime.MAX); // 2026-10-02 23:59:59.999999999

        //consultar en la base de datos
        List<Turno> turnosHoy=turnoRepository.findByVeterinarioIdAndEstadoAndVeterinariaIdAndFechaHoraBetweenOrderByFechaHoraAsc(veterinarioId,EstadoTurno.PENDIENTE, veterinariaId
        ,inicioDia,finDia);

        // Convertir a DTO y devolver
        return turnosHoy.stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }


    //metodo para expirar turnos pendientes
    // Esta anotación ejecuta este método automáticamente todos los días a la 1:00 AM
    //@Scheduled(cron = "0 * * * * *")
    @Scheduled(cron = "0 0 1 * * *")//probando el disparador de turnos
    @Transactional
    public void expirarTurnosPendientes(){
        LocalDateTime ahora = LocalDateTime.now(ZoneId.of("America/Argentina/Jujuy"));

        List<Turno> turnosVencidos = turnoRepository.findByEstadoAndFechaHoraBefore(EstadoTurno.PENDIENTE, ahora);

        if (!turnosVencidos.isEmpty()) {
            for (Turno turno : turnosVencidos) {
                turno.setEstado(EstadoTurno.NO_ASISTIO);
            }
            turnoRepository.saveAll(turnosVencidos);
        }

    }



    //listar turnos por paginacion
    public Page<TurnoResponseDto> listarTurnosPaginacion(Pageable pageable){
        Long veterinariaId = TenantContext.getCurrentTenant();  //obtenemos el id de la veterinaria activa
        Page<Turno> turnos=turnoRepository.findByVeterinariaIdOrderByFechaHoraDesc( veterinariaId,pageable);

        return turnos.map(this::mapToDTO);
    }


    //metodo para listar todos los turnos pendientes desde hoy
    public List<TurnoResponseDto> listarTodosTurnosPendientes(){
        Long veterinariaId = TenantContext.getCurrentTenant();  //obtenemos el id de la veterinaria activa
        // Calcular los límites del día de hoy
        LocalDate hoy = LocalDate.now(); // Ej: 2026-10-02
        LocalDateTime inicioDia = hoy.atStartOfDay(); // 2026-10-02 00:00:00


        return turnoRepository.findByEstadoAndVeterinariaIdAndFechaHoraAfterOrderByFechaHoraAsc(EstadoTurno.PENDIENTE, veterinariaId, inicioDia).stream()
                .map(this::mapToDTO)
                .toList();
    }




    //metodo para cambiar el estado de un turno(puede poner cancelado , atendido o no asistió)
    @Transactional //ponemos esto porque vamos a cambiar un registro en la db, no solo lo vamos a leer
    public TurnoResponseDto updateEstado(Long turnoId  ,  TurnoEstadoRequestDto turnoEstadoRequestDto){
        Long veterinariaId = TenantContext.getCurrentTenant();  //obtenemos el id de la veterinaria activa
        // 1. Buscar el turno
        Turno turno= turnoRepository.findByIdAndVeterinariaId(turnoId, veterinariaId).orElseThrow(()->new ResourceNotFoundException(
                "No se encontró el turno con id "+turnoId
        ));

        //verificamos que si el turno ya tiene estado atendido, que no lo pueda cambiar
        if(turno.getEstado().equals(EstadoTurno.ATENDIDO)){
            throw  new BadRequestException("No se puede cambiar un turno que ya fue atendido");
        }

        //actualizar solo el estado del turno
        turno.setEstado(turnoEstadoRequestDto.estadoTurno());

        //mandar a la base de datos pa que actualize
        Turno turnoActualizado=turnoRepository.save(turno);

        //auditoria
        auditoriaService.save(veterinariaId, "EDITAR", "TURNO", "Se editó el estado de un turno(fecha:"+turnoActualizado.getFechaHora()+")");

        //mapear de entity a dto para poder retornar
        return mapToDTO(turnoActualizado);

    }



    //metodo para editar datos de un turno
    @Transactional
    public TurnoResponseDto editar(Long turnoId, TurnoEditarRequestDto dto){
        Long veterinariaId = TenantContext.getCurrentTenant();  //obtenemos el id de la veterinaria activa

        //encontrar el turno a editar
        Turno turno=turnoRepository.findByIdAndVeterinariaId(turnoId, veterinariaId).orElseThrow(()-> new ResourceNotFoundException(
                "No se encontró el turno con id "+turnoId
        ));

        //validar que la fecha y hora del turno no sean antes de ahora, no puede sacar un turno en un tiempo que ya pasó
        if(dto.fechaHora().isBefore(LocalDateTime.now())){
            throw new BadRequestException("El turno debe ser posterior a este momento");
        }

        //encontrar el veterinario
        Veterinario veterinario = veterinarioRepository.findByIdAndEstadoTrueAndVeterinariaId(dto.veterinarioId(), veterinariaId).orElseThrow(()->
                new ResourceNotFoundException("No se encontró al veterinario con id  "+dto.veterinarioId()));

        //encontrar a la mascota
        Mascota mascota= mascotaRepository.findByIdAndEstadoTrueAndVeterinariaId(dto.mascotaId(), veterinariaId).orElseThrow(()->
                new ResourceNotFoundException("No se encontró a la mascota con id "+dto.mascotaId()));


        //editar los campos viejos por los nuevos que vienen del dto
        turno.setFechaHora(dto.fechaHora());
        turno.setMotivo(dto.motivo());
        turno.setMascota(mascota);
        turno.setVeterinario(veterinario);


        //guardamos en la db los cambios
        Turno turnoActualizado=turnoRepository.save(turno);

        //retornar a dto
        return mapToDTO(turnoActualizado);
    }

    // Método helper para no repetir el mapeo de ENtity a DTO
    public TurnoResponseDto mapToDTO(Turno turno) {

        return new TurnoResponseDto(
                turno.getId(),
                turno.getFechaHora(),
                turno.getMotivo(),
                turno.getEstado(),
                turno.getMascota().getId(),
                turno.getVeterinario().getId()
        );
    }
}
