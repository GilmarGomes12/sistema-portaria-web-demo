package com.ghg.Portaria.domain.visitante;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PerfilVisitanteRepository extends JpaRepository<PerfilVisitante, Long> {

    @Query("""
            SELECT p FROM PerfilVisitante p
            WHERE LOWER(p.nome) LIKE LOWER(CONCAT('%', :termo, '%'))
               OR LOWER(p.rg)   LIKE LOWER(CONCAT('%', :termo, '%'))
            ORDER BY p.nome
            """)
    Page<PerfilVisitante> buscar(@Param("termo") String termo, Pageable pageable);
}
