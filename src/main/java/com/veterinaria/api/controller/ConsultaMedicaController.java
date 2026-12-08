package com.veterinaria.api.controller;

import com.veterinaria.api.dtos.atencionClinicaDto.AtencionClinicaRequestDto;
import com.veterinaria.api.dtos.atencionClinicaDto.AtencionClinicaResponseDto;
import com.veterinaria.api.dtos.atencionClinicaDto.FechaFinYEstadoAtencionRequestDto;
import com.veterinaria.api.dtos.atencionClinicaDto.CambiarEstadoRequestDto;
import com.veterinaria.api.entity.enums.TipoAtencion;
import com.veterinaria.api.service.AtencionClinicaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/consultas-medicas")
@RequiredArgsConstructor
public class ConsultaMedicaController {

    private final AtencionClinicaService consultaMedicaService;


    //endpoint para crear una nueva consulta
    @PostMapping
    public ResponseEntity<AtencionClinicaResponseDto> save (@Valid @RequestBody AtencionClinicaRequestDto consultaMedicaRequestDto){
        return new ResponseEntity<>(consultaMedicaService.save( consultaMedicaRequestDto),HttpStatus.CREATED);
    }

    //endpoint para buscar una consultaa por id
    @GetMapping("/{id}")
    public ResponseEntity<AtencionClinicaResponseDto> findById(@PathVariable Long id){
        return ResponseEntity.ok(consultaMedicaService.findById(id));
    }


    //endpoint para listar todas las consultas de una mascota por su id
    @GetMapping("/mascotas/{mascota_id}")
    public ResponseEntity<List<AtencionClinicaResponseDto>> listarHistorialPorMascotaId (@PathVariable Long mascota_id){
        return  ResponseEntity.ok(consultaMedicaService.findByMascotaId(mascota_id));
    }


    //endpoint para listar todas las consultas de este mes
    @GetMapping("/mesActual")
    public ResponseEntity<List<AtencionClinicaResponseDto>> listarConsultasEsteMes(){
        return ResponseEntity.ok(consultaMedicaService.listarConsultasEsteMes());
    }


    //endpoint para editar ciertos atributos de una atencion clinica
    @PatchMapping("/{atencionId}/editar")
    public ResponseEntity<AtencionClinicaResponseDto> editar(@PathVariable Long atencionId, @Valid @RequestBody FechaFinYEstadoAtencionRequestDto dto){
        return ResponseEntity.ok(consultaMedicaService.editarAtributos(atencionId,dto));
    }


    //endpoint para buscar/listar atenciones por tipo atencion de una mascota
    @GetMapping("/{mascotaId}/buscar")
    public ResponseEntity<Page<AtencionClinicaResponseDto>> buscarAtenciones(
            @RequestParam(required = false) TipoAtencion tipoAtencion,
            @PathVariable Long mascotaId,
            @PageableDefault(page = 0, size = 10, sort = "fechaInicio", direction = Sort.Direction.DESC)
            Pageable pageable) {

        Page<AtencionClinicaResponseDto> resultados = consultaMedicaService.buscarAtenciones(tipoAtencion,mascotaId,pageable);
        return ResponseEntity.ok(resultados);
    }

    //endpoint para actualizar el tipo de atencion de una atencion, en caso de que el caso empeore
    //ej de tratamiento por moquillo pasa a internacion por agravantes
    @PatchMapping("/{atencionId}/editarTipoAtencion")
    public ResponseEntity<AtencionClinicaResponseDto> editarTipoAtencion(@PathVariable Long atencionId, @Valid @RequestBody CambiarEstadoRequestDto dto){
        return ResponseEntity.ok(consultaMedicaService.cambiarTipoAtencion(atencionId, dto));
    }

}
