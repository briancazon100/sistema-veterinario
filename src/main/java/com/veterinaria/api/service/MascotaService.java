package com.veterinaria.api.service;

import com.veterinaria.api.dtos.mascotaDto.MascotaRequestDto;
import com.veterinaria.api.dtos.mascotaDto.MascotaResponseDto;
import com.veterinaria.api.entity.Cliente;
import com.veterinaria.api.entity.Mascota;
import com.veterinaria.api.entity.Veterinaria;

import com.veterinaria.api.entity.enums.SexoMascota;
import com.veterinaria.api.exception.ResourceNotFoundException;
import com.veterinaria.api.repository.ClienteRepository;
import com.veterinaria.api.repository.MascotaRepository;
import com.veterinaria.api.repository.VeterinariaRepository;
import com.veterinaria.api.repository.specification.MascotaSpecification;
import com.veterinaria.api.security.TenantContext;
import lombok.RequiredArgsConstructor;


import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.io.IOException;
import java.util.List;



@Service
@RequiredArgsConstructor
public class MascotaService {

    private final ClienteRepository clienteRepository;
    private final MascotaRepository mascotaRepository;
    private final VeterinariaRepository veterinariaRepository;
    private final CloudinaryService cloudinaryService;
    private final AuditoriaService auditoriaService;

    //metodo para guardar mascota
    public MascotaResponseDto save(MascotaRequestDto mascotaRequestDto){
        Long veterinariaId = TenantContext.getCurrentTenant();  //obtenemos el id de la veterinaria activa
        Veterinaria veterinaria= veterinariaRepository.findById(veterinariaId).orElseThrow(()-> new ResourceNotFoundException(
                "No se encotró a la veterinaria con id  "+veterinariaId
        ));

        //1. regla de negocio: validar si existe eese dueño
        Cliente cliente= clienteRepository.findByIdAndVeterinariaId(mascotaRequestDto.clienteId(),veterinariaId).orElseThrow(()->
                new ResourceNotFoundException("No se encontró al cliente(dueño) con id"+mascotaRequestDto.clienteId() ));

        // 2. Mapear DTO a Entity
        Mascota nuevaMascota = Mascota.builder()
                .nombre(mascotaRequestDto.nombre())
                .especie(mascotaRequestDto.especie())
                .raza(mascotaRequestDto.raza())
                .fecha_nacimiento(mascotaRequestDto.fechaNacimiento())
                .cliente(cliente)
                .estado(true)
                .veterinaria(veterinaria)
                .sexo(mascotaRequestDto.sexo())
                .esterilizado(mascotaRequestDto.esterilizado())
                .alergiasConocidas(mascotaRequestDto.alergiasConocidas())
                .condicionesCronicas(mascotaRequestDto.condicionesCronicas())
                .build();

        //3. guardar en la db
        Mascota mascotaGuardada= mascotaRepository.save(nuevaMascota);

        //auditoria
        auditoriaService.save(veterinariaId,"CREAR", "MASCOTA","Se creó la mascota: "+mascotaGuardada.getNombre());

        // 4. Retornar DTO
        return mapToDTO(mascotaGuardada);
    }



    //metodo para listar todas las mascotas activas
    public List<MascotaResponseDto> findAllActivas(){
        Long veterinariaId = TenantContext.getCurrentTenant();  //obtenemos el id de la veterinaria activa
        return mascotaRepository.findByEstadoTrueAndVeterinariaId(veterinariaId).stream()
                .map(this::mapToDTO)
                .toList();
    }

    public List<MascotaResponseDto> findAll(){
        Long veterinariaId = TenantContext.getCurrentTenant();  //obtenemos el id de la veterinaria activa
        return mascotaRepository.findByVeterinariaId(veterinariaId).stream()
                .map(this::mapToDTO)
                .toList();
    }

    //metodo para buscar por id una mascota activa
    public MascotaResponseDto findById(Long id){
        Long veterinariaId = TenantContext.getCurrentTenant();  //obtenemos el id de la veterinaria activa
        Mascota mascota= mascotaRepository.findByIdAndEstadoTrueAndVeterinariaId(id, veterinariaId).orElseThrow(()->
                new ResourceNotFoundException("No se encontró la mascota con id "+id));
        return mapToDTO(mascota);
    }

    //buscar todas las mascotas que tiene un cliente por cliente_id
    public List<MascotaResponseDto> findByClienteId(Long clienteId){
        Long veterinariaId = TenantContext.getCurrentTenant();  //obtenemos el id de la veterinaria activa
        //validar primero si existe ese cliente
        if(!clienteRepository.existsByIdAndVeterinariaId(clienteId, veterinariaId)){
            throw new ResourceNotFoundException("No se encuentra registrado el cliente con id "+clienteId);
        }

        return mascotaRepository.findByClienteIdAndVeterinariaId(clienteId, veterinariaId).stream()
                .map(this::mapToDTO)
                .toList();
    }

    //actualizar una mascota
    public MascotaResponseDto update(Long id, MascotaRequestDto mascotaRequestDto){
        Long veterinariaId = TenantContext.getCurrentTenant();  //obtenemos el id de la veterinaria activa
        //validar que exista esa mascota
        Mascota mascota=mascotaRepository.findByIdAndEstadoTrueAndVeterinariaId(id,veterinariaId).orElseThrow(()->
                new ResourceNotFoundException("No se encuentra registrada la mascota con id "+id));

        //validar que si cambió de dueño, que el nuevo cliente exista
        if(!mascota.getCliente().getId().equals(mascotaRequestDto.clienteId())){
            Cliente nuevoCliente= clienteRepository.findByIdAndVeterinariaId(mascotaRequestDto.clienteId(),
                    veterinariaId).orElseThrow(()->
                    new ResourceNotFoundException("No se encontró el cliente con id "+mascotaRequestDto.clienteId()));
            mascota.setCliente(nuevoCliente);
        }

        //pasar de dto a entidad para poder enviarle a la base de datos
        mascota.setNombre(mascotaRequestDto.nombre());
        mascota.setEspecie(mascotaRequestDto.especie());
        mascota.setRaza(mascotaRequestDto.raza());
        mascota.setFecha_nacimiento(mascotaRequestDto.fechaNacimiento());
        mascota.setSexo(mascotaRequestDto.sexo());
        mascota.setEsterilizado(mascotaRequestDto.esterilizado());
        mascota.setAlergiasConocidas(mascotaRequestDto.alergiasConocidas());
        mascota.setCondicionesCronicas(mascotaRequestDto.condicionesCronicas());

        //guardar en la db
        Mascota actualizada= mascotaRepository.save(mascota);


        //auditorua
        auditoriaService.save(veterinariaId, "EDITAR", "MASCOTA","Se editaron datos de la mascota: "+actualizada.getNombre());
        //mapear a deto para responder
        return mapToDTO(actualizada);
    }


    //metodo para eliminar
    public void delete(Long id){
        Long veterinariaId = TenantContext.getCurrentTenant();  //obtenemos el id de la veterinaria activa
        //validar que exista la mascota
       Mascota mascota= mascotaRepository.findByIdAndEstadoTrueAndVeterinariaId(id,veterinariaId ).
               orElseThrow(()->new ResourceNotFoundException("No se econtró a la mascota con id "+id));

        //borrado logico
        mascota.setEstado(false);

        //guardar en la db el nuevo estado de la mascota, osea esta borrado pero permanece en la db
        mascotaRepository.save(mascota);

        //auditorua
        auditoriaService.save(veterinariaId, "ELIMINAR", "MASCOTA", "Se eliminó a la mascota: "+mascota.getNombre());
    }


    public MascotaResponseDto subirFoto(Long id, MultipartFile archivo) throws IOException {
        Long veterinariaId = TenantContext.getCurrentTenant();

        // 1. Buscar la mascota validando que pertenezca a la veterinaria activa
        Mascota mascota = mascotaRepository.findByIdAndEstadoTrueAndVeterinariaId(id, veterinariaId)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró la mascota con id " + id));

        // 2. Subir a Cloudinary con validación de imagen (JPG/PNG/WEBP, max 5MB) y carpeta por clínica
        String urlFoto = cloudinaryService.subirImagenMascota(archivo, veterinariaId);

        // 3. Guardar la URL en la mascota
        mascota.setFotoUrl(urlFoto);
        Mascota actualizada = mascotaRepository.save(mascota);

        return mapToDTO(actualizada);
    }

    public Page<MascotaResponseDto> buscarMascotas(String nombre, String especie, String raza, Long clienteId, Pageable pageable) {

        Long veterinariaId = TenantContext.getCurrentTenant();

        Specification<Mascota> spec = MascotaSpecification.filtrarMascotas(
                nombre, especie, raza, clienteId, veterinariaId
        );

        return mascotaRepository.findAll(spec, pageable)
                .map(this::mapToDTO);
    }


    // Método helper para no repetir el mapeo a DTO
    private MascotaResponseDto mapToDTO(Mascota mascota) {
        String nombreCliente = mascota.getCliente().getNombre() + " " + mascota.getCliente().getApellido();
        return new MascotaResponseDto(
                mascota.getId(),
                mascota.getNombre(),
                mascota.getEspecie(),
                mascota.getRaza(),
                mascota.getFecha_nacimiento(),
                mascota.getCliente().getId(),
                nombreCliente,
                mascota.isEstado(),
                mascota.getFotoUrl(),
                mascota.getSexo(),
                mascota.isEsterilizado(),
                mascota.getAlergiasConocidas(),
                mascota.getCondicionesCronicas()
        );
    }

}
