package com.veterinaria.api.repository.specification;

import com.veterinaria.api.entity.Auditoria;
import com.veterinaria.api.entity.Mascota;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class AuditoriaSpecification {
    public static Specification<Auditoria> filtrar(
            Long usuarioId,
            LocalDate fecha,
            Long veterinariaId) {

        return (root, query, criteriaBuilder) -> {

            List<Predicate> predicates = new ArrayList<>();

            predicates.add(
                    criteriaBuilder.equal(
                            root.get("veterinaria").get("id"),
                            veterinariaId
                    )
            );

            if (usuarioId != null) {
                predicates.add(
                        criteriaBuilder.equal(
                                root.get("usuario").get("id"),
                                usuarioId
                        )
                );
            }

            if (fecha != null) {

                LocalDateTime inicioDia = fecha.atStartOfDay();
                LocalDateTime finDia = fecha.plusDays(1).atStartOfDay();

                predicates.add(
                        criteriaBuilder.between(
                                root.get("fechaHora"),
                                inicioDia,
                                finDia
                        )
                );
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }
}
