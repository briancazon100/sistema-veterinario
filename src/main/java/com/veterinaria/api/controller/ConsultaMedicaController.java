package com.veterinaria.api.controller;

import com.veterinaria.api.dtos.atencionClinicaDto.AtencionClinicaRequestDto;
import com.veterinaria.api.dtos.atencionClinicaDto.AtencionClinicaResponseDto;
import com.veterinaria.api.dtos.atencionClinicaDto.FechaFinYEstadoAtencionRequestDto;
import com.veterinaria.api.service.AtencionClinicaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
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
}
