package com.veterinaria.api.controller;

import com.veterinaria.api.dtos.evolucionClinicaDto.EditarEvolucionRequestDto;
import com.veterinaria.api.dtos.evolucionClinicaDto.EvolucionClinicaRequestDto;
import com.veterinaria.api.dtos.evolucionClinicaDto.EvolucionClinicaResponseDto;
import com.veterinaria.api.service.EvolucionClinicaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/evolucion")
@RequiredArgsConstructor
public class EvolucionClinicaController {

    private final EvolucionClinicaService evolucionClinicaService;

    //endpoint para guardar una evolucion clinica
    @PostMapping
    public ResponseEntity<EvolucionClinicaResponseDto> save(@Valid @RequestBody EvolucionClinicaRequestDto dto){
        return new ResponseEntity<>(evolucionClinicaService.save(dto), HttpStatus.CREATED);
    }



    //endpoint para listar todas las evoluciones de una antencion clinica
    @GetMapping("/{atencionId}/evoluciones")
    public ResponseEntity<List<EvolucionClinicaResponseDto>> listar(@PathVariable Long atencionId){
        return ResponseEntity.ok(evolucionClinicaService.listarEvoluciones(atencionId));
    }

    //endpoint para editar registros de una evolucion, todos menos el veterinario, la veterinaria ni atencionId
    @PatchMapping("/{evolucionId}/editar")
    public ResponseEntity<EvolucionClinicaResponseDto> editar(@PathVariable Long evolucionId, @Valid @RequestBody EditarEvolucionRequestDto dto){
        return ResponseEntity.ok(evolucionClinicaService.editar(evolucionId, dto));

    }

}
