package com.veterinaria.api.service;

import com.veterinaria.api.entity.Auditoria;
import com.veterinaria.api.entity.Usuario;
import com.veterinaria.api.entity.Veterinaria;
import com.veterinaria.api.exception.ResourceNotFoundException;
import com.veterinaria.api.repository.AuditoriaRepository;
import com.veterinaria.api.repository.UsuarioRepository;
import com.veterinaria.api.repository.VeterinariaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AuditoriaService {

    private final AuditoriaRepository auditoriaRepository;

    private final VeterinariaRepository veterinariaRepository;

    private final UsuarioRepository usuarioRepository;
    //metodo para registrar un registro de auditoria
    public void save(Long veterinariaId, Long usuarioId, String accion, String entidad, String descripcion ){
        //encontrar a que veterinaria pertenece ese veterinariaId
        Veterinaria veterinaria= veterinariaRepository.findById(veterinariaId).orElseThrow(()-> new ResourceNotFoundException(
                "No se encontró a la veterinaria con id "+veterinariaId
        ));

        //encontrar el usuario
        Usuario usuario= usuarioRepository.findByIdAndVeterinariaId(usuarioId, veterinariaId).orElseThrow(()->
                new ResourceNotFoundException("No se encontró al usuario con id "+usuarioId));

        //guardar en la db
        Auditoria auditoria=null;
        auditoria.setVeterinaria(veterinaria);
        auditoria.setUsuario(usuario);
        auditoria.setAccion(accion);
        auditoria.setEntidad(entidad);
        auditoria.setDescripcion(descripcion);
        auditoria.setFechaHora(LocalDateTime.now());


        auditoriaRepository.save(auditoria);


    }
}
