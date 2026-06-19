package com.ghg.Portaria.domain.visitante;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface VisitaRepository extends JpaRepository<Visita, Long> {

    Optional<Visita> findByCodigo(String codigo);

    boolean existsByCodigo(String codigo);

    @Query("""
            SELECT v FROM Visita v
            LEFT JOIN FETCH v.perfil
            LEFT JOIN FETCH v.morador
            WHERE LOWER(v.nomeVisitante) LIKE LOWER(CONCAT('%', :termo, '%'))
               OR LOWER(v.codigo)        LIKE LOWER(CONCAT('%', :termo, '%'))
            ORDER BY v.dataVisita DESC, v.horaEntrada DESC
            """)
    Page<Visita> buscar(@Param("termo") String termo, Pageable pageable);

    @Query("""
            SELECT v FROM Visita v
            LEFT JOIN FETCH v.perfil
            LEFT JOIN FETCH v.morador
            ORDER BY v.dataVisita DESC, v.horaEntrada DESC
            """)
    Page<Visita> listarTodas(Pageable pageable);
}
