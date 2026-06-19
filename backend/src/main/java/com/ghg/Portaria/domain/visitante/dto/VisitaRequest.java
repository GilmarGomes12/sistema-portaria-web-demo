package com.ghg.Portaria.domain.visitante.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.time.LocalTime;

public record VisitaRequest(
        /** Código UUID gerado pelo cliente ou gerado no servidor se null. */
        @Size(max = 50) String codigo,

        @NotBlank @Size(max = 150) String nomeVisitante,
        @NotBlank @Size(max = 10)  String bloco,
        @NotBlank @Size(max = 10)  String apartamento,

        /** Data da visita; usa data atual se null. */
        LocalDate dataVisita,

        /** Hora de entrada; usa hora atual se null. */
        LocalTime horaEntrada,

        /** Hora de saída — preenchida separadamente. */
        LocalTime horaSaida,

        @NotBlank @Size(max = 150) String quemAutorizou,

        String observacoes,

        /** ID do perfil de visitante, se já cadastrado. */
        Long perfilId,

        /** ID do morador que autorizou, se vinculado. */
        Long moradorId
) {}
