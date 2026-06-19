package com.ghg.Portaria.domain.agendamento;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface AgendamentoRepository extends JpaRepository<Agendamento, Long> {

    /**
     * Busca paginada por termo (código, nome do morador ou local da reserva).
     */
    @Query("""
            SELECT a FROM Agendamento a
            WHERE LOWER(a.nomeMorador) LIKE LOWER(CONCAT('%', :termo, '%'))
               OR LOWER(a.codigo)      LIKE LOWER(CONCAT('%', :termo, '%'))
               OR LOWER(a.localReserva) LIKE LOWER(CONCAT('%', :termo, '%'))
            ORDER BY a.dataReserva DESC, a.criadoEm DESC
            """)
    Page<Agendamento> buscar(@Param("termo") String termo, Pageable pageable);

    /**
     * Listagem paginada por data de reserva.
     */
    @Query("""
            SELECT a FROM Agendamento a
            WHERE a.dataReserva = :data
            ORDER BY a.localReserva ASC, a.periodo ASC
            """)
    Page<Agendamento> findByDataReserva(@Param("data") LocalDate data, Pageable pageable);

    /** Verifica se um código já existe. */
    boolean existsByCodigo(String codigo);

    /**
     * Verifica conflito de local + data + período (double-booking).
     */
    boolean existsByLocalReservaIgnoreCaseAndDataReservaAndPeriodoAndStatusNot(
            String localReserva,
            LocalDate dataReserva,
            PeriodoReserva periodo,
            StatusAgendamento status);

    /**
     * Verifica conflito excluindo o próprio registro (para atualização).
     */
    @Query("""
            SELECT COUNT(a) > 0 FROM Agendamento a
            WHERE LOWER(a.localReserva) = LOWER(:local)
              AND a.dataReserva = :data
              AND a.periodo = :periodo
              AND a.status <> 'CANCELADO'
              AND a.id <> :excludeId
            """)
    boolean existsConflito(
            @Param("local") String localReserva,
            @Param("data")  LocalDate dataReserva,
            @Param("periodo") PeriodoReserva periodo,
            @Param("excludeId") Long excludeId);

    /**
     * Relatório por intervalo de datas (para PDF).
     */
    @Query("""
            SELECT a FROM Agendamento a
            WHERE a.dataReserva BETWEEN :inicio AND :fim
            ORDER BY a.dataReserva ASC, a.localReserva ASC, a.periodo ASC
            """)
    List<Agendamento> findByPeriodo(
            @Param("inicio") LocalDate inicio,
            @Param("fim")    LocalDate fim);
}
