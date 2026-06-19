package com.ghg.Portaria.domain.agendamento;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface DocumentoAgendamentoRepository extends JpaRepository<DocumentoAgendamento, Long> {

    /** Retorna o documento ativo de um determinado tipo. */
    Optional<DocumentoAgendamento> findFirstByTipoAndAtivoTrueOrderByVersaoDesc(
            TipoDocumentoAgendamento tipo);

    /** Maior versão cadastrada para um tipo (para incremento). */
    @Query("""
            SELECT COALESCE(MAX(d.versao), 0) FROM DocumentoAgendamento d
            WHERE d.tipo = :tipo
            """)
    int findMaxVersaoByTipo(@Param("tipo") TipoDocumentoAgendamento tipo);

    /** Desativa todos os documentos de um tipo antes de salvar nova versão. */
    @Modifying
    @Query("""
            UPDATE DocumentoAgendamento d SET d.ativo = false
            WHERE d.tipo = :tipo
            """)
    void desativarPorTipo(@Param("tipo") TipoDocumentoAgendamento tipo);
}
