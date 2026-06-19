package com.ghg.Portaria.domain.morador;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface MoradorRepository extends JpaRepository<Morador, Long> {

    /**
     * Busca paginada de moradores ativos por nome (contém), bloco ou apartamento.
     * Sem uso de LIKE concatenado em HQL — parâmetro passado como valor.
     */
    @Query("""
            SELECT m FROM Morador m
            WHERE m.ativo = true
              AND (
                    LOWER(m.nome)         LIKE LOWER(CONCAT('%', :termo, '%'))
                 OR LOWER(m.bloco)        LIKE LOWER(CONCAT('%', :termo, '%'))
                 OR LOWER(m.apartamento)  LIKE LOWER(CONCAT('%', :termo, '%'))
              )
            ORDER BY m.bloco, m.apartamento, m.nome
            """)
    Page<Morador> buscar(@Param("termo") String termo, Pageable pageable);

    /** Lista todos os moradores ativos ordenados por bloco/apto/nome. */
    @Query("""
            SELECT m FROM Morador m
            WHERE m.ativo = true
            ORDER BY m.bloco, m.apartamento, m.nome
            """)
    Page<Morador> listarAtivos(Pageable pageable);

    boolean existsByBlocoAndApartamentoAndAtivoTrue(String bloco, String apartamento);

    /** Busca o morador ativo de uma unidade específica (para auto-preenchimento). */
    Optional<Morador> findFirstByBlocoIgnoreCaseAndApartamentoIgnoreCaseAndAtivoTrue(String bloco, String apartamento);

    /** Lista ex-moradores (inativos) ordenados por bloco/apto/nome. */
    @Query("""
            SELECT m FROM Morador m
            WHERE m.ativo = false
            ORDER BY m.bloco, m.apartamento, m.nome
            """)
    Page<Morador> listarInativos(Pageable pageable);

    /** Busca paginada de ex-moradores por nome, bloco ou apartamento. */
    @Query("""
            SELECT m FROM Morador m
            WHERE m.ativo = false
              AND (
                    LOWER(m.nome)        LIKE LOWER(CONCAT('%', :termo, '%'))
                 OR LOWER(m.bloco)       LIKE LOWER(CONCAT('%', :termo, '%'))
                 OR LOWER(m.apartamento) LIKE LOWER(CONCAT('%', :termo, '%'))
              )
            ORDER BY m.bloco, m.apartamento, m.nome
            """)
    Page<Morador> buscarInativos(@Param("termo") String termo, Pageable pageable);
}
