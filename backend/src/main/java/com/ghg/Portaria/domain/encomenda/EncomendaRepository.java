package com.ghg.Portaria.domain.encomenda;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

public interface EncomendaRepository extends JpaRepository<Encomenda, Long> {

    boolean existsByProtocolo(String protocolo);

    /**
     * Retorna o último protocolo do dia para gerar o próximo sequencial.
     * Usa ordenação alfabética — válida para protocolos zero-padded (ENC-YYYYMMDD-XXXX).
     */
    Optional<Encomenda> findFirstByProtocoloStartsWithOrderByProtocoloDesc(String prefixo);

    /** Lista encomendas pendentes (não retiradas) respeitando o sort do Pageable. */
    @Query("SELECT e FROM Encomenda e WHERE e.quemRetirou IS NULL")
    Page<Encomenda> listarPendentes(Pageable pageable);

    /** Busca por nome do destinatário ou protocolo (todas as encomendas). */
    @Query("""
            SELECT e FROM Encomenda e
            WHERE LOWER(e.nomeDestinatario) LIKE LOWER(CONCAT('%', :termo, '%'))
               OR LOWER(e.protocolo)        LIKE LOWER(CONCAT('%', :termo, '%'))
            """)
    Page<Encomenda> buscar(@Param("termo") String termo, Pageable pageable);

    /** Para relatório por período. */
    @Query("SELECT e FROM Encomenda e WHERE e.dataHoraRecebimento BETWEEN :inicio AND :fim ORDER BY e.dataHoraRecebimento ASC")
    List<Encomenda> findByPeriodo(@Param("inicio") OffsetDateTime inicio, @Param("fim") OffsetDateTime fim);
}
