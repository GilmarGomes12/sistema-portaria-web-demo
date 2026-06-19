package com.ghg.Portaria.domain.prestador;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.OffsetDateTime;
import java.util.List;

public interface PrestadorRepository extends JpaRepository<Prestador, Long> {

    /**
     * Lista registros com filtros opcionais:
     * - termo: busca em nome_empresa ou nome_prestador
     * - categoria: filtra pelo perfil vinculado
     * - inicio / fim: janela de data/hora de entrada
     *
     * Parâmetros nulos ou em branco são ignorados.
     */
    @Query("""
            SELECT p FROM Prestador p
            LEFT JOIN FETCH p.perfil
            LEFT JOIN FETCH p.morador
            WHERE (:termo IS NULL OR :termo = ''
                   OR LOWER(p.nomeEmpresa)   LIKE LOWER(CONCAT('%', :termo, '%'))
                   OR LOWER(p.nomePrestador) LIKE LOWER(CONCAT('%', :termo, '%')))
              AND (:categoria IS NULL OR (p.perfil IS NOT NULL AND p.perfil.categoria = :categoria))
              AND (:inicio IS NULL OR p.dataHoraEntrada >= :inicio)
              AND (:fim    IS NULL OR p.dataHoraEntrada <= :fim)
            ORDER BY p.dataHoraEntrada DESC
            """)
    Page<Prestador> buscar(
            @Param("termo")     String             termo,
            @Param("categoria") CategoriaPrestador categoria,
            @Param("inicio")    OffsetDateTime     inicio,
            @Param("fim")       OffsetDateTime     fim,
            Pageable pageable
    );

    /** Para geração de relatório em PDF por período. */
    @Query("""
            SELECT p FROM Prestador p
            LEFT JOIN FETCH p.perfil
            LEFT JOIN FETCH p.morador
            WHERE p.dataHoraEntrada BETWEEN :inicio AND :fim
            ORDER BY p.dataHoraEntrada ASC
            """)
    List<Prestador> findByPeriodo(
            @Param("inicio") OffsetDateTime inicio,
            @Param("fim")    OffsetDateTime fim
    );
}
