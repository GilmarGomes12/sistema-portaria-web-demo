package com.ghg.Portaria.domain.agendamento.dto;

import com.ghg.Portaria.domain.agendamento.PeriodoReserva;
import com.ghg.Portaria.domain.agendamento.StatusAgendamento;

import java.time.LocalDate;
import java.time.OffsetDateTime;

public record AgendamentoResponse(
        Long id,
        String codigo,
        String nomeMorador,
        String bloco,
        String apartamento,
        LocalDate dataReserva,
        String localReserva,
        PeriodoReserva periodo,
        String telefoneContato,
        String emailContato,
        String observacoes,
        StatusAgendamento status,
        Long moradorId,
        OffsetDateTime criadoEm,
        OffsetDateTime atualizadoEm
) {}
