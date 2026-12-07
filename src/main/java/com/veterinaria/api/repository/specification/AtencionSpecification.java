package com.veterinaria.api.repository.specification;

import com.veterinaria.api.entity.AtencionClinica;
import com.veterinaria.api.entity.Cliente;
import com.veterinaria.api.entity.enums.TipoAtencion;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public class AtencionSpecification {


    public static Specification<AtencionClinica> filtrarAtencion(
            TipoAtencion tipoAtencion,
            Long mascotaId,
            Long veterinariaId) {

        return (root, query, criteriaBuilder) -> {

            List<Predicate> predicates = new ArrayList<>();

            // Obligatorio:id de la mascota
            predicates.add(
                    criteriaBuilder.equal(
                            root.get("mascota").get("id"),
                            mascotaId
                    )
            );

            // Obligatorio: pertenecen a la veterinaria actual
            predicates.add(
                    criteriaBuilder.equal(
                            root.get("veterinaria").get("id"),
                            veterinariaId
                    )
            );

            if (tipoAtencion != null ) {
                predicates.add(
                        criteriaBuilder.equal(
                                root.get("tipoAtencion"),
                                tipoAtencion
                        )
                );
            }



            return criteriaBuilder.and(
                    predicates.toArray(new Predicate[0])
            );
        };
    }
}
