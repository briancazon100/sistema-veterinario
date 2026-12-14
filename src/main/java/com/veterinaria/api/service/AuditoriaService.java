package com.veterinaria.api.service;

import com.veterinaria.api.dtos.auditoriaDto.AuditoriaResponseDto;
import com.veterinaria.api.dtos.clienteDto.ClienteResponseDto;
import com.veterinaria.api.entity.Auditoria;
import com.veterinaria.api.entity.Cliente;
import com.veterinaria.api.entity.Usuario;
import com.veterinaria.api.entity.Veterinaria;
import com.veterinaria.api.exception.ResourceNotFoundException;
import com.veterinaria.api.repository.AuditoriaRepository;
import com.veterinaria.api.repository.UsuarioRepository;
import com.veterinaria.api.repository.VeterinariaRepository;
import com.veterinaria.api.repository.specification.AuditoriaSpecification;
import com.veterinaria.api.security.TenantContext;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Repository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AuditoriaService {

    private final AuditoriaRepository auditoriaRepository;

    private final VeterinariaRepository veterinariaRepository;

    private final UsuarioRepository usuarioRepository;
    //metodo para registrar un registro de auditoria
    @Transactional
    public void save(Long veterinariaId, String accion, String entidad, String descripcion ){
        //encontrar a que veterinaria pertenece ese veterinariaId
        Veterinaria veterinaria= veterinariaRepository.findById(veterinariaId).orElseThrow(()-> new ResourceNotFoundException(
                "No se encontró a la veterinaria con id "+veterinariaId
        ));

        //encontrar el usuario
        Long usuarioId=obtenerUsuarioIdActual();
        Usuario usuario= usuarioRepository.findByIdAndVeterinariaId(usuarioId, veterinariaId).orElseThrow(()->
                new ResourceNotFoundException("No se encontró al usuario con id "+usuarioId));

        //guardar en la db
        Auditoria auditoria=new Auditoria();
        auditoria.setVeterinaria(veterinaria);
        auditoria.setUsuario(usuario);
        auditoria.setAccion(accion);
        auditoria.setEntidad(entidad);
        auditoria.setDescripcion(descripcion);
        auditoria.setFechaHora(LocalDateTime.now());


        auditoriaRepository.save(auditoria);


    }

    private Long obtenerUsuarioIdActual() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth instanceof AnonymousAuthenticationToken) {
            return null;
        }

        String username = auth.getName(); // devuelve el "sub" del JWT (ej. "admin")
        return usuarioRepository.findByUsername(username)
                .map(Usuario::getId)
                .orElse(null);
    }


    //listar todos los registros de auditoria desde el mas reciente con paginacion
    public Page<AuditoriaResponseDto> buscarRegistros(Long usuarioId, LocalDate fecha, Pageable pageable){
        Long veterinariaId = TenantContext.getCurrentTenant();  //obtenemos el id de la veterinaria activa

        Specification<Auditoria> spe= AuditoriaSpecification.filtrar(usuarioId,fecha,veterinariaId);
        Page<Auditoria> auditorias= auditoriaRepository.findAll(spe, pageable);
        return auditorias.map(this::mapToDTO);
    }

    // Método helper para no repetir el mapeo a DTO
    private AuditoriaResponseDto mapToDTO(Auditoria auditoria) {

        return new AuditoriaResponseDto(
                auditoria.getId(),
                auditoria.getUsuario().getId(),
                auditoria.getAccion(),
                auditoria.getEntidad(),
                auditoria.getDescripcion(),
                auditoria.getFechaHora()

        );
    }
}
