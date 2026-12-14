package com.veterinaria.api.controller;

import com.veterinaria.api.dtos.auditoriaDto.AuditoriaResponseDto;
import com.veterinaria.api.service.AuditoriaService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/v1/auditoria")
@RequiredArgsConstructor
public class AuditoriaController {

    private final AuditoriaService auditoriaService;


    //endpoint para busqueda
    @GetMapping("/busqueda")
    public ResponseEntity<Page<AuditoriaResponseDto>> busqueda(@RequestParam(required = false) Long usuarioId,
                                                               @RequestParam(required = false) LocalDate fecha,
                                                               @PageableDefault(page = 0, size = 10, sort = "fechaHora", direction = Sort.Direction.DESC) Pageable pageable){
    return ResponseEntity.ok(auditoriaService.buscarRegistros(usuarioId, fecha, pageable));
    }
}
