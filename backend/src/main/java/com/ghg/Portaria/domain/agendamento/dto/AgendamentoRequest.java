package com.ghg.Portaria.domain.agendamento.dto;

import com.ghg.Portaria.domain.agendamento.PeriodoReserva;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record AgendamentoRequest(

        @NotBlank(message = "Nome do morador é obrigatório")
        String nomeMorador,

        @NotBlank(message = "Bloco é obrigatório")
        String bloco,

        @NotBlank(message = "Apartamento é obrigatório")
        String apartamento,

        @NotNull(message = "Data da reserva é obrigatória")
        java.time.LocalDate dataReserva,

        @NotBlank(message = "Local da reserva é obrigatório")
        String localReserva,

        @NotNull(message = "Período é obrigatório")
        PeriodoReserva periodo,

        String telefoneContato,
        String emailContato,
        String observacoes,
        Long moradorId
) {}
