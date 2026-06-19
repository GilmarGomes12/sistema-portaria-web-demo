package com.ghg.Portaria.domain.prestador;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface PerfilPrestadorRepository extends JpaRepository<PerfilPrestador, Long> {

    Optional<PerfilPrestador> findByRgIgnoreCase(String rg);

    boolean existsByRgIgnoreCase(String rg);

    @Query("""
            SELECT p FROM PerfilPrestador p
            WHERE (:termo IS NULL OR :termo = ''
                   OR LOWER(p.nomeEmpresa)   LIKE LOWER(CONCAT('%', :termo, '%'))
                   OR LOWER(p.nomePrestador) LIKE LOWER(CONCAT('%', :termo, '%'))
                   OR LOWER(p.rg)            LIKE LOWER(CONCAT('%', :termo, '%')))
            ORDER BY p.nomePrestador ASC
            """)
    Page<PerfilPrestador> buscar(@Param("termo") String termo, Pageable pageable);

    @Query("""
            SELECT p FROM PerfilPrestador p
            WHERE p.ativo = true
            ORDER BY p.nomePrestador ASC
            """)
    Page<PerfilPrestador> listarAtivos(Pageable pageable);
}
